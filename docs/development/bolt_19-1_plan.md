---
type: Plan
title: "Bolt 19-1 ステップ計画 - ステージングの Terraform"
description: "ステージングのネットワークと DB を Terraform で書き、AWS に接続せずに検査する手順と結果。"
tags: [development, bolt, ai-dlc, production, infrastructure]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: architecture-infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
generated: { by: claude-code/2.1.352, at: 2026-12-26T05:33:39Z }
---

# Bolt 19-1 ステップ計画 - ステージングの Terraform

2026-12-26 の「以後確認は不要」により、承認を待たずに進めます。**AWS には接続せず、何も作りません。** 構築は費用がかかるので、Bolt 19-3 で開発者の承認を得てから行います。

## ゴール

ステージングのネットワークと DB の構成がコードになっていて、通信の許可と DB の保護が設計のとおりであることを、AWS に接続せずに毎回確かめられる。

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| `modules/network`（VPC、サブネット、通信の許可）、`modules/database`（RDS、暗号化、時点復旧、私設の DNS 名）、`environments/staging`、CI の検査 | コンテナと移行用タスク（19-2）、ECS、ALB、S3、状態の保存先、構築の手順とタスク（19-3）、自動デプロイ（19-4） |

## 作り方

- 構成は [インフラ設計](../design/architecture_infrastructure.md) の 6 章、8 章、13 章に従います。`case-1/take-1` のモジュールと同じ形にし、名前だけを C 社のものにします。
- VPC に初めからある既定のセキュリティグループは、何も通さない形にします（C 社で足した点）。
- 検査は、`terraform test` の模擬プロバイダーで行います。AWS のアカウントも鍵も要りません。
- CI は、`ops/terraform/` を変えたときだけ動く、別のワークフローにします。

| 項目 | ステージング | 本番の既定値 |
| :--- | :--- | :--- |
| DB の規模 | `db.t4g.micro`、20 GB（上限 50 GB） | `db.t4g.medium`、50 GB（上限 200 GB） |
| 時点復旧の保持 | 7 日 | 35 日 |
| 公開、暗号化、削除の保護 | 本番と同じ | 公開しない、暗号化する、保護する |

## ステップ

- [x] 1. ネットワークと通信の許可、その検査
- [x] 2. DB とその検査
- [x] 3. ステージングの組み立てと構文の検査
- [x] 4. CI の検査と結果の記録

## 完了の判定

- [x] 形式、構文、模擬の検査がすべて成功する
- [x] 許可を緩めると検査が失敗する
- [x] CI で同じ検査が成功する

## 結果（2026-12-26 実施）

| 確認 | 結果 |
| :--- | :--- |
| 形式と構文 | 成功 |
| 模擬の検査 | 成功（ネットワーク 5 件、DB 2 件） |
| 検査が効いていること | ALB に 8080 を足す、データ用サブネットにインターネットの経路を足す、DB を公開する、TLS を必須にしない、の 4 通りに変えると、それぞれ失敗した |
| CI | [成功](https://github.com/k2works/practical-application-design/actions/runs/51901639664) |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| PostgreSQL は 18 を使う。[RDS は 2025 年 11 月から対応している](https://aws.amazon.com/about-aws/whats-new/2025/11/amazon-rds-postgresql-major-version-18) | 版の変数を変える |
| `db.t4g` の系列で 18 を使える（公式の情報で確かめられていない） | 19-3 で構築の前に確かめ、使えなければ系列を変える |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 模擬の検査では、AWS が実際に受け付けるかは分からない | 19-3 で、作る前に計画（差分）を開発者に見せる |
| 費用は概算で、公式の見積もりが済んでいない | 19-3 の前に公式の料金計算ツールで見積もる（インフラ設計の未決事項 1） |
