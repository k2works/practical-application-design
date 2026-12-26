variable "name" {
  description = "リソース名の接頭辞"
  type        = string
}

variable "vpc_id" {
  description = "私設の DNS 名を引ける VPC"
  type        = string
}

variable "subnet_ids" {
  description = "データ用サブネット（2 つの AZ）"
  type        = list(string)
}

variable "security_group_id" {
  description = "DB のセキュリティグループ"
  type        = string
}

variable "engine_version" {
  description = "PostgreSQL のメジャー版"
  type        = string
  default     = "18"
}

variable "instance_class" {
  type    = string
  default = "db.t4g.medium"
}

variable "allocated_storage" {
  description = "初期の保存領域（GB）"
  type        = number
  default     = 50
}

variable "max_allocated_storage" {
  description = "自動拡張の上限（GB）"
  type        = number
  default     = 200
}

variable "backup_retention_days" {
  description = "時点復旧の保持（日）"
  type        = number
  default     = 35
}

variable "private_zone_name" {
  description = "アプリケーションが接続に使う私設の DNS ゾーン"
  type        = string
  default     = "prodmgmt.internal"
}

variable "host_override" {
  description = "接続先を、復元した DB に向けるときの接続先。空なら、このモジュールの DB"
  type        = string
  default     = null
}
