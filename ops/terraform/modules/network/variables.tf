variable "name" {
  description = "リソース名の接頭辞"
  type        = string
}

variable "vpc_cidr" {
  description = "VPC のアドレスの範囲"
  type        = string
  default     = "10.0.0.0/16"
}

variable "availability_zones" {
  description = "2 つの AZ（ALB と DB のサブネットグループが 2 つを要求する）"
  type        = list(string)
  default     = ["ap-northeast-1a", "ap-northeast-1c"]

  validation {
    condition     = length(var.availability_zones) == 2
    error_message = "AZ は 2 つ指定します。"
  }
}

variable "app_port" {
  description = "アプリケーションの待ち受けポート"
  type        = number
  default     = 8080
}
