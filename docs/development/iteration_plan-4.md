---
type: Plan
title: "IT4 Bolt 計画 - 導入の準備"
description: "IT4（2027-02-15〜02-26）のうち、AWS を使わずに進められる導入の準備（データ移行と操作マニュアル）の Bolt の順、完了の判定、残る人の作業を定める。"
tags: [development, iteration, bolt, ai-dlc]
status: draft
sources:
  - id: release-plan
    resource: /development/release_plan.md
    title: "リリース計画 - C 社 生産管理システム Phase 1（MVP）"
  - id: operation
    resource: /design/operation.md
    title: "運用設計"
generated: { by: claude-code/2.1.352, at: 2026-12-27T06:41:11Z }
---

# IT4 Bolt 計画 - 導入の準備

[リリース計画](release_plan.md)の第 7〜8 週にあたります。2026-12-26 の「以後確認は不要」により、承認を待たずに前倒しで進めます。

## ゴール

導入の日に、既存の在庫と受注残をシステムに移せる。担当者が、画面の操作を手引きで確かめられる。

## デモ項目

1. 棚卸の実数を CSV で取り込み、製品在庫に移行用ロットの在庫が出る
2. 納期を過ぎたものを含む受注残を CSV で取り込み、受注一覧に元の日付で出る
3. 役割ごとの章がある操作マニュアルを読める

## Bolt の順

| 順 | Bolt | 内容 | 状態 |
| :--- | :--- | :--- | :--- |
| 1 | [30](bolt_30_plan.md) | 導入時のデータ移行（在庫、受注残） | 完了 |
| 2 | 31 | 利用者向けの操作マニュアル（`./gradlew manualScreenshots` で画像を撮り直せる） | 完了 |

## この計画の外に残るもの

| 項目 | 理由 |
| :--- | :--- |
| ステージングと本番の構築、自動デプロイ（19、20） | AWS の費用を伴うので、作ると決めるまで保留 |
| 時点復旧の訓練 | 上の構築の後 |
| 受け入れ、現場への説明、導入 | 利用者が行う |
