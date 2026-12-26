# 通信の許可（インフラ設計 6.2）。許可元はアドレスではなくセキュリティグループで限る。

resource "aws_security_group" "alb" {
  name        = "${var.name}-alb"
  description = "load balancer"
  vpc_id      = aws_vpc.this.id
}

resource "aws_security_group" "app" {
  name        = "${var.name}-app"
  description = "application task"
  vpc_id      = aws_vpc.this.id
}

resource "aws_security_group" "migration" {
  name        = "${var.name}-migration"
  description = "schema migration task"
  vpc_id      = aws_vpc.this.id
}

resource "aws_security_group" "database" {
  name        = "${var.name}-database"
  description = "database"
  vpc_id      = aws_vpc.this.id
}

# 80 は HTTPS への転送にだけ使う
resource "aws_vpc_security_group_ingress_rule" "alb_from_internet" {
  for_each          = toset(["80", "443"])
  security_group_id = aws_security_group.alb.id
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = tonumber(each.value)
  to_port           = tonumber(each.value)
}

resource "aws_vpc_security_group_egress_rule" "alb_to_app" {
  security_group_id            = aws_security_group.alb.id
  referenced_security_group_id = aws_security_group.app.id
  ip_protocol                  = "tcp"
  from_port                    = var.app_port
  to_port                      = var.app_port
}

resource "aws_vpc_security_group_ingress_rule" "app_from_alb" {
  security_group_id            = aws_security_group.app.id
  referenced_security_group_id = aws_security_group.alb.id
  ip_protocol                  = "tcp"
  from_port                    = var.app_port
  to_port                      = var.app_port
}

locals {
  database_clients = {
    app       = aws_security_group.app.id
    migration = aws_security_group.migration.id
  }
}

resource "aws_vpc_security_group_ingress_rule" "database" {
  for_each                     = local.database_clients
  security_group_id            = aws_security_group.database.id
  referenced_security_group_id = each.value
  ip_protocol                  = "tcp"
  from_port                    = 5432
  to_port                      = 5432
}

resource "aws_vpc_security_group_egress_rule" "to_database" {
  for_each                     = local.database_clients
  security_group_id            = each.value
  referenced_security_group_id = aws_security_group.database.id
  ip_protocol                  = "tcp"
  from_port                    = 5432
  to_port                      = 5432
}

# イメージの取得、ログ、秘密情報は HTTPS だけ
resource "aws_vpc_security_group_egress_rule" "https" {
  for_each          = local.database_clients
  security_group_id = each.value
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 443
  to_port           = 443
}

# VPC に初めからある既定のセキュリティグループは、何も通さない形にして使わない
resource "aws_default_security_group" "unused" {
  vpc_id = aws_vpc.this.id
}
