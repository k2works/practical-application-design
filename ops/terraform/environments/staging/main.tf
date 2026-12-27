# ステージング。本番と同じモジュールを、小さい規模で使う（インフラ設計 9 章）。

locals {
  name = "prodmgmt-staging"
}

module "network" {
  source = "../../modules/network"
  name   = local.name
}

module "database" {
  source            = "../../modules/database"
  name              = local.name
  vpc_id            = module.network.vpc_id
  subnet_ids        = module.network.data_subnet_ids
  security_group_id = module.network.database_security_group_id

  instance_class        = "db.t4g.micro"
  allocated_storage     = 20
  max_allocated_storage = 50
  backup_retention_days = 7
  host_override         = var.database_host_override
}

module "app" {
  source = "../../modules/app"
  name   = local.name

  vpc_id                = module.network.vpc_id
  public_subnet_ids     = module.network.public_subnet_ids
  alb_security_group_id = module.network.alb_security_group_id
  app_security_group_id = module.network.app_security_group_id

  domain_name    = var.domain_name
  hosted_zone_id = var.hosted_zone_id

  database_url               = "jdbc:postgresql://${module.database.host}:${module.database.port}/prodmgmt?sslmode=require"
  database_master_secret_arn = module.database.master_secret_arn

  image_tag     = var.image_tag
  desired_count = var.desired_count
  cpu           = 512
  memory        = 1024
}

# 見積もり（月 77 USD）を超えそうなときに知らせる。止めはしない（インフラ設計 11 章）。
resource "aws_budgets_budget" "monthly" {
  name         = local.name
  budget_type  = "COST"
  limit_amount = "100"
  limit_unit   = "USD"
  time_unit    = "MONTHLY"

  dynamic "notification" {
    for_each = { ACTUAL = 80, FORECASTED = 100 }
    content {
      comparison_operator        = "GREATER_THAN"
      notification_type          = notification.key
      threshold                  = notification.value
      threshold_type             = "PERCENTAGE"
      subscriber_email_addresses = [var.budget_email]
    }
  }
}
