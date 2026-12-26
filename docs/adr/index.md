# ADR (Architecture Decision Records)

技術的意思決定を記録した ADR です。

## ADR 一覧

| ADR | 決定内容 | ステータス |
| :--- | :--- | :--- |
| [ADR-001](001-journal-as-single-source-of-truth.md) | 仕訳を唯一の事実にし、残高・試算表・財務諸表は仕訳から導く | 提案中 |
| [ADR-002](002-correct-confirmed-journals-by-reversal.md) | 確定した仕訳は変更せず、訂正の仕訳（赤伝・黒伝）で直す | 提案中 |
| [ADR-003](003-cost-classification-on-account.md) | 費用の区分（固定費・変動費）は勘定科目に持たせ、仕訳では入力しない | 提案中 |
| [ADR-004](004-domain-model-modular-monolith.md) | バックエンドはドメインモデルパターンのモジュラーモノリスとし、軽い CQS で構成する | 承認済み |
| [ADR-005](005-database-design-follows-practical-database-design-part3.md) | データベース設計は『実践データベース設計』第 3 部（財務会計編）に従う | 承認済み |
| [ADR-006](006-java-spring-boot-mybatis-postgresql.md) | Java・Spring Boot・MyBatis・PostgreSQL で構成し、Lombok と JPA は採らない | 承認済み |
| [ADR-007](007-server-rendered-ui-with-journal-entry-island.md) | 画面はサーバー側描画の複数ページ構成とし、仕訳入力の画面だけ小さな「島」を持つ | 承認済み |
| [ADR-008](008-aws-single-configuration-with-terraform.md) | インフラは AWS 東京の単一構成（Fargate・RDS 単一 AZ・時点復旧）とし、Terraform で管理する | 提案中 |
| [ADR-009](009-h2-for-development-and-acceptance-tests.md) | 開発環境と受け入れ・E2E テストは H2 で動かし、DB に固有の検証は PostgreSQL で行う | 承認済み |
| [ADR-010](010-jmolecules-role-annotations.md) | ドメインの型と層の役割は jMolecules の注釈で表す | 承認済み |
| [ADR-011](011-heroku-demo-environment.md) | 関係者が触るデモ環境は Heroku に作る | 承認済み |
| [ADR-012](012-explicit-audit-recording.md) | 監査の記録は、業務の処理が窓口を呼んで残す | 承認済み |
| [ADR-013](013-authorize-at-declared-entry-points.md) | 認可は、画面と API の入口が宣言した操作で確かめる | 承認済み |

ADR の作成には `creating-adr` スキルを使用してください。
