---
type: Plan
title: "Bolt 37-1 ステップ計画 - ステージングの構築の準備"
description: "ステージングと本番の構成のコード、移行用イメージ、手元の稽古。適用はしない。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 37-1 ステップ計画 - ステージングの構築の準備

2026-12-31 に、開発者が OI-006、008〜010 を決め、「デプロイはしないで準備だけ」と指示しました。この Bolt は適用しません。

- [x] 移行用イメージ（Dockerfile の `migration`）と、DB の利用者を作る SQL
- [x] 手元の稽古 `npx gulp infra:rehearse`（利用者の作成、移行、起動、整合の確認、復元）
- [x] Terraform（global、staging、production）と `npx gulp infra:validate`
- [x] [セットアップ手順書](../operation/aws_environment_setup.md)
- [ ] AWS への適用（承認が必要。アカウント、ドメイン名、通知先が先）

手順書の第 6 章の項目（外形監視、WAF、CloudTrail、自動デプロイ）は、まだコードにしていません。
