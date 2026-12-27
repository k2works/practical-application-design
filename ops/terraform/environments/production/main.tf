# 本番。ステージングと同じモジュールを、本番の規模で使い、監視と月次バックアップを足す（インフラ設計 5、8、11 章）。

locals {
  name              = "prodmgmt-production"
  allocated_storage = 50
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

  instance_class        = "db.t4g.medium"
  allocated_storage     = local.allocated_storage
  max_allocated_storage = 200
  backup_retention_days = 35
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
  cpu           = 1024
  memory        = 2048
}

module "monitoring" {
  source = "../../modules/monitoring"
  providers = {
    aws        = aws
    aws.global = aws.global
  }

  name         = local.name
  account_id   = var.account_id
  domain_name  = var.domain_name
  alert_emails = var.alert_emails

  load_balancer_arn_suffix   = module.app.load_balancer_arn_suffix
  target_group_arn_suffix    = module.app.target_group_arn_suffix
  certificate_arn            = module.app.certificate_arn
  app_log_group_name         = module.app.app_log_group_name
  database_identifier        = module.database.identifier
  database_arn               = module.database.arn
  database_allocated_storage = local.allocated_storage
}

# 見積もり（月 170 USD）を超えそうなときに知らせる。止めはしない。
resource "aws_budgets_budget" "monthly" {
  name         = local.name
  budget_type  = "COST"
  limit_amount = "220"
  limit_unit   = "USD"
  time_unit    = "MONTHLY"

  dynamic "notification" {
    for_each = { ACTUAL = 80, FORECASTED = 100 }
    content {
      comparison_operator        = "GREATER_THAN"
      notification_type          = notification.key
      threshold                  = notification.value
      threshold_type             = "PERCENTAGE"
      subscriber_email_addresses = var.alert_emails
    }
  }
}
