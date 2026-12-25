---
type: ADR
title: "ADR-008: インフラは AWS 東京の単一構成（Fargate・RDS 単一 AZ・時点復旧）とし、Terraform で管理する"
description: "実行環境を AWS 東京リージョンの ECS Fargate（単一構成）とマネージド PostgreSQL（RDS 単一 AZ・時点復旧・別リージョンへのバックアップ）にし、構成を Terraform で管理する決定。月額数万円の制約に収める。"
tags: [adr, infrastructure, aws, terraform]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-25T00:00:00Z }
sources:
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: tech-stack
    resource: /design/tech_stack.md
    title: "技術スタック選定"
  - id: inception-deck
    resource: /strategy/inception-deck.md
    title: "インセプションデッキ"
---

# ADR-008: インフラは AWS 東京の単一構成（Fargate・RDS 単一 AZ・時点復旧）とし、Terraform で管理する

実行環境を AWS 東京リージョンの単一構成とし、構成のすべてを Terraform で記述する。手作業での変更は禁止する。

日付: 2026-12-25

## ステータス

提案中（承認ゲートはイテレーション末にまとめて承認する。費用の単価は公式の料金計算で確定する）

## コンテキスト

制約は、クラウド利用料が月額数万円程度、運用担当を置かず開発者 2 名の持ち回りであること（[インセプションデッキ](../strategy/inception-deck.md)）。会計データでは**記帳した仕訳を失わない**ことを最優先とし、復旧時点は 15 分以内（仮定）を目標にする。利用者が少数のため稼働率 99.5% は冗長構成なしで足りる（[インフラストラクチャ](../design/architecture_infrastructure.md) 2 章）。

確定した仕訳の誤りは、復旧ではなく訂正の仕訳で直す（[ADR-002](002-correct-confirmed-journals-by-reversal.md)）ため、バックアップと復旧はデータの破損（基盤の障害、誤った一括処理）に備える。

## 決定

- **IA2 アプリケーションは ECS の Fargate**で、実行するタスクは通常 1 つの単一構成。ヘルスチェックの失敗で自動で入れ替わる
- **IA3 DB は RDS for PostgreSQL の単一 AZ**構成。時点復旧つき。複数 AZ は DB の費用が約 2 倍になるため Phase 1 では採らない（採る条件は同書 15 章）
- **IA6 バックアップ**は、RDS 標準の日次の完全＋連続した差分に、AWS Backup による別リージョン（大阪）への複製を加える。決算確定時の年次スナップショットを 7 年保持する（法定の保存期間は未確認で仮定。非機能要件で確定）
- **IA8 構成はすべて Terraform** で記述する。手作業の変更を禁止し、復旧時に同じ構成を作り直せる。本番とステージングは同じモジュールから環境ごとの変数で作る。ステージングは別の AWS アカウントで、本番の財務データを持ち込まない
- 監視として、日次のバッチで全期間の試算表の貸借合計の一致を確認し、不一致をアラームにする（[ADR-001](001-journal-as-single-source-of-truth.md)）
- 費用の概算は、本番で月額約 2.3〜3.8 万円、ステージング常設を含めて約 3.5〜5.8 万円（目標 6 万円以下）。**単価は公式の料金表を取得できていない概算**であり、確定前に公式の料金計算ツールで見積もる

### 代替案

| 代替案 | 採らない理由 |
| :--- | :--- |
| Lightsail のコンテナとデータベース | 時点復旧の保持期間・復元の粒度を確認する必要があり、Phase 2・3 の拡張が限られる |
| Google Cloud（Cloud Run＋Cloud SQL） | 機能は足りるが、開発者の習熟と参照資料の実績で AWS が優る |
| 国内 VPS に自前で構築 | 時点復旧（WAL の保管）の構築・運用を自前で持つことになり、運用担当がいない体制に重い |
| RDS の複数 AZ 構成 | DB の費用が約 2 倍（月に約 0.6〜0.8 万円増）。月次の締めの期間中の停止の損失と比べて判断し、Phase 1 では見送る |
| Kubernetes | 31 名の会社で運用の費用と複雑さが見合わない（[ADR-004](004-domain-model-modular-monolith.md)） |

## 影響

### ポジティブ

- OS・パッチを持たず、運用担当なしで運用できる
- 時点復旧と別リージョンへの複製で、仕訳を失わない要件に応える
- Terraform により、構成が再現でき、復旧時に作り直せる

### ネガティブ

- DB の障害（インスタンスの故障）では、単一 AZ のため復旧に数十分〜1 時間強かかる見込みで、復旧訓練で実測する必要がある
- 費用が概算で、為替・単価の変動と、NAT・WAF 規則・外部の監視サービスの追加で上振れしうる
- Terraform の状態の管理と、復元した DB を管理下に取り込む手順（import）が運用に加わる

## コンプライアンス

- 半年に 1 回、バックアップから復元し、復元した DB で全期間の試算表の貸借合計の一致を含む整合を確認する
- 「ALB 以外から受け付けない」ことを Terraform の検査で CI のたびに確かめる
- AWS Budgets で月額の予算（例：5 万円・8 万円）に達する見込みを通知する
- 手作業の変更（構成のずれ）を `terraform plan` で定期に検出する

## 備考

- 著者: k2works
- 関連ドキュメント: [インフラストラクチャアーキテクチャ](../design/architecture_infrastructure.md)（3・8・14 章）、[技術スタック選定](../design/tech_stack.md) 9 章
- 関連 ADR: [ADR-001](001-journal-as-single-source-of-truth.md)、[ADR-002](002-correct-confirmed-journals-by-reversal.md)、[ADR-009](009-h2-for-development-and-acceptance-tests.md)
- case-1 の ADR-009 に相当する。本ケースは復旧時点と整合の確認を会計向けに追加している
