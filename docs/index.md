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
- [運用](./operation/index.md) - 環境構築、デプロイ、運用関連の入口です。
- [記事](./article/index.md) - 学習用の記事シリーズの入口です。

## ドキュメント構成

| カテゴリ | 概要                                  | 状況 |
| :--- |:------------------------------------| :--- |
| [戦略](./strategy/index.md) | 企業分析、経営戦略、ビジネスアーキテクチャ、インセプションデッキの整理 | 企業分析・経営戦略・ビジネスアーキテクチャ・インセプションデッキを作成済み |
| [要件](./requirements/index.md) | RDRA 2.0 とユースケース整理の入口               | 要件定義書・ビジネスユースケース・システムユースケース・ユーザーストーリーを作成済み |
| [設計](./design/index.md) | アーキテクチャ、モデル、テスト、非機能の整理              | バックエンド・フロントエンド・インフラのアーキテクチャ、データモデル・ドメインモデル・UI 設計・テスト戦略・非機能要件・運用要件・技術スタックを作成済み（draft） |
| [開発](./development/index.md) | リリース計画、イテレーション計画、進捗管理               | Phase 1 のリリース計画（案）を作成済み。IT1（ウォーキングスケルトン）と IT2（利用者・権限・監査）はクローズ |
| [運用](./operation/index.md) | 環境構築、デプロイ、運用手順の整理                   | `index.md` を整備済み |
| [レビュー](./review/index.md) | 分析・開発レビュー結果の記録                      | `index.md` を整備済み |
| [ADR](./adr/index.md) | Architecture Decision Records の管理   | ADR-001〜014 を作成済み |
| [記事](./article/index.md) | 学習用の記事シリーズ一覧                        | `index.md` を整備済み |
| [リファレンス](./reference/index.md) | 開発ガイドラインやベストプラクティス                  | 30 件のドキュメントを配置 |
| [テンプレート](./template/index.md) | 各種ドキュメントの作成テンプレート                   | 18 件のテンプレートを配置 |

## コードから生成するドキュメント

ドキュメントの公開時に、コードとマイグレーションから生成します。手元のプレビューには、生成して `docs/assets/` に置くまで現れません。リンクは別タブで開きます。

- [JIG ドキュメント](./assets/jig/index.html){target="_blank" rel="noopener"} - パッケージの関連、ドメインモデル、ユースケース、用語集を示します。
- [ER 図と表定義](./assets/schemaspy/index.html){target="_blank" rel="noopener"} - SchemaSpy が生成する、表とその関連です。
- [ガイドツアー](./assets/tour/guided-tour.md){target="_blank" rel="noopener"} - 店頭の確定から売上までを、コードで順にたどります。
- [サイトシーイング（認証）](./assets/tour/sightseeing.md){target="_blank" rel="noopener"} - 認証を理解するときに見る場所のマップです。
- [サイトシーイング（アーキテクチャ）](./assets/tour/sightseeing-architecture.md){target="_blank" rel="noopener"} - 依存の向きと、その守り方が分かる場所のマップです。
- [サイトシーイング（監査）](./assets/tour/sightseeing-audit.md){target="_blank" rel="noopener"} - 監査ログを残し、守る場所のマップです。

## 補足


- `strategy/`、`requirements/`、`design/`、`operation/` は現時点ではカテゴリ索引が中心です。
- `journal/` は作業ログ用の予約ディレクトリです。
- `assets/` は MkDocs 用のスタイル・スクリプトを格納しています。
