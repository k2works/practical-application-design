---
type: Guide
title: "AWS 本番環境セットアップ手順書"
description: "C 社 生産管理システムの本番を AWS に作り、監視し、復旧する手順。"
tags: [operation, aws, terraform, production]
status: draft
sources:
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: operation
    resource: /design/operation.md
    title: "運用要件"
generated: { by: claude-code/2.1.352, at: 2026-12-27T00:35:28Z }
---

# AWS 本番環境セットアップ手順書

> **状態**：準備だけを済ませました。**AWS には、まだ何も作っていません。** 3 章から先は費用がかかるものを作るので、利用者が「作ってよい」と決めてから始めます。AWS に対しては一度も実行していないので、最初の構築で手順を直します。

## 概要

| 項目 | 内容 |
| :--- | :--- |
| 場所 | AWS の東京リージョン。ステージングとは別のアカウント |
| 構成 | VPC、ALB（HTTPS）、ECS Fargate 1 つ（1 vCPU、2 GB）、RDS for PostgreSQL 18（`db.t4g.medium`、単一 AZ、時点復旧 35 日） |
| 監視 | 外形監視、5xx、応答時間、DB の容量と負荷、バックアップの失敗、証明書の期限、費用 |
| 費用 | 月に約 170 USD（約 2.5 万円、税抜。[見積もり](../design/architecture_infrastructure.md)の 14 章）。作った時から課金が始まる |
| コード | `ops/terraform/environments/production` |

見積もりには、監視の一部（外形監視、操作の履歴、月次バックアップの保存）の費用が入っていません。少額の見込みですが、単価は確かめていません。

## 1. 始める前に決めること

| # | 決めること | 決める人 | 使う場所 |
| :--- | :--- | :--- | :--- |
| 1 | 費用をかけて作ってよいか | 利用者（社長の合意） | 3 章に進む条件 |
| 2 | 本番の AWS アカウント。ルートは使わず、多要素認証をかける | 開発者 | `account_id` |
| 3 | 開く名前（独自ドメイン）と、Route 53 の公開ゾーン | 開発者、管理部門 | `domain_name`、`hosted_zone_id` |
| 4 | 監視と費用の通知を受ける、共有のメールアドレス | 開発者、管理部門 | `alert_emails` |
| 5 | ステージングを作るか。作らないと、本番の前の確認と復旧訓練の場所がない | 利用者 | 4 章、7 章 |

## 2. 準備（AWS に何も作らない）

```powershell
npx gulp infra:check
```

```powershell
Copy-Item ops/terraform/environments/production/terraform.tfvars.example ops/terraform/environments/production/terraform.tfvars
```

```powershell
Copy-Item ops/terraform/environments/production/backend.hcl.example ops/terraform/environments/production/backend.hcl
```

コピーした 2 つのファイルに、決めた値を書きます。どちらもコミットしません。AWS へのログインは人が行い、一時的な認証を使います。

```powershell
npx gulp infra:production:preflight
```

PostgreSQL 18 を使えないと出たときは、[ステージングの手順書](aws_staging_setup.md)の「使えないとき」と同じ判断をします。

## 3. 構築（費用がかかる）

| 順 | コマンド | 内容 |
| :--- | :--- | :--- |
| 1 | `npx gulp infra:production:state` | Terraform の状態の保存先を作る。`yes` と入力するまで作らない |
| 2 | `npx gulp infra:production:plan` | 作るものの一覧と、計画の番号を出す |
| 3 | 計画を読み、承認する | 数、規模、公開の範囲を見る |
| 4 | `npx gulp infra:production:apply` | 承認した番号の計画だけを適用する |
| 5 | `npx gulp infra:production:secrets` | パスワードを作って登録する |
| 6 | `npx gulp infra:production:image` | コミットした版のイメージを作り、レジストリに置く |
| 7 | `npx gulp infra:production:db:init` | DB の利用者を用意する |
| 8 | `npx gulp infra:production:db:migrate` | 表と権限を用意する |
| 9 | 2〜4 をもう一度（タスクの数を 1 にする） | アプリケーションを起動する |
| 10 | `npx gulp infra:production:status` | 稼働の確認が `200` と `UP` を返す |

4 と 9 では、承認した計画の番号を渡します。

```powershell
$env:PRODUCTION_APPROVED_PLAN = '<計画の番号>'; npx gulp infra:production:apply
```

9 の計画では、6 で置いたイメージの版と、タスクの数を渡します。

```powershell
$env:PRODUCTION_IMAGE_TAG = '<6 のコミットの SHA>'; $env:PRODUCTION_DESIRED_COUNT = '1'; npx gulp infra:production:plan
```

> **注意**：`PRODUCTION_DESIRED_COUNT` を渡さない計画は、タスクの数を 0 にします。

### 構築の後に確かめること

- [ ] `http://` で開くと `https://` に移り、最初の管理者でログインできる
- [ ] 最初の管理者のパスワードを変え、管理者を 2 人以上にする
- [ ] DB とタスクに、インターネットから直接つながらない
- [ ] 通知の確認のメールを、宛先の全員が承認した（3 つの通知先がある）
- [ ] 外形監視が成功している

## 4. 版の入れ替え

自動の配備（Bolt 19-4）は、まだありません。手で入れ替えるときは、サービス時間の外に、月曜を避けて行います。止まる時間があります。

`PRODUCTION_IMAGE_TAG` と `PRODUCTION_DESIRED_COUNT` は、同じシェルに残ります。前の操作の値を使わないように、次のとおり毎回指定します。

1. `npx gulp infra:production:db:restorable` で、戻せる時刻を記録する
2. 版の指定を外して、イメージを置く（いまのコミットが版になる）

   ```powershell
   Remove-Item Env:PRODUCTION_IMAGE_TAG -ErrorAction SilentlyContinue; npx gulp infra:production:image
   ```

3. 新しい版で、タスクの数を 0 にした計画を読み、承認して適用する

   ```powershell
   $env:PRODUCTION_IMAGE_TAG = '<新しい版の SHA>'; $env:PRODUCTION_DESIRED_COUNT = '0'; npx gulp infra:production:plan
   ```

4. `npx gulp infra:production:db:migrate`
5. タスクの数を 1 にした計画を読み、承認して適用し、`npx gulp infra:production:status` で確かめる

   ```powershell
   $env:PRODUCTION_IMAGE_TAG = '<新しい版の SHA>'; $env:PRODUCTION_DESIRED_COUNT = '1'; npx gulp infra:production:plan
   ```

切り戻しは、5 の版に、前の版のコミットの SHA を指定して行います。表の変更は戻りません。

## 5. 監視と通知

| 監視 | 警告 | 重大 |
| :--- | :--- | :--- |
| 外形監視（30 秒ごと） | — | 3 分続けて失敗 |
| 動いているタスク | — | 3 分続けてない |
| 5xx の割合（5 分） | 1% 超 | 5% 超 |
| 応答時間の p95（仮定） | 3 秒超が 10 分 | 6 秒超が 5 分 |
| DB の空き | 30% 未満 | 15% 未満 |
| DB の CPU、バーストの余力、接続数 | 超えたら通知 | — |
| 証明書の期限 | 30 日前 | 7 日前 |
| DB の障害、バックアップの失敗 | — | 通知 |
| 監査の記録の失敗 | — | 1 件 |
| ログインの失敗（全体、10 分） | — | 30 件超 |
| 利用者のロック | 1 件 | — |
| 権限のない要求（1 時間） | 10 件超 | 50 件超 |
| 発注ファイルの取込の確定の失敗 | 1 件 | — |
| 月曜 11:00 に、その週の取込がない | — | 1 件 |
| 月曜 11:00 に、その週に確定した計画がない | — | 1 件 |
| 毎朝 6:30 の在庫の点検で、数が負の在庫がある | — | 1 件 |
| 同じ点検で、引当が在庫を超える製品がある | 1 件 | — |

「監査の記録の失敗」から下の行は、アプリのログの `event` の値から数えます。ログの 1 行ごとに要求の番号（`requestId`）が付き、応答の `X-Request-Id` と合います。

### まだ監視できないもの

[運用要件](../design/operation.md) 4.2 のうち、次の項目は、まだ監視がありません。

| 項目 | 必要なこと |
| :--- | :--- |
| 実績確定の成功率、共用端末の許可外の操作だけの集計 | 出来事の種類を足す。実績確定の異常は、いまは 5xx で分かる |
| ログの利用者の識別子 | ログに利用者 ID を足す。いまは監査ログと時刻で追う |
| 祝日の月曜の扱い | 祝日でも通知する。不要なら、稼働日の表を持つ |
| 時点復旧の遅れ（10 分、15 分） | 定時に確かめる小さな仕組みを作る。それまでは `db:restorable` で人が見る |
| 通知のチャットへの転送 | 通知先のチャットを決める。いまはメールだけ |

## 6. 復旧

本番の DB は、直接巻き戻しません。別の名前の新しい DB に復元します。

```powershell
$env:RESTORE_TARGET = 'prodmgmt-production-restore-20270301'; $env:RESTORE_TIME = '2027-03-01T00:00:00Z'; npx gulp infra:production:db:restore
```

直近の状態に戻すときは、`RESTORE_TIME` に `latest` を入れます。復元した DB は費用がかかります。

### 復元した DB への切り替え

1. 稼働中の版のコミットの SHA を控える（`npx gulp infra:production:status`）。指定を忘れると、手元のコミットが版になる
2. アプリケーションを止める（稼働中の版を指定し、タスクの数を 0 にした計画を適用する）

   ```powershell
   $env:PRODUCTION_IMAGE_TAG = '<稼働中の版の SHA>'; $env:PRODUCTION_DESIRED_COUNT = '0'; npx gulp infra:production:plan
   ```

3. `terraform.tfvars` に `database_host_override = "<復元した DB の接続先>"` を足す
4. タスクの数を 1 にした計画を読み、変わるのが接続先の名前とタスクの数（0 から 1）の 2 つだけであることを確かめて、適用する

   ```powershell
   $env:PRODUCTION_IMAGE_TAG = '<稼働中の版の SHA>'; $env:PRODUCTION_DESIRED_COUNT = '1'; npx gulp infra:production:plan
   ```

5. 下の「復旧の後に確かめること」を行う

復元した DB は、Terraform の管理の外です。切り替えた後は、監視とバックアップの対象が元の DB のままなので、早めに取り込みます（`terraform import`）。この取り込みの手順は、復旧訓練で確かめて、ここに足します。

### 復旧の後に確かめること

[運用要件](../design/operation.md) 5.2 の項目を確かめます。画面で確かめられるのは、次の 3 つです。

- [ ] 製品在庫の数が、直前の記録と合う
- [ ] 進捗ボードと生産計画の最新の版が表示される
- [ ] 発注ファイルの取込の履歴と、受注が対応する

受払の合計、採番の値、追記のみの表の権限を確かめるタスクは、まだありません。復旧訓練の前に作ります。

## 7. 復旧訓練

本番のリリースの前に 1 回、その後は半年に 1 回行います。本番の取引データは使いません。場所はステージングです。

| 順 | 行うこと | 記録すること |
| :--- | :--- | :--- |
| 1 | 1 分ごとに、時刻の分かる実績を入力する | 始めた時刻 |
| 2 | 障害を想定する時刻を決める | 想定の時刻 |
| 3 | その時刻の直前を指定して `infra:staging:db:restore` を実行する | 復元が終わるまでの時間 |
| 4 | 「復元した DB への切り替え」を `production` を `staging`（変数は `STAGING_`）に読み替えて行い、画面が開くことを確かめる | RTO の実測（目標 4 時間、月曜は 2 時間） |
| 5 | 残った最後の実績の時刻を見る | RPO の実測（目標 15 分） |
| 6 | 復旧の後の確認を行う | 手順の不備 |

### 訓練の記録

| 日付 | RTO の実測 | RPO の実測 | 直したこと |
| :--- | :--- | :--- | :--- |
| 未実施 | — | — | — |

## 8. 削除

取り消せないので、タスクにしていません。DB と ALB には、誤って消さないための保護をかけています。手順は[ステージングの手順書](aws_staging_setup.md)の「削除」と同じです。本番では、削除の前に、データの保存の要否を社長に確かめます。
