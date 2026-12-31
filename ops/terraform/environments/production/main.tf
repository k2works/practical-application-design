# production 環境。AWS アカウントは、ステージングと本番で分ける（インフラ設計 IA7）。
terraform {
  required_version = ">= 1.9"
  required_providers {
    aws = { source = "hashicorp/aws", version = "~> 6.0" }
  }
  # bucket は global で作ったものを、init のときに -backend-config で渡す。
  backend "s3" {
    key            = "production/terraform.tfstate"
    region         = "ap-northeast-1"
    dynamodb_table = "d-accounting-tfstate-lock"
  }
}

provider "aws" {
  region = "ap-northeast-1"
  default_tags {
    tags = { project = "d-accounting", environment = "production" }
  }
}

provider "aws" {
  alias  = "replica"
  region = "ap-northeast-3"
}

variable "certificate_arn" { type = string }
variable "image_tag" { type = string }
variable "alarm_email" { type = string }
# 復旧の間は 0 にして適用し、確認が終わるまで書き込みを止める。
variable "desired_count" {
  type    = number
  default = 1
}

locals {
  name = "d-accounting-production"
}

module "network" {
  source = "../../modules/network"
  name   = local.name
  cidr   = "10.10.0.0/16"
}

module "database" {
  source                = "../../modules/database"
  name                  = local.name
  vpc_id                = module.network.vpc_id
  subnet_ids            = module.network.data_subnet_ids
  security_group_id     = module.network.database_security_group_id
  instance_class        = "db.t4g.small"
  backup_retention_days = 35
  deletion_protection   = true
}

module "app" {
  desired_count         = var.desired_count
  source                = "../../modules/app"
  name                  = local.name
  vpc_id                = module.network.vpc_id
  public_subnet_ids     = module.network.public_subnet_ids
  alb_security_group_id = module.network.alb_security_group_id
  app_security_group_id = module.network.app_security_group_id
  database_host         = module.database.host
  master_secret_arn     = module.database.master_secret_arn
  certificate_arn       = var.certificate_arn
  image_tag             = var.image_tag
  cpu                   = 1024
  memory                = 2048
  alarm_email           = var.alarm_email
}

module "backup" {
  source       = "../../modules/backup"
  providers    = { aws = aws, aws.replica = aws.replica }
  name         = local.name
  database_arn = module.database.arn
  lock_vault   = true
}

module "ci" {
  source             = "../../modules/ci"
  name               = local.name
  repository         = "k2works/practical-application-design"
  github_environment = "production"
}

# 月の費用の目安（合計 6 万円以下。OI-010）を超えそうなら知らせる。1 ドル 150 円で換算。
resource "aws_budgets_budget" "monthly" {
  name         = local.name
  budget_type  = "COST"
  limit_amount = "266"
  limit_unit   = "USD"
  time_unit    = "MONTHLY"
  notification {
    comparison_operator        = "GREATER_THAN"
    threshold                  = 100
    threshold_type             = "PERCENTAGE"
    notification_type          = "FORECASTED"
    subscriber_email_addresses = [var.alarm_email]
  }
}

output "load_balancer_dns_name" { value = module.app.load_balancer_dns_name }
output "repository_urls" { value = module.app.repository_urls }
output "publish_role_arn" { value = module.ci.role_arn }
output "cluster_name" { value = module.app.cluster_name }
output "public_subnet_ids" { value = module.network.public_subnet_ids }
output "app_security_group_id" { value = module.network.app_security_group_id }
output "database_security_group_id" { value = module.network.database_security_group_id }
