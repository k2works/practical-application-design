# Terraform の状態の保存先（インフラ設計 13 章）。環境ごとのアカウントに 1 つ作る。

variable "account_id" {
  description = "作る先の AWS アカウント"
  type        = string
}

variable "environment" {
  type    = string
  default = "staging"
}

locals {
  name = "prodmgmt-${var.environment}-tfstate"
}

resource "aws_s3_bucket" "state" {
  bucket = "${local.name}-${var.account_id}"

  lifecycle {
    prevent_destroy = true
  }
}

resource "aws_s3_bucket_versioning" "state" {
  bucket = aws_s3_bucket.state.id
  versioning_configuration {
    status = "Enabled"
  }
}

resource "aws_s3_bucket_server_side_encryption_configuration" "state" {
  bucket = aws_s3_bucket.state.id
  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_public_access_block" "state" {
  bucket                  = aws_s3_bucket.state.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

# 同時に適用しないための鍵。Terraform を 1.11 以上に上げるときに、S3 の鍵（use_lockfile）へ移す。
resource "aws_dynamodb_table" "lock" {
  name         = "${local.name}-lock"
  billing_mode = "PAY_PER_REQUEST"
  hash_key     = "LockID"

  attribute {
    name = "LockID"
    type = "S"
  }
}

output "bucket" {
  value = aws_s3_bucket.state.bucket
}

output "lock_table" {
  value = aws_dynamodb_table.lock.name
}
