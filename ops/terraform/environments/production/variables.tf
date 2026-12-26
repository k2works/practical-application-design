variable "account_id" {
  description = "作る先の AWS アカウント。違うアカウントの認証では何もしない"
  type        = string
}

variable "domain_name" {
  description = "本番を開く名前"
  type        = string
}

variable "hosted_zone_id" {
  description = "domain_name を管理する Route 53 の公開ゾーン"
  type        = string
}

variable "alert_emails" {
  description = "監視と費用の通知の宛先。共有の連絡先にする"
  type        = list(string)
}

variable "database_host_override" {
  description = "復元した DB に切り替えたときの接続先（インフラ設計 8.6）"
  type        = string
  default     = null
}

variable "image_tag" {
  description = "使うイメージの版（コミットの SHA）"
  type        = string
}

variable "desired_count" {
  description = "アプリケーションのタスクの数。DB の用意が済むまでは 0"
  type        = number
  default     = 0
}
