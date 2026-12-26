---
type: Guide
title: "AWS ステージング環境セットアップ手順書"
description: "C 社 生産管理システムのステージングを AWS に作り、確かめ、入れ替え、消す手順。"
tags: [operation, aws, terraform, staging]
status: draft
sources:
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
generated: { by: claude-code/2.1.352, at: 2026-12-26T11:12:40Z }
---

# AWS ステージング環境セットアップ手順書

> **状態**：準備だけを済ませました。**AWS には、まだ何も作っていません。** 3 章から先は費用がかかるものを作るので、開発者が「作ってよい」と決めてから始めます。AWS に対しては一度も実行していないので、最初の構築で手順を直します。

## 概要

| 項目 | 内容 |
| :--- | :--- |
| 場所 | AWS の東京リージョン。本番とは別のアカウント |
| 構成 | VPC、ALB（HTTPS）、ECS Fargate 1 つ（0.5 vCPU、1 GB）、RDS for PostgreSQL 18（`db.t4g.micro`、単一 AZ） |
| 費用 | 月に約 77 USD（約 1.2 万円、税抜。[見積もり](../design/architecture_infrastructure.md)の 14 章）。作った時から課金が始まる |
| コード | `ops/terraform/environments/staging` |
| 秘密情報 | AWS の Secrets Manager だけに置く。コード、Terraform の状態、画面には出さない |

## 1. 始める前に決めること

| # | 決めること | 決める人 | 使う場所 |
| :--- | :--- | :--- | :--- |
| 1 | 費用をかけて作ってよいか | 開発者（社長の合意） | 3 章に進む条件 |
| 2 | 使う AWS アカウント（番号）と、ログインのしかた。ルートは使わず、多要素認証をかける | 開発者 | `account_id` |
| 3 | 開く名前（独自ドメイン）。HTTPS の証明書に要る。Route 53 に公開ゾーンを用意しておく | 開発者、管理部門 | `domain_name`、`hosted_zone_id` |
| 4 | 費用の通知を受けるメールアドレス。100 USD の 80% に達したときと、月末に超える見込みのときに届く | 開発者 | `budget_email` |

ドメインの取得と、AWS アカウントの作成は、契約と支払いを伴うので、人が行います。

## 2. 準備（AWS に何も作らない）

| もの | 確かめ方 |
| :--- | :--- |
| Terraform 1.9.8 | `terraform version` |
| AWS CLI v2 | `aws --version` |
| Docker | `docker info` |

コードの検査は、AWS に接続せずにできます。

```powershell
npx gulp infra:staging:check
```

決めた値を、2 つのファイルに書きます。どちらもコミットしません。

```powershell
Copy-Item ops/terraform/environments/staging/terraform.tfvars.example ops/terraform/environments/staging/terraform.tfvars
```

```powershell
Copy-Item ops/terraform/environments/staging/backend.hcl.example ops/terraform/environments/staging/backend.hcl
```

AWS へのログインは人が行い、一時的な認証を使います。長期の鍵は作りません。ログインした後に、アカウントと、DB の版を使えるかを、読み取りだけで確かめます。

```powershell
npx gulp infra:staging:preflight
```

### PostgreSQL 18 を使えないとき

2026-12-26 の時点で、`db.t4g` の系列で 18 を使えるかは、公式の表からは確かめられませんでした。`preflight` が「使えません」と出したら、先に進まず、次のどちらかを選びます。

| 選択 | 影響 |
| :--- | :--- |
| 18 を使える小さい系列に変える | 費用が増える。見積もりを直して、もう一度承認を得る |
| ステージングと本番を 17 にそろえる | 手元、CI、デモ環境も 17 にして、すべてのテストを通し直す |

## 3. 構築（費用がかかる）

ここから先は、1 章の 1 が決まってから行います。各段は、前の段が成功してから進みます。

| 順 | コマンド | 内容 |
| :--- | :--- | :--- |
| 1 | `npx gulp infra:staging:state` | Terraform の状態の保存先を作る。内容を見て `yes` と入力するまで作らない |
| 2 | `npx gulp infra:staging:plan` | 作るものの一覧と、計画の番号を出す。何も作らない |
| 3 | 計画を開発者が読み、承認する | 数、規模、公開の範囲を見る |
| 4 | `npx gulp infra:staging:apply` | 承認した番号の計画だけを適用する。DB ができるまで 10 分ほどかかる見込み |
| 5 | `npx gulp infra:staging:secrets` | パスワード 3 つを作って登録する。登録済みの値は変えない |
| 6 | `npx gulp infra:staging:image` | コミットした版のイメージを作り、レジストリに置く |
| 7 | `npx gulp infra:staging:db:init` | DB の利用者を用意する |
| 8 | `npx gulp infra:staging:db:migrate` | 表と権限を用意する |
| 9 | 2〜4 をもう一度（タスクの数を 1 にする） | アプリケーションを起動する |
| 10 | `npx gulp infra:staging:status` | 稼働の確認が `200` と `UP` を返す |

4 と 9 では、承認した計画の番号を渡します。

```powershell
$env:STAGING_APPROVED_PLAN = '<計画の番号>'; npx gulp infra:staging:apply
```

9 の計画では、6 で置いたイメージの版と、タスクの数を渡します。

```powershell
$env:STAGING_IMAGE_TAG = '<6 のコミットの SHA>'; $env:STAGING_DESIRED_COUNT = '1'; npx gulp infra:staging:plan
```

> **注意**：`STAGING_DESIRED_COUNT` を渡さない計画は、タスクの数を 0 にします。動いている環境では、必ず 1 を渡します。

### 構築の後に確かめること

- [ ] `http://` で開くと `https://` に移り、最初の管理者でログインできる
- [ ] 最初の管理者の値は、権限のある人が Secrets Manager の `prodmgmt-staging/initial_admin` で読み、ログインした後に変える
- [ ] タスクの公開アドレスに直接つないでも、応答しない
- [ ] DB に、インターネットから接続できない
- [ ] 費用の通知のメールが届くように、宛先を確かめた
- [ ] かかった時間と、直した手順を、この文書に書いた

## 4. 入れ替えと切り戻し

自動の配備は Bolt 19-4 で作ります。それまでは、手で行いません。

`db:init` は、DB の利用者のパスワードを、保管してある値に合わせます。値を変えて `db:init` を動かすと、動いているアプリケーションは新しく接続できなくなります。値を変えたら、`db:init` の後すぐに、アプリケーションのタスクを入れ替えます。

## 5. 費用を抑える

タスクの数を 0 にすると、アプリケーションの分だけ止まります。DB を止めても、7 日で自動的に動き出します。ALB と公開 IPv4 は、止めても課金されます。使わないと決めたら、6 章で消します。

## 6. 削除

取り消せないので、タスクにしていません。DB と ALB には、誤って消さないための保護をかけています。消すときは、次の順に、人が確かめてから行います。

1. 残すデータがないことを確かめる
2. コードで DB と ALB の `deletion_protection` を外し、計画を承認して適用する
3. 削除の計画（`terraform plan -destroy`）を読み、承認してから適用する。DB の最後のスナップショットは残り、保存の費用がかかる
4. 最後のスナップショットと、状態の保存先を消すかを決める
