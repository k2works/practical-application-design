output "host" {
  description = "アプリケーションと移行用タスクが接続する名前"
  value       = aws_route53_record.database.name
}

output "port" {
  value = aws_db_instance.this.port
}

output "master_secret_arn" {
  description = "マスターの資格情報の保管先（移行用タスクの初期化で使う）"
  value       = one(aws_db_instance.this.master_user_secret[*].secret_arn)
}

output "identifier" {
  value = aws_db_instance.this.identifier
}

output "arn" {
  value = aws_db_instance.this.arn
}

output "subnet_group_name" {
  value = aws_db_subnet_group.this.name
}

output "parameter_group_name" {
  value = aws_db_parameter_group.this.name
}
