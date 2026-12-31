# 運用

開発環境構築・デプロイ・運用に関するドキュメントです。

## ドキュメント一覧

### 環境セットアップ

| ドキュメント | 概要 | 状況 |
| :--- | :--- | :--- |
| [Heroku デモ環境セットアップ手順書](heroku_demo_setup.md) | デモ環境の作成、配備、停止 | 実施済み |
| アプリケーション開発環境セットアップ手順書 | ローカルアプリケーション開発環境の構築手順 | 未作成 |
| 開発環境セットアップ手順書 | 開発環境のインフラ構築手順 | 未作成 |
| [AWS ステージング・本番環境セットアップ手順書](aws_environment_setup.md) | ステージングと本番の構築手順 | 準備のみ（未適用） |
| [バックアップと復旧訓練の手順書](backup_restore_runbook.md) | 時点復旧、確認、訓練 | 準備のみ（未訓練） |
| [期首残高の移行の手順](opening_balance_migration.md) | 使い始めの残高の登録と突き合わせ | 準備のみ |

### 運用コマンド

#### インフラの準備

| コマンド | 概要 |
| :--- | :--- |
| `gulp infra:validate` | Terraform の書式と文法の確認（クラウドは変更しない） |
| `gulp infra:rehearse` | 本番の手順を手元の PostgreSQL で稽古する（Docker が必要） |

#### OKF（知識バンドル）

`docs/` は OKF v0.2 の知識バンドルです（[OKF 導入ガイド](../reference/OKF導入ガイド_V0.2.md)）。移行・検証は `migrating-okf` スキル、日常の運用は以下の Gulp タスクを使います。

| コマンド | 概要 |
| :--- | :--- |
| `gulp okf:check` | バンドルの適合性を検証する。ERROR があれば非ゼロ終了 |
| `gulp okf:upgrade` | 仕様バージョンへ追従する（`OKF_VERSION`、`OKF_DRY_RUN=1` で試行） |
| `gulp okf:setup` | 上流ツール `reference_agent` を `tmp/open-knowledge-format` にクローン・インストール |
| `gulp okf:viz` | バンドルをグラフ HTML に可視化する（既定 `tmp/okf/viz.html`） |
| `gulp okf:viz:open` | 可視化 HTML をブラウザで開く |
| `gulp okf:enrich` | BigQuery データセットからバンドルを生成する（要 GCP 認証・`OKF_DATASET`） |
| `gulp okf:help` | タスクと環境変数の一覧 |

環境変数は `.env.example` の OKF セクションを参照してください。その他の運用コマンドは追加予定です。

### インフラ

インフラ構成の一覧を追加予定です。

## 補足

- 現在はカテゴリ索引のみ存在します。
- テンプレートは [template/アプリケーション開発環境セットアップ手順書.md](../template/アプリケーション開発環境セットアップ手順書.md)、[template/開発環境セットアップ手順書.md](../template/開発環境セットアップ手順書.md)、[template/AWSステージング環境セットアップ手順書.md](../template/AWSステージング環境セットアップ手順書.md)、[template/AWSプロダクション環境セットアップ手順書.md](../template/AWSプロダクション環境セットアップ手順書.md) を利用できます。
