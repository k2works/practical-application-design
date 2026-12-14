---
type: Playbook
title: "AWS ステージングの準備"
description: "AWS を使うと決めるまでの準備。Terraform の構成、手元でできる検査、使う前に決めること、適用の入口の手順。"
tags: [operation, playbook, aws, terraform]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: adr-009
    resource: /adr/009-aws-single-configuration-with-terraform.md
    title: "ADR-009"
---

# AWS ステージングの準備

AWS は **準備だけ** の段階です。リソースは作っていません。関係者が触る環境は、当面 Heroku のデモ環境です。

## 構成

| 場所 | 内容 |
| :--- | :--- |
| `infra/terraform/modules/network/` | VPC、公開用とデータ用のサブネット、通信の許可、S3 のエンドポイント |
| `infra/terraform/modules/database/` | RDS for PostgreSQL（非公開、暗号化、時点復旧、削除の保護）、接続に使う私設の DNS 名 |
| `infra/terraform/environments/staging/` | ステージング（小さい規模） |

ECS、ALB、CI/CD、監視、大阪への複製、本番の環境定義は、まだ書いていません。

## 手元でできる検査

AWS の認証は要りません。

```bash
cd infra/terraform
terraform fmt -recursive -check
for d in modules/network modules/database; do
  terraform -chdir=$d init -backend=false
  terraform -chdir=$d validate
  terraform -chdir=$d test      # 模擬プロバイダーで、通信の許可と DB の保護を確かめる
done
terraform -chdir=environments/staging init -backend=false
terraform -chdir=environments/staging validate
```

## 使う前に決めること

| # | 内容 |
| :--- | :--- |
| 1 | AWS のアカウント（ステージングと本番は分ける）、MFA、費用の上限とアラート |
| 2 | Terraform の状態の保存先（S3 と排他）。`environments/global/` として追加する |
| 3 | PostgreSQL 18 が東京リージョンの RDS で使えること |
| 4 | 公式の料金計算ツールでの月額の見積もり |

## 適用の手順（未実施）

決めた後に、状態の保存先を `backend.hcl`（コミットしない）に書き、**計画の差分を人が確認してから** 適用します。

```bash
cd infra/terraform/environments/staging
terraform init -backend-config=backend.hcl
terraform plan -out=staging.tfplan
terraform apply staging.tfplan   # 人の承認が必要
```

- DB の利用者（所有者、アプリケーション用）の作成は、移行用タスクで行います（インフラ設計 8.2）。まだありません。
- `validate` と模擬のテストは、実際に作れることまでは保証しません。
