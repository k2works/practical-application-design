# Docs Update Log

## 2026-08-25
* **Update**: 受注・需要把握の BUC 図で BUC-04 を宣言前に参照していた不具合を修正
* **Update**: `operating-docs --update` で [docs/index.md](/index.md) の戦略・要件の状況と `mkdocs.yml` の nav（戦略 4 件・要件 4 件）を現在の構成に同期。
* **Create**: [ビジネスユースケース](/requirements/business_usecase.md)（BUC-01〜19）、[システムユースケース](/requirements/system_usecase.md)（UC-01〜27、Phase 1 完全形式 16 件）、[ユーザーストーリー](/requirements/user_story.md)（US-01〜54、Phase 1 39 件）を `analyzing-usecases` で作成。`draft`。
* **Create**: [要件定義書（C 社 生産管理システム）](/requirements/requirements_definition.md) を `analyzing-requirements` で作成。RDRA 4 層、要求 20・BUC 19・UC 26・エンティティ 25、状態モデル 5 件、未決事項 9 件。`draft`。
* **Create**: インセプションデッキのスライド `strategy/slide/production-management-inception-deck_v0.1.0.pptx` を `generating-slides` で生成（12 枚）。生成スクリプトの SLIDE_DATA と出力先を本プロジェクト向けに更新。
* **Create**: [インセプションデッキ（C 社 生産管理システム構築）](/strategy/inception-deck.md) を `analyzing-inception-deck` で作成。10 の問い、概念アーキテクチャ図、Phase 0〜3 の Gantt。`draft`。
* **Create**: [ビジネスアーキテクチャ（C 社）](/strategy/business_architecture.md) を `analyzing-business-architecture` で作成。経営戦略を To-Be 構造（プリンシプル・BMC・VS1 製品供給 / VS2 新製品立ち上げ・ヒートマップ・組織変更点・情報マップ・シナリオ 4 件）として整理。`draft`。
* **Create**: [C 社 ビジネスモデルキャンバス](/strategy/BMC.svg) を `generating-bmc` で `business_strategy.md` の BMC セクションから生成し、同文書と `strategy/index.md` から参照。
* **Create**: [C 社の事例](/strategy/business_case.md)（令和 4 年度 事例 III の与件文、生産管理パターン）と [企業分析（C 社）](/strategy/business_strategy.md)（環境分析 → 企業・事業・機能戦略 → 業務分析）を `analyzing-business-strategy` で作成。エージェント生成のため `draft`。`strategy/index.md` を更新。
* **Update**: リンク切れ 53 件を修正。`grokking-concurrency` のサンプルコード参照をインラインコード表記に統一、`functional-desgin-ppp/elixir` の目次 6〜10 章を実際の章構成に合わせて書き直し、[Codex CLI MCP アプリケーション開発フロー](/reference/CodexCLIMCPアプリケーション開発フロー.md) の関連ドキュメントを実在ガイドに付け替え、未執筆の付録は「未作成」と明記。`template/まずこれを読もうリスト.md` の 10 件はコピー先基準のパスのため据え置き。
* **Migration**: `docs/` を OKF v0.2 の知識バンドルに移行。601 件のコンセプト（Article 552 件・Reference 31 件・Template 18 件）に `type`・`title`・`description`・`tags`・`generated` を付与し、ルート `index.md` に `okf_version: "0.2"` を宣言。本文は変更していない。Wiki.js 由来のフロントマターは OKF 形式に併合した。
