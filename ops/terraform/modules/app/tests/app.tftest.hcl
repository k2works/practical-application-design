# AWS に接続しない模擬プロバイダーで、入口、秘密情報の分離、起動のしかたを確かめる（インフラ設計 6.3、7、8.2、10.2）。
mock_provider "aws" {
  mock_resource "aws_secretsmanager_secret" {
    defaults = { arn = "arn:aws:secretsmanager:ap-northeast-1:123456789012:secret:mock" }
  }
  mock_resource "aws_iam_role" {
    defaults = { arn = "arn:aws:iam::123456789012:role/mock" }
  }
  mock_resource "aws_lb" {
    defaults = { arn = "arn:aws:elasticloadbalancing:ap-northeast-1:123456789012:loadbalancer/app/mock/0123456789abcdef" }
  }
  mock_resource "aws_lb_target_group" {
    defaults = { arn = "arn:aws:elasticloadbalancing:ap-northeast-1:123456789012:targetgroup/mock/0123456789abcdef" }
  }
  mock_resource "aws_acm_certificate" {
    defaults = {
      arn = "arn:aws:acm:ap-northeast-1:123456789012:certificate/00000000-0000-0000-0000-000000000000"
      domain_validation_options = [{
        domain_name           = "staging.example.com"
        resource_record_name  = "_mock.staging.example.com"
        resource_record_type  = "CNAME"
        resource_record_value = "_mock.acm-validations.aws"
      }]
    }
  }
  mock_resource "aws_acm_certificate_validation" {
    defaults = { certificate_arn = "arn:aws:acm:ap-northeast-1:123456789012:certificate/00000000-0000-0000-0000-000000000000" }
  }
  mock_resource "aws_ecs_task_definition" {
    defaults = { arn = "arn:aws:ecs:ap-northeast-1:123456789012:task-definition/mock:1" }
  }
  mock_resource "aws_ecs_cluster" {
    defaults = { id = "arn:aws:ecs:ap-northeast-1:123456789012:cluster/mock" }
  }
}

# 秘密情報の ARN は、種類ごとに見分けられる値にする
override_resource {
  target = aws_secretsmanager_secret.this["owner"]
  values = { arn = "arn:aws:secretsmanager:ap-northeast-1:123456789012:secret:owner" }
}
override_resource {
  target = aws_secretsmanager_secret.this["app"]
  values = { arn = "arn:aws:secretsmanager:ap-northeast-1:123456789012:secret:app" }
}
override_resource {
  target = aws_secretsmanager_secret.this["initial_admin"]
  values = { arn = "arn:aws:secretsmanager:ap-northeast-1:123456789012:secret:initial" }
}

variables {
  name                       = "test"
  vpc_id                     = "vpc-test"
  public_subnet_ids          = ["subnet-a", "subnet-c"]
  alb_security_group_id      = "sg-alb"
  app_security_group_id      = "sg-app"
  domain_name                = "staging.example.com"
  hosted_zone_id             = "Z0000000000000"
  database_url               = "jdbc:postgresql://db.prodmgmt.internal:5432/prodmgmt?sslmode=require"
  database_master_secret_arn = "arn:aws:secretsmanager:ap-northeast-1:123456789012:secret:master"
  image_tag                  = "0123abc"
}

run "入口はHTTPSだけを受ける" {
  command = apply

  assert {
    condition     = aws_lb_listener.https.port == 443 && startswith(aws_lb_listener.https.ssl_policy, "ELBSecurityPolicy-TLS13-1-2")
    error_message = "TLS 1.2 以上の HTTPS で受けます"
  }
  assert {
    condition     = aws_lb_listener.http.default_action[0].type == "redirect" && aws_lb_listener.http.default_action[0].redirect[0].protocol == "HTTPS"
    error_message = "80 は HTTPS へ転送するだけにします"
  }
}

run "所有者とマスターの秘密情報をアプリケーションに渡さない" {
  command = apply

  assert {
    condition     = !strcontains(aws_ecs_task_definition.this["app"].container_definitions, "secret:owner") && !strcontains(aws_ecs_task_definition.this["app"].container_definitions, "secret:master")
    error_message = "アプリケーションのタスクに、所有者かマスターの秘密情報があります"
  }
  assert {
    condition     = !strcontains(aws_iam_role_policy.secrets["app"].policy, "secret:owner") && !strcontains(aws_iam_role_policy.secrets["app"].policy, "secret:master")
    error_message = "アプリケーションの役割が、所有者かマスターの秘密情報を読めます"
  }
  assert {
    condition     = !strcontains(aws_iam_role_policy.secrets["migrate"].policy, "secret:master")
    error_message = "表の移行に、マスターの秘密情報は要りません"
  }
  assert {
    condition     = strcontains(aws_iam_role_policy.secrets["init"].policy, "secret:master")
    error_message = "利用者の用意には、マスターの秘密情報が要ります"
  }
}

run "健全にならない版は前に戻す" {
  command = apply

  assert {
    condition     = aws_ecs_service.app.deployment_circuit_breaker[0].enable && aws_ecs_service.app.deployment_circuit_breaker[0].rollback
    error_message = "失敗の検知と自動の切り戻しが必要です"
  }
  assert {
    condition     = aws_ecs_service.app.deployment_minimum_healthy_percent == 100
    error_message = "入れ替えの間も、古いタスクを動かします"
  }
}

run "書き換えられないイメージとファイルで動かす" {
  command = apply

  assert {
    condition     = aws_ecr_repository.this.image_tag_mutability == "IMMUTABLE" && aws_ecr_repository.this.image_scanning_configuration[0].scan_on_push
    error_message = "版の上書きを断り、脆弱性を検査します"
  }
  assert {
    condition     = alltrue([for task in aws_ecs_task_definition.this : jsondecode(task.container_definitions)[0].readonlyRootFilesystem])
    error_message = "/tmp のほかは書けないようにします"
  }
}
