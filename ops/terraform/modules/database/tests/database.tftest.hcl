# AWS に接続しない模擬プロバイダーで、DB の構成（インフラ設計 8.1、8.3）を確かめる。
mock_provider "aws" {
  mock_resource "aws_kms_key" {
    defaults = {
      arn = "arn:aws:kms:ap-northeast-1:123456789012:key/00000000-0000-0000-0000-000000000000"
    }
  }
}

variables {
  name              = "test"
  vpc_id            = "vpc-test"
  subnet_ids        = ["subnet-a", "subnet-c"]
  security_group_id = "sg-db"
}

run "公開せず暗号化して消せないようにする" {
  command = apply

  assert {
    condition     = !aws_db_instance.this.publicly_accessible
    error_message = "DB は公開しません"
  }
  assert {
    condition     = aws_db_instance.this.storage_encrypted && aws_db_instance.this.deletion_protection && !aws_db_instance.this.skip_final_snapshot
    error_message = "暗号化、削除の保護、最終スナップショットが必要です"
  }
  assert {
    condition     = aws_db_instance.this.backup_retention_period == 35
    error_message = "時点復旧の保持は 35 日が既定です"
  }
  assert {
    condition     = aws_db_instance.this.manage_master_user_password && aws_db_instance.this.password == null
    error_message = "マスターのパスワードは秘密情報の保管機能に任せ、コードに書きません"
  }
}

run "暗号化していない接続を断る" {
  command = apply

  assert {
    condition     = anytrue([for p in aws_db_parameter_group.this.parameter : p.name == "rds.force_ssl" && p.value == "1"])
    error_message = "DB への接続は TLS を必須にします"
  }
}

run "復元したDBに接続先を向けられる" {
  command = apply

  variables {
    host_override = "restored.example.internal"
  }

  assert {
    condition     = contains(aws_route53_record.database.records, "restored.example.internal")
    error_message = "接続先の名前を、復元した DB に向けます"
  }
}
