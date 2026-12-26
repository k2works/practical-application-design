# AWS に接続しない模擬プロバイダーで、通信の許可（インフラ設計 6.1、6.2）を確かめる。
mock_provider "aws" {}

variables {
  name = "test"
}

run "アプリケーションはALBからだけ受け付ける" {
  command = apply

  assert {
    condition     = aws_vpc_security_group_ingress_rule.app_from_alb.referenced_security_group_id == aws_security_group.alb.id
    error_message = "アプリケーションの許可元は ALB だけです"
  }
  assert {
    condition     = aws_vpc_security_group_ingress_rule.app_from_alb.cidr_ipv4 == null
    error_message = "アプリケーションをアドレスの範囲に公開しません"
  }
}

run "DBはアプリケーションと移行用タスクからだけ受け付ける" {
  command = apply

  assert {
    condition = toset([for rule in aws_vpc_security_group_ingress_rule.database : rule.referenced_security_group_id]) == toset([
      aws_security_group.app.id, aws_security_group.migration.id
    ])
    error_message = "DB の許可元はアプリケーションと移行用タスクだけです"
  }
  assert {
    condition     = alltrue([for rule in aws_vpc_security_group_ingress_rule.database : rule.from_port == 5432 && rule.to_port == 5432])
    error_message = "DB で開くのは 5432 だけです"
  }
}

run "データ用サブネットはインターネットへの経路を持たない" {
  command = apply

  assert {
    condition     = alltrue([for route in aws_route.public_internet : route.route_table_id != aws_route_table.data.id])
    error_message = "データ用の経路表にインターネットの経路を足しません"
  }
  assert {
    condition     = length(aws_subnet.data) == 2 && alltrue([for subnet in aws_subnet.data : !subnet.map_public_ip_on_launch])
    error_message = "データ用サブネットは 2 つで、公開アドレスを付けません"
  }
}

run "インターネットから受け付けるのはALBの80と443だけ" {
  command = apply

  assert {
    condition = toset([
      for rule in aws_vpc_security_group_ingress_rule.alb_from_internet : "${rule.from_port}-${rule.to_port}"
    ]) == toset(["80-80", "443-443"])
    error_message = "ALB で開くのは 80 と 443 だけです"
  }
  assert {
    condition     = alltrue([for rule in aws_vpc_security_group_ingress_rule.database : rule.cidr_ipv4 == null])
    error_message = "DB をアドレスの範囲に公開しません"
  }
}

run "外向きはHTTPSとDBだけ" {
  command = apply

  assert {
    condition     = alltrue([for rule in aws_vpc_security_group_egress_rule.https : rule.from_port == 443 && rule.to_port == 443])
    error_message = "インターネットへ出る通信は 443 だけです"
  }
  assert {
    condition     = alltrue([for rule in aws_vpc_security_group_egress_rule.to_database : rule.referenced_security_group_id == aws_security_group.database.id])
    error_message = "5432 で出る先は DB だけです"
  }
}
