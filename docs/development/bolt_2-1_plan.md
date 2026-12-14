---
type: Plan
title: "Bolt 2-1 ステップ計画 - AWS の準備（Terraform を書くまで）"
description: "Phase 0 の Bolt 2-1。AWS のステージングのネットワークと DB を Terraform で書き、構文の検査まで行う。apply はせず、AWS のアカウントと費用は使わない。"
tags: [plan, bolt, infrastructure]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-14T00:00:00Z }
sources:
  - id: infrastructure
    resource: /design/architecture_infrastructure.md
    title: "インフラストラクチャアーキテクチャ"
  - id: adr-009
    resource: /adr/009-aws-single-configuration-with-terraform.md
    title: "ADR-009"
---

# Bolt 2-1 ステップ計画 - AWS の準備（Terraform を書くまで）

## ゴール

AWS を使うと決めたときに、ステージングのネットワークと DB をすぐ作れる状態にする。今回は作らない。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| ゲート | 密 |
| 承認が必要な操作 | 新しいファイル、Terraform の AWS provider の取得 |

## 範囲

| 含める | 含めない |
| :--- | :--- |
| ネットワーク（VPC、サブネット、通信の許可）と RDS for PostgreSQL のモジュール | `terraform plan`、`apply`、AWS への接続 |
| ステージングの環境定義、`fmt` と `validate` | ECS、ALB、CI/CD、監視、バックアップの複製 |
| 使う前に決めることの文書 | 本番の環境定義 |

配置と構成は、インフラストラクチャアーキテクチャの第 13 章と ADR-009 に従います。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. モジュールと環境定義 ※承認
  - [x] 1.1 `ops/terraform/` にネットワークと DB のモジュール、ステージングの定義を書く
  - [x] 1.2 `terraform init -backend=false`、`fmt -check`、`validate` を通す
- [x] 2. 記録 ※承認
  - [x] 2.1 `docs/operation/` に、使う前に決めることと手順の入口を書く
  - [x] 2.2 結果を本書に記録する

## 完了の判定

- [x] `fmt -check` と `validate` が成功する
- [x] DB のパスワードや AWS の鍵が、コードに無い
- [x] AWS のリソースを作っていない

## 結果（2026-12-14 実施）

| 確認 | 結果 |
| :--- | :--- |
| `terraform fmt -check`、`validate` | 成功した（Terraform 1.9.8、AWS provider 6.75.0） |
| 模擬プロバイダーの `terraform test` | 4 件が成功した。実装の前は失敗した |
| AWS への接続 | していない。リソースは作っていない |

**計画との違い**

- 配置は、いったんインフラ設計 第 13 章の `infra/terraform/` にしましたが、指示により計画どおりの `ops/terraform/` に移し、第 13 章も直しました。
- `validate` だけでなく、`terraform test` で通信の許可と DB の保護を確かめました。
- これらの検査は CI に入れていません。AWS を使い始めるときに足します。

## リスク

| リスク | 対策 |
| :--- | :--- |
| `validate` だけでは、作れることを確かめられない | 使う前に `plan` を人が確認する、と手順に書く |
