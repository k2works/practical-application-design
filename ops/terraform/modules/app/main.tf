# ECS（Fargate）の 1 タスクと、ALB、移行と DB 利用者作成の一度きりのタスク（インフラ設計 7、10.4）。
variable "name" { type = string }
variable "vpc_id" { type = string }
variable "public_subnet_ids" { type = list(string) }
variable "alb_security_group_id" { type = string }
variable "app_security_group_id" { type = string }
variable "database_host" { type = string }
variable "master_secret_arn" { type = string }
variable "certificate_arn" { type = string }
variable "image_tag" { type = string }
variable "cpu" { type = number }
variable "memory" { type = number }
variable "alarm_email" { type = string }
variable "desired_count" { type = number }

data "aws_region" "current" {}

locals {
  jdbc_url = "jdbc:postgresql://${var.database_host}:5432/accounting?sslmode=require"
  # 値は、環境を作った後に保管機能へ手で登録する。コードと状態には持たない。
  secrets = ["db-owner-password", "db-app-password", "initial-password-keiri", "initial-password-sekinin"]
}

resource "aws_secretsmanager_secret" "this" {
  for_each = toset(local.secrets)
  name     = "${var.name}/${each.key}"
}

resource "aws_ecr_repository" "this" {
  for_each             = toset(["app", "migration"])
  name                 = "${var.name}/${each.key}"
  image_tag_mutability = "IMMUTABLE"
  image_scanning_configuration {
    scan_on_push = true
  }
}

resource "aws_cloudwatch_log_group" "this" {
  name              = "/ecs/${var.name}"
  retention_in_days = 90
}

resource "aws_ecs_cluster" "this" {
  name = var.name
}

data "aws_iam_policy_document" "assume" {
  statement {
    actions = ["sts:AssumeRole"]
    principals {
      type        = "Service"
      identifiers = ["ecs-tasks.amazonaws.com"]
    }
  }
}

# タスクごとに実行ロールを分け、アプリケーションが所有者やマスターの秘密を読めないようにする。
locals {
  readable_secrets = {
    app = [
      aws_secretsmanager_secret.this["db-app-password"].arn,
      aws_secretsmanager_secret.this["initial-password-keiri"].arn,
      aws_secretsmanager_secret.this["initial-password-sekinin"].arn,
    ]
    migration = [aws_secretsmanager_secret.this["db-owner-password"].arn]
    init = [
      var.master_secret_arn,
      aws_secretsmanager_secret.this["db-owner-password"].arn,
      aws_secretsmanager_secret.this["db-app-password"].arn,
    ]
    verify = [aws_secretsmanager_secret.this["db-owner-password"].arn]
  }
}

resource "aws_iam_role" "execution" {
  for_each           = local.readable_secrets
  name               = "${var.name}-${each.key}-execution"
  assume_role_policy = data.aws_iam_policy_document.assume.json
}

resource "aws_iam_role_policy_attachment" "execution" {
  for_each   = local.readable_secrets
  role       = aws_iam_role.execution[each.key].name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy"
}

resource "aws_iam_role_policy" "secrets" {
  for_each = local.readable_secrets
  name     = "read-secrets"
  role     = aws_iam_role.execution[each.key].id
  policy = jsonencode({
    Version   = "2012-10-17"
    Statement = [{ Effect = "Allow", Action = "secretsmanager:GetSecretValue", Resource = each.value }]
  })
}

locals {
  logging = {
    for task in ["app", "migration", "init", "verify"] : task => {
      logDriver = "awslogs"
      options = {
        "awslogs-group"         = aws_cloudwatch_log_group.this.name
        "awslogs-region"        = data.aws_region.current.region
        "awslogs-stream-prefix" = task
      }
    }
  }
  containers = {
    app = {
      image        = "${aws_ecr_repository.this["app"].repository_url}:${var.image_tag}"
      portMappings = [{ containerPort = 8080 }]
      environment = [
        { name = "ACCOUNTING_DB_URL", value = local.jdbc_url },
        { name = "SERVER_FORWARD_HEADERS_STRATEGY", value = "native" },
        { name = "JAVA_TOOL_OPTIONS", value = "-XX:MaxRAMPercentage=70" },
      ]
      secrets = [
        { name = "ACCOUNTING_DB_PASSWORD", valueFrom = aws_secretsmanager_secret.this["db-app-password"].arn },
        { name = "ACCOUNTING_INITIAL_PASSWORDS_KEIRI", valueFrom = aws_secretsmanager_secret.this["initial-password-keiri"].arn },
        { name = "ACCOUNTING_INITIAL_PASSWORDS_SEKININ", valueFrom = aws_secretsmanager_secret.this["initial-password-sekinin"].arn },
      ]
    }
    migration = {
      image = "${aws_ecr_repository.this["migration"].repository_url}:${var.image_tag}"
      environment = [
        { name = "FLYWAY_URL", value = local.jdbc_url },
        { name = "FLYWAY_USER", value = "accounting_owner" },
      ]
      secrets = [{ name = "FLYWAY_PASSWORD", valueFrom = aws_secretsmanager_secret.this["db-owner-password"].arn }]
    }
    # 移行の後と復元の後の整合の確認。復元した DB を調べるときは、起動のときに PGHOST を上書きする。
    verify = {
      image   = "public.ecr.aws/docker/library/postgres:18"
      command = ["sh", "-c", "printf '%s' \"$VERIFY_SQL\" | psql -v ON_ERROR_STOP=1"]
      environment = [
        { name = "PGHOST", value = var.database_host },
        { name = "PGDATABASE", value = "accounting" },
        { name = "PGUSER", value = "accounting_owner" },
        { name = "PGSSLMODE", value = "require" },
        { name = "VERIFY_SQL", value = file("${path.module}/../../../sql/verify_restore.sql") },
      ]
      secrets = [{ name = "PGPASSWORD", valueFrom = aws_secretsmanager_secret.this["db-owner-password"].arn }]
    }
    init = {
      image = "public.ecr.aws/docker/library/postgres:18"
      command = [
        "sh", "-c",
        "printf '%s' \"$INIT_SQL\" | psql -v ON_ERROR_STOP=1 -v owner_password=\"$OWNER_PASSWORD\" -v app_password=\"$APP_PASSWORD\"",
      ]
      environment = [
        { name = "PGHOST", value = var.database_host },
        { name = "PGDATABASE", value = "accounting" },
        { name = "PGSSLMODE", value = "require" },
        { name = "INIT_SQL", value = file("${path.module}/../../../sql/init_db_users.sql") },
      ]
      secrets = [
        { name = "PGUSER", valueFrom = "${var.master_secret_arn}:username::" },
        { name = "PGPASSWORD", valueFrom = "${var.master_secret_arn}:password::" },
        { name = "OWNER_PASSWORD", valueFrom = aws_secretsmanager_secret.this["db-owner-password"].arn },
        { name = "APP_PASSWORD", valueFrom = aws_secretsmanager_secret.this["db-app-password"].arn },
      ]
    }
  }
}

resource "aws_ecs_task_definition" "this" {
  for_each                 = local.readable_secrets
  family                   = "${var.name}-${each.key}"
  requires_compatibilities = ["FARGATE"]
  network_mode             = "awsvpc"
  cpu                      = var.cpu
  memory                   = var.memory
  execution_role_arn       = aws_iam_role.execution[each.key].arn
  container_definitions = jsonencode([
    merge(local.containers[each.key], { name = each.key, essential = true, logConfiguration = local.logging[each.key] })
  ])
}

resource "aws_lb" "this" {
  name                       = var.name
  load_balancer_type         = "application"
  subnets                    = var.public_subnet_ids
  security_groups            = [var.alb_security_group_id]
  drop_invalid_header_fields = true
}

resource "aws_lb_target_group" "this" {
  name        = var.name
  port        = 8080
  protocol    = "HTTP"
  target_type = "ip"
  vpc_id      = var.vpc_id
  health_check {
    path    = "/actuator/health"
    matcher = "200"
  }
}

resource "aws_lb_listener" "https" {
  load_balancer_arn = aws_lb.this.arn
  port              = 443
  protocol          = "HTTPS"
  ssl_policy        = "ELBSecurityPolicy-TLS13-1-2-2021-06"
  certificate_arn   = var.certificate_arn
  default_action {
    type             = "forward"
    target_group_arn = aws_lb_target_group.this.arn
  }
}

resource "aws_lb_listener" "http" {
  load_balancer_arn = aws_lb.this.arn
  port              = 80
  protocol          = "HTTP"
  default_action {
    type = "redirect"
    redirect {
      port        = "443"
      protocol    = "HTTPS"
      status_code = "HTTP_301"
    }
  }
}

resource "aws_ecs_service" "this" {
  name                              = var.name
  cluster                           = aws_ecs_cluster.this.id
  task_definition                   = aws_ecs_task_definition.this["app"].arn
  desired_count                     = var.desired_count
  launch_type                       = "FARGATE"
  health_check_grace_period_seconds = 120

  network_configuration {
    subnets          = var.public_subnet_ids
    security_groups  = [var.app_security_group_id]
    assign_public_ip = true
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.this.arn
    container_name   = "app"
    container_port   = 8080
  }

  deployment_circuit_breaker {
    enable   = true
    rollback = true
  }

  depends_on = [aws_lb_listener.https]
}

resource "aws_sns_topic" "alarm" {
  name = "${var.name}-alarm"
}

resource "aws_sns_topic_subscription" "alarm" {
  topic_arn = aws_sns_topic.alarm.arn
  protocol  = "email"
  endpoint  = var.alarm_email
}

resource "aws_cloudwatch_metric_alarm" "unhealthy" {
  alarm_name          = "${var.name}-unhealthy"
  namespace           = "AWS/ApplicationELB"
  metric_name         = "HealthyHostCount"
  statistic           = "Minimum"
  comparison_operator = "LessThanThreshold"
  threshold           = 1
  period              = 60
  evaluation_periods  = 3
  treat_missing_data  = "breaching"
  alarm_actions       = [aws_sns_topic.alarm.arn]
  dimensions = {
    LoadBalancer = aws_lb.this.arn_suffix
    TargetGroup  = aws_lb_target_group.this.arn_suffix
  }
}

resource "aws_cloudwatch_metric_alarm" "server_errors" {
  alarm_name          = "${var.name}-5xx"
  namespace           = "AWS/ApplicationELB"
  metric_name         = "HTTPCode_Target_5XX_Count"
  statistic           = "Sum"
  comparison_operator = "GreaterThanThreshold"
  threshold           = 5
  period              = 300
  evaluation_periods  = 1
  treat_missing_data  = "notBreaching"
  alarm_actions       = [aws_sns_topic.alarm.arn]
  dimensions          = { LoadBalancer = aws_lb.this.arn_suffix }
}

output "load_balancer_dns_name" { value = aws_lb.this.dns_name }
output "cluster_name" { value = aws_ecs_cluster.this.name }
output "repository_urls" { value = { for key, repository in aws_ecr_repository.this : key => repository.repository_url } }
output "alarm_topic_arn" { value = aws_sns_topic.alarm.arn }
