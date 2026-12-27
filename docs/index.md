---
okf_version: "0.2"
---

# プロジェクトドキュメント

プロジェクトで管理しているドキュメントの入口です。

## まずこれを読もうリスト

- [戦略](./strategy/index.md) - ビジネス構造やプロジェクトの方向性を整理します。
- [要件](./requirements/index.md) - RDRA 2.0 ベースで要件を定義します。
- [設計](./design/index.md) - アーキテクチャ、モデル、品質方針を整理します。
- [開発](./development/index.md) - リリース計画とイテレーション管理の入口です。
- [マニュアル](./manual/index.md) - 利用者向けの操作マニュアルです。
- [運用](./operation/index.md) - 環境構築、デプロイ、運用関連の入口です。
- [記事](./article/index.md) - 学習用の記事シリーズの入口です。

## ドキュメント構成

| カテゴリ | 概要                                  | 状況 |
| :--- |:------------------------------------| :--- |
| [戦略](./strategy/index.md) | 企業分析、経営戦略、ビジネスアーキテクチャ、インセプションデッキの整理 | 4 件のドキュメントと BMC 図・スライドを配置（C 社 生産管理システム） |
| [要件](./requirements/index.md) | RDRA 2.0 とユースケース整理の入口               | 要件定義書・BUC・SUC・ユーザーストーリーの 4 件を配置 |
| [設計](./design/index.md) | アーキテクチャ、モデル、テスト、非機能の整理              | 10 件の設計ドキュメントを draft で配置 |
| [開発](./development/index.md) | リリース計画、イテレーション計画、進捗管理               | `index.md` を整備済み |
| [マニュアル](./manual/index.md) | 利用者向けの操作手順                            | 役割ごとの章を配置 |
| [運用](./operation/index.md) | 環境構築、デプロイ、運用手順の整理                   | `index.md` を整備済み |
| [レビュー](./review/index.md) | 分析・開発レビュー結果の記録                      | `index.md` を整備済み |
| [ADR](./adr/index.md) | Architecture Decision Records の管理   | ADR-001〜009 を提案中で配置 |
| [記事](./article/index.md) | 学習用の記事シリーズ一覧                        | `index.md` を整備済み |
| [リファレンス](./reference/index.md) | 開発ガイドラインやベストプラクティス                  | 30 件のドキュメントを配置 |
| [テンプレート](./template/index.md) | 各種ドキュメントの作成テンプレート                   | 18 件のテンプレートを配置 |

## コードから生成するドキュメント

ドキュメントの公開時に、コードとマイグレーションから生成します。手元のプレビューには、生成して `docs/assets/` に置くまで現れません。リンクは別タブで開きます。

- [JIG ドキュメント](./assets/jig/index.html){target="_blank" rel="noopener"} - パッケージの関連、ドメインモデル、ユースケース、用語集を示します。
- [ER 図と表定義](./assets/schemaspy/index.html){target="_blank" rel="noopener"} - SchemaSpy が生成する、表とその関連です。

## 補足

- `strategy/` と `requirements/` は C 社 生産管理システム（令和 4 年度 事例 III）の分析成果物を配置済みです。`design/` は Phase 1 を中心に 10 件の設計ドキュメントを配置済みです（status: draft）。`development/` はリリース計画・開発戦略・IT1 の Bolt 計画（status: draft）を配置済みです。`operation/` は現時点ではカテゴリ索引が中心です。
- `journal/` は作業ログ用の予約ディレクトリです。
- `assets/` は MkDocs 用のスタイル・スクリプトを格納しています。
