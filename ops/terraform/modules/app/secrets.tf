# 秘密情報の入れ物だけを作る。値は運用タスクが登録し、状態やコードには残さない（インフラ設計 13 章）。

locals {
  secrets = {
    owner         = "DB の所有者のパスワード。移行用タスクだけが読む"
    app           = "DB のアプリケーション用の利用者のパスワード"
    initial_admin = "最初の管理者のパスワード"
  }
}

resource "aws_secretsmanager_secret" "this" {
  for_each    = local.secrets
  name        = "${var.name}/${each.key}"
  description = each.value
}
