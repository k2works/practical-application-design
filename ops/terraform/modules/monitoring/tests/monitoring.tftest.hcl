# AWS に接続しない模擬プロバイダーで、監視と月次バックアップ（インフラ設計 8.3、11）を確かめる。
mock_provider "aws" {
  mock_resource "aws_sns_topic" {
    defaults = {
      arn = "arn:aws:sns:ap-northeast-1:123456789012:test"
    }
  }
  mock_resource "aws_kms_key" {
    defaults = {
      arn = "arn:aws:kms:ap-northeast-1:123456789012:key/00000000-0000-0000-0000-000000000000"
    }
  }
  mock_resource "aws_iam_role" {
    defaults = {
      arn = "arn:aws:iam::123456789012:role/test"
    }
  }
}

mock_provider "aws" {
  alias = "global"
  mock_resource "aws_sns_topic" {
    defaults = {
      arn = "arn:aws:sns:us-east-1:123456789012:test"
    }
  }
}

variables {
  name                       = "test"
  account_id                 = "123456789012"
  domain_name                = "app.example.com"
  alert_emails               = ["ops@example.com"]
  load_balancer_arn_suffix   = "app/test/0000000000000000"
  target_group_arn_suffix    = "targetgroup/test/0000000000000000"
  certificate_arn            = "arn:aws:acm:ap-northeast-1:123456789012:certificate/test"
  app_log_group_name         = "/test/app"
  database_identifier        = "test"
  database_arn               = "arn:aws:rds:ap-northeast-1:123456789012:db:test"
  database_allocated_storage = 50
}

run "重大と警告を分けて知らせる" {
  command = apply

  providers = {
    aws        = aws
    aws.global = aws.global
  }

  assert {
    condition     = length(aws_sns_topic.this) == 2 && length(aws_sns_topic_subscription.email) == 2
    error_message = "重大と警告の 2 つの通知先が必要です"
  }
  assert {
    condition     = aws_cloudwatch_metric_alarm.error_rate["critical"].threshold == 5
    error_message = "5xx が 5% を超えたら重大です"
  }
  assert {
    condition     = aws_cloudwatch_metric_alarm.this["db-storage-critical"].threshold == 50 * 1024 * 1024 * 1024 * 0.15
    error_message = "DB の空きが 15% を切ったら重大です"
  }
  assert {
    condition     = aws_route53_health_check.this.request_interval * aws_route53_health_check.this.failure_threshold == 180
    error_message = "外形監視は、3 分続けて失敗したら知らせます"
  }
  assert {
    condition     = one(one(aws_backup_plan.monthly.rule).lifecycle).delete_after == 365
    error_message = "月次のバックアップは 12 か月残します"
  }
  assert {
    condition     = aws_cloudwatch_log_metric_filter.this["AUDIT_FAILURE"].pattern == "{ $.event = \"AUDIT_FAILURE\" }"
    error_message = "監査の記録の失敗を、ログから数えます"
  }
  assert {
    condition     = length(aws_cloudwatch_log_metric_filter.this) == 9 && length(aws_cloudwatch_metric_alarm.log) == 10
    error_message = "9 種類の出来事を数え、10 の条件で知らせます"
  }
}
