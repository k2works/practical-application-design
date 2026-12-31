# RDS for PostgreSQL の単一 AZ。時点復旧は 35 日（インフラ設計 8）。
variable "name" { type = string }
variable "vpc_id" { type = string }
variable "subnet_ids" { type = list(string) }
variable "security_group_id" { type = string }
variable "instance_class" { type = string }
variable "backup_retention_days" { type = number }
variable "deletion_protection" { type = bool }

resource "aws_db_subnet_group" "this" {
  name       = var.name
  subnet_ids = var.subnet_ids
}

resource "aws_db_instance" "this" {
  identifier     = var.name
  engine         = "postgres"
  engine_version = "18"
  instance_class = var.instance_class
  db_name        = "accounting"

  # マスターのパスワードは RDS が作り、秘密情報の保管機能に置く（コードと状態に値を持たない）。
  username                    = "master"
  manage_master_user_password = true

  allocated_storage     = 20
  max_allocated_storage = 100
  storage_type          = "gp3"
  storage_encrypted     = true

  multi_az               = false
  publicly_accessible    = false
  db_subnet_group_name   = aws_db_subnet_group.this.name
  vpc_security_group_ids = [var.security_group_id]

  backup_retention_period = var.backup_retention_days
  backup_window           = "17:00-18:00"         # 日本時間の 2:00〜3:00
  maintenance_window      = "sat:18:30-sat:19:30" # 日本時間の日曜 3:30〜4:30
  copy_tags_to_snapshot   = true

  auto_minor_version_upgrade = true
  deletion_protection        = var.deletion_protection
  skip_final_snapshot        = false
  final_snapshot_identifier  = "${var.name}-final"
}

# アプリケーションは DB をこの名前で参照する。復旧では DB の識別子を付け替える（インフラ設計 8.6）。
resource "aws_route53_zone" "internal" {
  name = "${var.name}.internal"
  vpc {
    vpc_id = var.vpc_id
  }
}

resource "aws_route53_record" "database" {
  zone_id = aws_route53_zone.internal.zone_id
  name    = "db.${var.name}.internal"
  type    = "CNAME"
  ttl     = 60
  records = [aws_db_instance.this.address]
}

output "arn" { value = aws_db_instance.this.arn }
output "identifier" { value = aws_db_instance.this.identifier }
output "host" { value = aws_route53_record.database.fqdn }
output "master_secret_arn" { value = aws_db_instance.this.master_user_secret[0].secret_arn }
