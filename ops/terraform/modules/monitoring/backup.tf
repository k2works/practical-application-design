# 月次の完全バックアップを 12 か月残す（インフラ設計 8.3）。日次と時点復旧は、DB の自動バックアップ（35 日）。
resource "aws_kms_key" "backup" {
  description         = "${var.name} backup"
  enable_key_rotation = true
}

resource "aws_backup_vault" "this" {
  name        = var.name
  kms_key_arn = aws_kms_key.backup.arn
}

resource "aws_backup_plan" "monthly" {
  name = "${var.name}-monthly"

  rule {
    rule_name         = "monthly"
    target_vault_name = aws_backup_vault.this.name
    # 毎月 1 日 2:30（JST）
    schedule = "cron(30 17 L * ? *)"

    lifecycle {
      delete_after = 365
    }
  }
}

resource "aws_iam_role" "backup" {
  name = "${var.name}-backup"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "backup.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

resource "aws_iam_role_policy_attachment" "backup" {
  role       = aws_iam_role.backup.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AWSBackupServiceRolePolicyForBackup"
}

resource "aws_backup_selection" "database" {
  name         = var.name
  plan_id      = aws_backup_plan.monthly.id
  iam_role_arn = aws_iam_role.backup.arn
  resources    = [var.database_arn]
}

resource "aws_backup_vault_notifications" "this" {
  backup_vault_name   = aws_backup_vault.this.name
  sns_topic_arn       = aws_sns_topic.this["critical"].arn
  backup_vault_events = ["BACKUP_JOB_FAILED", "BACKUP_JOB_EXPIRED"]
}

resource "aws_sns_topic_policy" "critical" {
  arn = aws_sns_topic.this["critical"].arn
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = ["backup.amazonaws.com", "events.rds.amazonaws.com", "cloudwatch.amazonaws.com"] }
      Action    = "sns:Publish"
      Resource  = aws_sns_topic.this["critical"].arn
      Condition = { StringEquals = { "aws:SourceAccount" = var.account_id } }
    }]
  })
}
