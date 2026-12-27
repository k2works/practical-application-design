variable "name" {
  description = "リソース名の接頭辞"
  type        = string
}

variable "domain_name" {
  description = "外形監視で開く名前"
  type        = string
}

variable "alert_emails" {
  description = "通知の宛先。個人ではなく共有の連絡先にする"
  type        = list(string)
}

variable "load_balancer_arn_suffix" {
  type = string
}

variable "target_group_arn_suffix" {
  type = string
}

variable "certificate_arn" {
  type = string
}

variable "app_log_group_name" {
  description = "アプリケーションの構造化ログの保存先"
  type        = string
}

variable "database_identifier" {
  type = string
}

variable "database_arn" {
  type = string
}

variable "database_allocated_storage" {
  description = "保存領域（GB）。空きの閾値の計算に使う"
  type        = number
}

variable "account_id" {
  type = string
}
