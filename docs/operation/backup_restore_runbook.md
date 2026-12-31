---
type: Playbook
title: "バックアップと復旧訓練の手順書"
description: "RDS の時点復旧と大阪の複製からの復元、復旧後の確認、復旧訓練の記録の手順。"
tags: [operation, playbook, backup, restore]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: infra
    resource: /design/architecture_infrastructure.md
    title: "インフラ設計"
  - id: operation
    resource: /design/operation.md
    title: "運用要件"
---

# バックアップと復旧訓練の手順書

**AWS の手順は、ステージングを作ってから訓練して直します。** 手元で訓練できるのは、ダンプからの復元と整合の確認までです（`npx gulp infra:rehearse`）。

確定した仕訳の誤りは、復旧ではなく訂正の仕訳で直します（ADR-002）。復旧で戻すのは、データの破損に限ります。

## 1. 自動のバックアップ

| 種類 | 保持 | 定義 |
| :--- | :--- | :--- |
| 時点復旧（RDS） | 本番 35 日、ステージング 7 日 | `modules/database` |
| 日次・月次・年次と、大阪への複製 | 35 日、12 か月、7 年 | `modules/backup` |

週に 1 回、AWS Backup のジョブに失敗がないことを確かめます。

## 2. 時点復旧（別の名前の DB を作る）

```bash
aws rds restore-db-instance-to-point-in-time \
  --source-db-instance-identifier d-accounting-{env} \
  --target-db-instance-identifier d-accounting-{env}-restored \
  --restore-time <UTC の日時> \
  --db-subnet-group-name d-accounting-{env} \
  --vpc-security-group-ids <database_security_group_id の出力> \
  --no-publicly-accessible
```

大阪の複製（保管庫 `d-accounting-{env}-replica`）からの復元は、手順も役割もまだありません。東京の広域障害は対象外です（インフラ設計 8.5）。

## 3. 復元した DB の確認

`verify` タスクを、接続先を復元した DB にして実行します。

```bash
aws ecs run-task --cluster d-accounting-{env} --task-definition d-accounting-{env}-verify \
  --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[<subnet1>,<subnet2>],securityGroups=[<app_sg>],assignPublicIp=ENABLED}" \
  --overrides '{"containerOverrides":[{"name":"verify","environment":[{"name":"PGHOST","value":"<復元した DB の接続先>"}]}]}'
```

`ops/sql/verify_restore.sql` が確かめるのは次の 5 つです。1 つでも違えば、タスクは失敗します。

- 確定した仕訳の貸借が一致する
- 月次残高の借方と貸方が、仕訳の明細の合計と一致する（期首残高の仕訳を除く）
- 年度の最初の月の月初残高が、期首残高の仕訳の合計と一致する
- 仕訳番号が年度ごとに欠番なく、採番の記録と一致する
- アプリケーション用の利用者が、監査ログに追記だけできる

次は SQL で確かめていないので、人が確かめます: 全期間の試算表の貸借一致（画面）、仕訳番号の欠番と重複、会計期間の状態が最後の操作と一致すること（締めの承認が失われていれば、社長に再承認を依頼する）、監査ログの欠けた区間。

## 4. 全面復旧の切り替え

1. `terraform apply -var desired_count=0` で、書き込みを止めます。切り替えの前に、第 3 章の確認を復元した DB で済ませます。
2. 元の DB の名前を `-old` に変え、復元した DB の名前を `d-accounting-{env}` にします（`aws rds modify-db-instance --new-db-instance-identifier ... --apply-immediately`）。接続先の名前が元と同じになります。
3. 時点復旧した DB には、マスターの秘密がありません。`aws rds modify-db-instance --db-instance-identifier d-accounting-{env} --manage-master-user-password --apply-immediately` で作り直します。
4. Terraform の状態を差し替えます: `terraform state rm module.database.aws_db_instance.this` の後、`terraform import module.database.aws_db_instance.this d-accounting-{env}`。`terraform plan -var desired_count=0` の差分（秘密の ARN に伴う `init` タスクの変更を含む）を確かめて適用します。
5. 第 3 章の確認を通したら、`terraform apply` で希望数を 1 に戻し、画面の表示を確かめます。

元の DB は、原因の調査が終わるまで消しません。

## 5. 復旧訓練

リリース前に 1 回、以降は半年に 1 回、月次の締めの期間を避けて、ステージングで行います。本番のデータは持ち込みません。

| 記録すること | 目標 |
| :--- | :--- |
| 開始から、試算表が表示できるまでの時間 | 4 時間以内 |
| 目印の仕訳のうち、失われた範囲 | 15 分以内 |
| 第 3 章の確認の結果と、手順の直した点 | すべて一致 |

| 実施日 | 種類 | 復旧の時間 | 失われた範囲 | 結果 |
| :--- | :--- | :--- | :--- | :--- |
| 2026-12-31 | 手元のダンプからの復元（空の DB） | 数秒 | なし | 整合の確認は一致。RDS の訓練ではありません |
