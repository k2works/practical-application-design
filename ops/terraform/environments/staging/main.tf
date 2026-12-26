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
}
