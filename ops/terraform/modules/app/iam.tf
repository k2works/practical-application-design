# タスクごとに実行ロールを分け、アプリケーションが所有者とマスターの秘密情報を読めないようにする（インフラ設計 8.2）。

locals {
  readable_secrets = {
    app = [
      aws_secretsmanager_secret.this["app"].arn,
      aws_secretsmanager_secret.this["initial_admin"].arn,
    ]
    init = [
      var.database_master_secret_arn,
      aws_secretsmanager_secret.this["owner"].arn,
      aws_secretsmanager_secret.this["app"].arn,
    ]
    migrate = [
      aws_secretsmanager_secret.this["owner"].arn,
    ]
  }
}

resource "aws_iam_role" "execution" {
  for_each = local.readable_secrets
  name     = "${var.name}-${each.key}-execution"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Action    = "sts:AssumeRole"
      Principal = { Service = "ecs-tasks.amazonaws.com" }
    }]
  })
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
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "secretsmanager:GetSecretValue"
      Resource = each.value
    }]
  })
}
