# ADR (Architecture Decision Records)

技術的意思決定を記録した ADR です。

## ADR 一覧

| ADR | 決定内容 | ステータス |
| :--- | :--- | :--- |
| [ADR-001](001-unified-product-and-inventory-model.md) | 商品と在庫を卸売・小売・EC をまたぐ一元モデルにする | 承認済み |
| [ADR-002](002-build-core-buy-generic.md) | コアサブドメインは自社設計し、汎用・サポート領域は SaaS・パッケージと連携する | 承認済み |
| [ADR-003](003-own-brand-ec-with-internal-allocation.md) | EC はモール非依存の自社ブランド EC（SaaS）とし、在庫引当は本システム側で行う | 承認済み |
| [ADR-004](004-retail-sales-screen-in-house.md) | 店頭販売の記録は本システムのタブレット画面で行い、POS は任意の連携とする | 提案中 |
| [ADR-005](005-domain-model-modular-monolith-backend.md) | バックエンドはドメインモデルパターンのモジュラーモノリスとし、軽い CQS とコトの追記のみで構成する | 提案中 |
| [ADR-006](006-database-design-follows-practical-database-design.md) | データベース設計は『実践データベース設計』第 2 部の規約に準拠する | 提案中 |

ADR の作成には `creating-adr` スキルを使用してください。
