---
type: Playbook
title: "AWS ステージング・本番環境セットアップ手順書"
description: "ステージングと本番を AWS に作る手順。2026-12-31 の時点では準備だけで、適用していない。"
tags: [operation, playbook, setup, aws]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: infra
    resource: /design/architecture_infrastructure.md
    title: "インフラ設計"
---

# AWS ステージング・本番環境セットアップ手順書

**この手順は、まだ一度も適用していません。** 2026-12-31 の時点であるのは、構成のコード（`ops/terraform/`）と、手元の稽古だけです。第 3 章以降は、開発者の承認を得てから実行します。

## 1. 手元で確かめられること（クラウドを使わない）

| コマンド | 内容 |
| :--- | :--- |
| `npx gulp infra:validate` | Terraform の書式と文法。AWS の認証情報は要りません |
| `npx gulp infra:rehearse` | 手元の PostgreSQL で、DB の利用者の作成、移行用イメージでの移行、アプリケーション用の利用者での起動、整合の確認、ダンプからの復元を通します（Docker が必要。3 分ほど） |

## 2. 適用の前に用意するもの

| 用意するもの | 内容 |
| :--- | :--- |
| AWS アカウント 2 つ | ステージング用と本番用。組織のログインと多要素認証を設定し、長期の鍵を作らない |
| ドメイン名と証明書 | 利用する名前を決め、ACM（東京）で証明書を発行する。名前は未定です |
| 通知先のメールアドレス | アラームと費用の通知を受ける。`terraform.tfvars` に書く（コミットしない） |
| 初期パスワード | 経理担当者と責任者の分。初回のログインで変更させる |

## 3. 環境を作る（承認を得てから）

`{env}` は `staging` か `production` です。ステージングで通してから、本番を作ります。

1. 状態の保存先を作ります。`ops/terraform/global` で `terraform init` の後、`terraform apply -var environment={env}`。このディレクトリの状態は手元に残るので、環境ごとに別の作業場所で実行し、出力された `state_bucket` を控えます。
2. `ops/terraform/environments/{env}` で `terraform init -backend-config="bucket=<state_bucket>"`。
3. `terraform.tfvars.example` を `terraform.tfvars` に写して値を入れます。
4. レジストリと秘密の入れ物を先に作ります: `terraform apply -target=module.app.aws_ecr_repository.this -target=module.app.aws_secretsmanager_secret.this`。
5. 秘密の値を登録します。名前は `d-accounting-{env}/db-owner-password`、`db-app-password`、`initial-password-keiri`、`initial-password-sekinin` です。値は画面か、履歴に残らない方法で入れ、ファイルに書きません。
6. イメージを作って置きます。タグは `git rev-parse HEAD` の値です。

    ```bash
    aws ecr get-login-password --region ap-northeast-1 | docker login --username AWS --password-stdin <アカウント>.dkr.ecr.ap-northeast-1.amazonaws.com
    docker build --platform linux/amd64 --target runtime   -t <repository_urls.app>:<SHA> apps/accounting
    docker build --platform linux/amd64 --target migration -t <repository_urls.migration>:<SHA> apps/accounting
    docker push <repository_urls.app>:<SHA>
    docker push <repository_urls.migration>:<SHA>
    ```

7. `terraform plan` を読み、差分を確かめてから `terraform apply`。この時点では DB の利用者がないので、アプリケーションは起動に失敗して再試行します。
8. 一度きりのタスクを、順に実行します（第 4 章）: `init`（DB の利用者）→ `migration`（スキーマ）→ `verify`（整合の確認）。
9. サービスを入れ直します: `aws ecs update-service --cluster d-accounting-{env} --service d-accounting-{env} --force-new-deployment`。
10. ドメイン名を `load_balancer_dns_name` に向け、`https://<名前>/actuator/health` が `UP` であることを確かめ、ログインして仕訳一覧と試算表を表示します。
11. 通知先に届く確認メールを承認します。

## 4. 一度きりのタスクの実行

タスク定義は `d-accounting-{env}-init`、`-migration`、`-verify` です。サブネットとセキュリティグループは `terraform output` の値を使います。

```bash
aws ecs run-task --cluster d-accounting-{env} --task-definition d-accounting-{env}-migration \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[<subnet1>,<subnet2>],securityGroups=[<app_sg>],assignPublicIp=ENABLED}"
```

終了コードは `aws ecs describe-tasks` の `containers[0].exitCode`、出力は CloudWatch Logs の `/ecs/d-accounting-{env}` で確かめます。0 でなければ、次へ進みません。

## 5. 更新と切り戻し

- 更新: 新しい SHA のイメージを置き、`image_tag` を変えて `terraform apply`。スキーマの変更があるときは、先に `-target=module.app.aws_ecs_task_definition.this` を適用して `migration` を実行します。
- 切り戻し: `image_tag` を前の SHA に戻して `terraform apply`。スキーマは戻しません（後戻りできる変更を先に入れます）。

## 6. まだコードにしていないもの

適用の前か、本番の稼働の前に足します。

| 項目 | 設計 |
| :--- | :--- |
| 外部からの死活監視、ログ（ログイン失敗、403、監査の失敗）からのアラーム、RPO の監視 | インフラ設計 11 |
| WAF、接続元の制限 | インフラ設計 6.3 |
| 操作の記録（CloudTrail）の保存 | インフラ設計 11 |
| RDS の空き容量・接続数・CPU、バックアップの失敗、p95 の応答時間、証明書の期限のアラーム | インフラ設計 11 |
| 調査や部分復旧のために DB に入る経路（ECS Exec） | インフラ設計 6.4・12 |
| GitHub Actions からの自動デプロイと本番の承認 | インフラ設計 10。今あるのは、イメージを置くための役割だけです |
| 保管庫のロックの厳格なモード（管理者でも解除できない） | インフラ設計 8.3。解除できなくなるので、本番を作る前に判断します。今は解除できるモードです |

費用は公式の料金計算ツールで未確認です。適用の前に確かめます（月 6 万円以下、OI-010）。
