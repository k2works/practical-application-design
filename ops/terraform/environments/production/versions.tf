terraform {
  required_version = ">= 1.9"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }

  # 状態の保存先は、使う直前に backend.hcl（コミットしない）で渡す。
  backend "s3" {}
}

provider "aws" {
  region              = "ap-northeast-1"
  allowed_account_ids = [var.account_id]

  default_tags {
    tags = {
      Project     = "production-management"
      Environment = "production"
      ManagedBy   = "terraform"
    }
  }
}

# Route 53 の外形監視の指標と通知は us-east-1 に置く
provider "aws" {
  alias               = "global"
  region              = "us-east-1"
  allowed_account_ids = [var.account_id]

  default_tags {
    tags = {
      Project     = "production-management"
      Environment = "production"
      ManagedBy   = "terraform"
    }
  }
}
