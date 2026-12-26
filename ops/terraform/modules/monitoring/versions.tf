terraform {
  required_version = ">= 1.9"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
      # Route 53 の外形監視の指標は us-east-1 にだけ出る
      configuration_aliases = [aws.global]
    }
  }
}
