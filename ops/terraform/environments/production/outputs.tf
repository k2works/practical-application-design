output "database_host" {
  value = module.database.host
}

output "database_master_secret_arn" {
  value = module.database.master_secret_arn
}

output "url" {
  value = module.app.url
}

output "cluster_name" {
  value = module.app.cluster_name
}

output "repository_url" {
  value = module.app.repository_url
}

output "secret_names" {
  value = module.app.secret_names
}

output "task_families" {
  value = module.app.task_families
}

output "public_subnet_ids" {
  value = module.network.public_subnet_ids
}

output "migration_security_group_id" {
  value = module.network.migration_security_group_id
}

output "database_identifier" {
  value = module.database.identifier
}

output "database_subnet_group_name" {
  value = module.database.subnet_group_name
}

output "database_parameter_group_name" {
  value = module.database.parameter_group_name
}

output "database_security_group_id" {
  value = module.network.database_security_group_id
}
