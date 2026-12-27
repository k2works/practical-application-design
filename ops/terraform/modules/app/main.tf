# ECS（Fargate）。アプリケーション 1 つと、一度きりの移行用タスク 2 つ（インフラ設計 7 章、10.4）。

data "aws_region" "current" {}

resource "aws_cloudwatch_log_group" "this" {
  for_each          = local.tasks
  name              = "/${var.name}/${each.key}"
  retention_in_days = var.log_retention_days
}

resource "aws_ecs_cluster" "this" {
  name = var.name
}

locals {
  secret_arn = { for key, secret in aws_secretsmanager_secret.this : key => secret.arn }

  url       = { PRODMGMT_DB_URL = var.database_url }
  app_user  = { PRODMGMT_DB_USER = "prodmgmt_app" }
  owner     = { PRODMGMT_DB_OWNER_USER = "prodmgmt_owner" }
  owner_key = { PRODMGMT_DB_OWNER_PASSWORD = local.secret_arn["owner"] }
  app_key   = { PRODMGMT_DB_PASSWORD = local.secret_arn["app"] }

  tasks = {
    app = {
      command = null
      cpu     = var.cpu
      memory  = var.memory
      # ALB が HTTPS を受けるので、転送されたヘッダーを使う。ログは、監視で数えられるように JSON で出す
      environment = merge(local.url, local.app_user, {
        SERVER_FORWARD_HEADERS_STRATEGY   = "native"
        LOGGING_STRUCTURED_FORMAT_CONSOLE = "logstash"
      })
      secrets = merge(local.app_key, { PRODMGMT_INITIAL_PASSWORD_ADMIN = local.secret_arn["initial_admin"] })
    }
    init = {
      command     = ["/app/migrate.sh", "init"]
      cpu         = 256
      memory      = 512
      environment = merge(local.url, local.app_user, local.owner)
      secrets = merge(local.app_key, local.owner_key, {
        PRODMGMT_DB_MASTER_USER     = "${var.database_master_secret_arn}:username::"
        PRODMGMT_DB_MASTER_PASSWORD = "${var.database_master_secret_arn}:password::"
      })
    }
    migrate = {
      command     = ["/app/migrate.sh", "migrate"]
      cpu         = 256
      memory      = 512
      environment = merge(local.url, local.app_user, local.owner)
      secrets     = local.owner_key
    }
  }
}

resource "aws_ecs_task_definition" "this" {
  for_each                 = local.tasks
  family                   = "${var.name}-${each.key}"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = each.value.cpu
  memory                   = each.value.memory
  execution_role_arn       = aws_iam_role.execution[each.key].arn

  runtime_platform {
    operating_system_family = "LINUX"
    cpu_architecture        = "X86_64"
  }

  # 書けるのは /tmp だけにする。書き込みの権限は、イメージの VOLUME の指定で決まる
  volume {
    name = "tmp"
  }

  container_definitions = jsonencode([{
    name                   = each.key
    image                  = "${aws_ecr_repository.this.repository_url}:${var.image_tag}"
    command                = each.value.command
    essential              = true
    readonlyRootFilesystem = true
    mountPoints            = [{ sourceVolume = "tmp", containerPath = "/tmp", readOnly = false }]
    portMappings           = each.key == "app" ? [{ containerPort = var.app_port, protocol = "tcp" }] : []
    environment            = [for key, value in each.value.environment : { name = key, value = value }]
    secrets                = [for key, value in each.value.secrets : { name = key, valueFrom = value }]
    logConfiguration = {
      logDriver = "awslogs"
      options = {
        awslogs-group         = aws_cloudwatch_log_group.this[each.key].name
        awslogs-region        = data.aws_region.current.region
        awslogs-stream-prefix = each.key
      }
    }
  }])
}

resource "aws_ecs_service" "app" {
  name            = "app"
  cluster         = aws_ecs_cluster.this.id
  task_definition = aws_ecs_task_definition.this["app"].arn
  desired_count   = var.desired_count
  launch_type     = "FARGATE"

  # 新しいタスクが健全になってから古いタスクを止め、健全にならなければ前の版に戻す（インフラ設計 10.2）
  deployment_minimum_healthy_percent = 100
  deployment_maximum_percent         = 200
  health_check_grace_period_seconds  = 120
  deployment_circuit_breaker {
    enable   = true
    rollback = true
  }

  # NAT を置かないので、タスクに公開アドレスを付ける。受け付けは ALB からだけに限る（インフラ設計 6.1）
  network_configuration {
    subnets          = var.public_subnet_ids
    security_groups  = [var.app_security_group_id]
    assign_public_ip = true
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.app.arn
    container_name   = "app"
    container_port   = var.app_port
  }

  depends_on = [aws_lb_listener.https, aws_iam_role_policy.secrets, aws_iam_role_policy_attachment.execution]
}
