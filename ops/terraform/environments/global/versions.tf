terraform {
  required_version = ">= 1.9"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }

  # 保存先そのものを作るので、ここの状態だけは手元に置く。失っても、バケットと表を import すれば戻せる。
}

provider "aws" {
  region              = "ap-northeast-1"
  allowed_account_ids = [var.account_id]

  default_tags {
    tags = {
      Project     = "production-management"
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}
