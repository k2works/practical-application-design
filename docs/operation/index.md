# 運用

開発環境構築・デプロイ・運用に関するドキュメントです。

## ドキュメント一覧

### 環境セットアップ

| ドキュメント | 概要 | 状況 |
| :--- | :--- | :--- |
| [アプリケーションの README](https://github.com/k2works/practical-application-design/blob/case-2/take-1/apps/production-management/README.md) | 手元で画面を動かす、テストを実行する | 利用できる |
| [Heroku デモ環境セットアップ手順書](heroku_demo_setup.md) | デモ環境の作成、配備、停止 | 実施済み |
| アプリケーション開発環境セットアップ手順書 | ローカルアプリケーション開発環境の構築手順 | 未作成 |
| 開発環境セットアップ手順書 | 開発環境のインフラ構築手順 | 未作成 |
| [AWS ステージング環境セットアップ手順書](aws_staging_setup.md) | ステージング環境の構築手順 | 準備だけ。AWS には未作成 |
| [AWS 本番環境セットアップ手順書](aws_production_setup.md) | 本番の構築、監視、復旧 | 準備だけ。AWS には未作成 |

### 運用コマンド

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

#### ステージング（AWS）

`infra:check` のほかは AWS に接続します。順序と注意は[手順書](aws_staging_setup.md)にあります。

| コマンド | 概要 |
| :--- | :--- |
| `gulp infra:check` | 構文と模擬の検査。AWS に接続しない |
| `gulp infra:staging:preflight` | アカウントと、DB の版を使えるかを読み取りで確かめる |
| `gulp infra:staging:state` | Terraform の状態の保存先を作る |
| `gulp infra:staging:plan` | 作るものの一覧と、計画の番号を出す |
| `gulp infra:staging:apply` | 承認した番号の計画を適用する（**費用がかかる**） |
| `gulp infra:staging:secrets` | 値のない秘密情報に、値を作って登録する |
| `gulp infra:staging:image` | コミットした版のイメージを作り、レジストリに置く |
| `gulp infra:staging:db:init`、`gulp infra:staging:db:migrate` | DB の利用者の用意と、表の移行 |
| `gulp infra:staging:status` | タスクの数と、稼働の確認 |

#### 本番（AWS）

順序と注意は[手順書](aws_production_setup.md)にあります。

| コマンド | 概要 |
| :--- | :--- |
| `gulp infra:production:preflight`、`state`、`plan`、`apply`、`secrets`、`image`、`db:init`、`db:migrate`、`status` | ステージングと同じ操作を、本番に行う |
| `gulp infra:production:db:restorable` | 時点復旧で戻せる、いちばん新しい時刻を表示する |
| `gulp infra:production:db:restore` | 別の名前の新しい DB に復元する（**費用がかかる**） |

### インフラ

インフラ構成の一覧を追加予定です。

## 補足

- 環境の手順書は、デモ環境、ステージングと本番（準備だけ）があります。
- テンプレートは [template/アプリケーション開発環境セットアップ手順書.md](../template/アプリケーション開発環境セットアップ手順書.md)、[template/開発環境セットアップ手順書.md](../template/開発環境セットアップ手順書.md)、[template/AWSステージング環境セットアップ手順書.md](../template/AWSステージング環境セットアップ手順書.md)、[template/AWSプロダクション環境セットアップ手順書.md](../template/AWSプロダクション環境セットアップ手順書.md) を利用できます。
