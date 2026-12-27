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

output "load_balancer_arn_suffix" {
  value = aws_lb.this.arn_suffix
}

output "target_group_arn_suffix" {
  value = aws_lb_target_group.app.arn_suffix
}

output "certificate_arn" {
  value = aws_acm_certificate.this.arn
}

output "app_log_group_name" {
  value = aws_cloudwatch_log_group.this["app"].name
}

output "task_families" {
  value = { for key, task in aws_ecs_task_definition.this : key => task.family }
}
