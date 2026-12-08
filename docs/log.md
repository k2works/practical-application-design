# Docs Update Log

## 2026-12-08
* **Add**: [『現場で役立つシステム設計の原則』目次](/reference/現場で役立つシステム設計の原則_目次.md) を追加。Kindle 版目次から全 10 章の章・節・項を書き起こし、全体マインドマップ（Mermaid）を付けた。読書メモから開発ガイドラインを作る際の骨格として使う。
* **Add**: [『現場で役立つシステム設計の原則』読書メモ](/reference/現場で役立つシステム設計の原則_読書メモ.md) を追加。目次の章・節・項を見出しにし、各項の下と章ごとの「ガイドライン候補」にメモを追記できるノートにした。

## 2026-08-25
* **Update**: リンク切れ 53 件を修正。`grokking-concurrency` のサンプルコード参照をインラインコード表記に統一、`functional-desgin-ppp/elixir` の目次 6〜10 章を実際の章構成に合わせて書き直し、[Codex CLI MCP アプリケーション開発フロー](/reference/CodexCLIMCPアプリケーション開発フロー.md) の関連ドキュメントを実在ガイドに付け替え、未執筆の付録は「未作成」と明記。`template/まずこれを読もうリスト.md` の 10 件はコピー先基準のパスのため据え置き。
* **Migration**: `docs/` を OKF v0.2 の知識バンドルに移行。601 件のコンセプト（Article 552 件・Reference 31 件・Template 18 件）に `type`・`title`・`description`・`tags`・`generated` を付与し、ルート `index.md` に `okf_version: "0.2"` を宣言。本文は変更していない。Wiki.js 由来のフロントマターは OKF 形式に併合した。
