output "url" {
  value = "https://${aws_route53_record.app.name}"
}

output "cluster_name" {
  value = aws_ecs_cluster.this.name
}

output "repository_url" {
  value = aws_ecr_repository.this.repository_url
}

output "secret_names" {
  description = "値を登録する秘密情報"
  value       = { for key, secret in aws_secretsmanager_secret.this : key => secret.name }
}

output "task_families" {
  value = { for key, task in aws_ecs_task_definition.this : key => task.family }
}
