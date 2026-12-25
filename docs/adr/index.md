# ADR (Architecture Decision Records)

技術的意思決定を記録した ADR です。

## ADR 一覧

| ADR | 決定内容 | ステータス |
| :--- | :--- | :--- |
| [ADR-001](001-unified-order-model-for-monthly-and-weekly.md) | 月次生産依頼と週次発注を一元の受注モデルにする | 提案中 |
| [ADR-002](002-build-core-buy-generic.md) | コアは自社設計し、会計・給与はパッケージとファイルで連携する | 提案中 |
| [ADR-003](003-lot-process-as-common-granularity.md) | 生産ロット × ロット工程を計画と実績の共通の粒度にする | 提案中 |
| [ADR-004](004-domain-model-modular-monolith-backend.md) | バックエンドはドメインモデルパターンのモジュラーモノリスとし、軽い CQS と追記のみで構成する | 提案中 |
| [ADR-005](005-database-design-follows-practical-database-design.md) | データベース設計は『実践データベース設計』第 4 部（生産管理）の規約に準拠し、製品在庫は受払履歴から導く | 提案中 |
| [ADR-006](006-java-spring-boot-mybatis-postgresql.md) | Java 25・Spring Boot 4.x・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない | 提案中 |
| [ADR-007](007-server-rendered-ui-with-island-components.md) | 画面はサーバー側描画の複数ページ構成とし、現場入力と計画編集だけ小さな「島」を持つ | 提案中 |
| [ADR-008](008-aws-single-configuration-with-terraform.md) | インフラは AWS 東京の単一構成とし、Terraform で管理する | 提案中 |
| [ADR-009](009-heroku-demo-environment.md) | 関係者が触るデモ環境は Heroku に作り、使い捨ての PostgreSQL を同じコンテナで動かす | 承認済み |

ADR の作成には `creating-adr` スキルを使用してください。
