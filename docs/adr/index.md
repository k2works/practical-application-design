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
| [ADR-007](007-java-spring-boot-mybatis-postgresql.md) | Java 25・Spring Boot 4.1 以降・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない | 提案中 |
| [ADR-008](008-server-rendered-ui-with-retail-sales-island.md) | 画面はサーバー側描画の複数ページ構成とし、店頭販売の画面だけ小さな「島」を持つ | 提案中 |
| [ADR-009](009-aws-single-configuration-with-terraform.md) | インフラは AWS 東京の単一構成（Fargate・RDS 単一 AZ・時点復旧）とし、Terraform で管理する | 提案中 |
| [ADR-010](010-h2-for-development-acceptance-and-e2e.md) | 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う | 承認済み |
| [ADR-011](011-heroku-demo-environment.md) | 関係者が触るデモ環境は Heroku に作り、AWS は準備にとどめる | 承認済み |
| [ADR-012](012-jmolecules-ddd-annotations.md) | ドメインの型の役割は jMolecules のアノテーションで表す | 承認済み |
| [ADR-013](013-onion-ring-and-rationale-annotations.md) | 層はオニオンの輪のアノテーションで宣言し、理由の ADR を指す | 承認済み |
| [ADR-014](014-authorization-by-url-and-role-operation-table.md) | 認可は URL ごとの操作と役割の対応表で判定し、定義のない URL は拒否する | 承認済み |
| [ADR-015](015-retail-owns-product-search-and-shared-customer-number.md) | 店頭の商品検索は retail が持ち、顧客番号の型は共有カーネルに置く | 承認済み |
| [ADR-016](016-sales-channel-and-slip-reference.md) | 販路を固定せず、売上は伝票種別と伝票番号で元の伝票を指す | 提案中（案） |
| [ADR-017](017-notice-extraction-reads-purchases-and-customers-through-shared.md) | 案内の抽出は、購買・商品・顧客を shared の窓口で読む | 提案中（案） |
| [ADR-018](018-gift-recipient-aggregate-root-comparison.md) | ギフト送付先を集約ルートにするかの比較（案） | 提案中（案） |
| [ADR-019](019-concurrent-allocation-uses-lot-sequence-unique-constraint.md) | 同時の引当は、ロット内連番の一意制約で守る | 承認済み（2026-12-24） |
| [ADR-020](020-resubmission-guard-uses-request-token.md) | 確定の二重送信は、画面を開くたびに作る識別子の一意制約で防ぐ | 承認済み（2026-12-25） |
| [ADR-021](021-audit-write-uses-dedicated-connection-pool.md) | 監査の書き込みは、業務とは別の専用の小さな接続プールで行う | 承認済み（2026-12-25） |
| [ADR-022](022-product-planning-is-a-separate-context.md) | 商品企画は、新しいコンテキスト productplan に置く | 承認済み（2026-12-26） |
| [ADR-023](023-ec-order-is-a-separate-context.md) | EC 注文は、新しいコンテキスト ecorder に置く | 承認待ち（draft。IT27 の終わりにまとめて承認） |

ADR の作成には `creating-adr` スキルを使用してください。
