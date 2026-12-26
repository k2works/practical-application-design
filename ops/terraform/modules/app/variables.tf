variable "name" {
  description = "リソース名の接頭辞"
  type        = string
}

variable "vpc_id" {
  type = string
}

variable "public_subnet_ids" {
  description = "ALB とタスクを置くサブネット（2 つの AZ）"
  type        = list(string)
}

variable "alb_security_group_id" {
  type = string
}

variable "app_security_group_id" {
  type = string
}

variable "app_port" {
  type    = number
  default = 8080
}

variable "domain_name" {
  description = "利用者が開く名前。証明書もこの名前で作る"
  type        = string
}

variable "hosted_zone_id" {
  description = "domain_name を管理する Route 53 の公開ゾーン（先に用意しておく）"
  type        = string
}

variable "database_url" {
  description = "JDBC の URL"
  type        = string
}

variable "database_master_secret_arn" {
  description = "RDS が作ったマスターの資格情報。利用者の用意（init）だけが読む"
  type        = string
}

variable "image_tag" {
  description = "使うイメージの版（コミットの SHA）"
  type        = string
}

variable "desired_count" {
  description = "アプリケーションのタスクの数。DB の用意が済むまでは 0 にする"
  type        = number
  default     = 1
}

variable "cpu" {
  type    = number
  default = 1024
}

variable "memory" {
  type    = number
  default = 2048
}

variable "log_retention_days" {
  type    = number
  default = 90
}

variable "deletion_protection" {
  description = "ALB を誤って消さないための保護"
  type        = bool
  default     = true
}
