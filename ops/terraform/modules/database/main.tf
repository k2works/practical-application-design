# RDS for PostgreSQL（インフラ設計 8 章）。単一 AZ、非公開、暗号化、時点復旧。

resource "aws_kms_key" "database" {
  description         = "${var.name} database"
  enable_key_rotation = true
}

resource "aws_db_subnet_group" "this" {
  name       = var.name
  subnet_ids = var.subnet_ids
}

resource "aws_db_parameter_group" "this" {
  name   = var.name
  family = "postgres${var.engine_version}"

  parameter {
    name  = "rds.force_ssl"
    value = "1"
  }
}

resource "aws_db_instance" "this" {
  identifier     = var.name
  engine         = "postgres"
  engine_version = var.engine_version
  instance_class = var.instance_class
  db_name        = "prodmgmt"

  # マスターは利用者の作成にだけ使う。パスワードは RDS が作り、秘密情報の保管機能に置く。
  username                    = "prodmgmt_master"
  manage_master_user_password = true

  storage_type          = "gp3"
  allocated_storage     = var.allocated_storage
  max_allocated_storage = var.max_allocated_storage
  storage_encrypted     = true
  kms_key_id            = aws_kms_key.database.arn

  multi_az               = false
  publicly_accessible    = false
  db_subnet_group_name   = aws_db_subnet_group.this.name
  vpc_security_group_ids = [var.security_group_id]
  parameter_group_name   = aws_db_parameter_group.this.name

  # 時刻は UTC。日曜の未明（JST）に保守する。
  backup_retention_period    = var.backup_retention_days
  backup_window              = "17:00-17:30"
  maintenance_window         = "sat:18:00-sat:19:00"
  auto_minor_version_upgrade = true
  copy_tags_to_snapshot      = true

  deletion_protection       = true
  skip_final_snapshot       = false
  final_snapshot_identifier = "${var.name}-final"
}

# 復元した DB への切り替えは、この名前の付け替えで行う（インフラ設計 8.6）
resource "aws_route53_zone" "private" {
  name = var.private_zone_name

  vpc {
    vpc_id = var.vpc_id
  }
}

resource "aws_route53_record" "database" {
  zone_id = aws_route53_zone.private.zone_id
  name    = "db.${var.private_zone_name}"
  type    = "CNAME"
  ttl     = 30
  # 復元した DB へ切り替えるときは、その接続先を渡す（インフラ設計 8.6）
  records = [coalesce(var.host_override, aws_db_instance.this.address)]
}
