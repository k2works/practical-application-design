# 日次 35 日、月次 12 か月、年次 7 年を、大阪にも複製する（インフラ設計 8.3）。
terraform {
  required_providers {
    aws = {
      source                = "hashicorp/aws"
      configuration_aliases = [aws.replica]
    }
  }
}

variable "name" { type = string }
variable "database_arn" { type = string }
variable "lock_vault" {
  type        = bool
  description = "保持期間内の削除を禁じる。本番だけで有効にする"
}

resource "aws_backup_vault" "this" {
  name = var.name
}

resource "aws_backup_vault" "replica" {
  provider = aws.replica
  name     = "${var.name}-replica"
}

resource "aws_backup_vault_lock_configuration" "replica" {
  count              = var.lock_vault ? 1 : 0
  provider           = aws.replica
  backup_vault_name  = aws_backup_vault.replica.name
  min_retention_days = 35
}

locals {
  # 年次は、決算月（3 月）の締めと決算整理の後に取るため、6 月 1 日にする。
  # RDS の自動バックアップ（17 時台 UTC）と保守（土曜 18:30〜19:30 UTC）の後、サービス開始（22 時 UTC）の前に取る。
  rules = {
    daily   = { schedule = "cron(30 20 * * ? *)", days = 35 }
    monthly = { schedule = "cron(0 21 10 * ? *)", days = 365 }
    yearly  = { schedule = "cron(30 21 1 6 ? *)", days = 2557 }
  }
}

resource "aws_backup_plan" "this" {
  name = var.name
  dynamic "rule" {
    for_each = local.rules
    content {
      rule_name         = rule.key
      target_vault_name = aws_backup_vault.this.name
      schedule          = rule.value.schedule
      lifecycle {
        delete_after = rule.value.days
      }
      copy_action {
        destination_vault_arn = aws_backup_vault.replica.arn
        lifecycle {
          delete_after = rule.value.days
        }
      }
    }
  }
}

resource "aws_iam_role" "backup" {
  name = "${var.name}-backup"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Action    = "sts:AssumeRole"
      Principal = { Service = "backup.amazonaws.com" }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "backup" {
  role       = aws_iam_role.backup.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSBackupServiceRolePolicyForBackup"
}

resource "aws_backup_selection" "this" {
  name         = var.name
  plan_id      = aws_backup_plan.this.id
  iam_role_arn = aws_iam_role.backup.arn
  resources    = [var.database_arn]
}
