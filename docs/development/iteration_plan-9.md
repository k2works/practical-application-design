---
type: Plan
title: "IT9 Bolt 計画 - 技能マップ、作業標準、OJT の記録"
description: "技能マップと作業標準、OJT の計画と実績の Bolt の順と AI の仮定を定める。"
tags: [development, iteration, bolt, ai-dlc]
status: draft
sources:
  - id: release-plan
    resource: /development/release_plan.md
    title: "リリース計画"
  - id: user-story
    resource: /requirements/user_story.md
    title: "ユーザーストーリー"
generated: { by: claude-code/2.1.352, at: 2026-12-30T09:51:40Z }
---

# IT9 Bolt 計画 - 技能マップ、作業標準、OJT の記録

## ゴール

どの技能を何人が一人でできるかが分かり、若手の育成の計画と実績が残る。

## Bolt の順

| 順 | Bolt | ストーリー | 内容 |
| :--- | :--- | :--- | :--- |
| 1 | 45 | US-51 | 技能マップと作業標準 |
| 2 | 46 | US-52 | OJT の計画と実績 |

Bolt ごとに、テストを書いて失敗を確かめてから実装し、終わりに `./gradlew check` を走らせます。

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| 課長の役割は作らず、金型製作課が記録する。社長は参照だけ | 役割を足す |
| 対象の担当者は、有効な担当者マスタの全員 | 部門で絞る |
| 作業標準は文章（2000 文字まで）で、写真や図面は添付しない | ファイルの保存先を作る |
| 技能の名前の変更と削除は扱わない | 足す |
| OJT の実績を記録しても、技能マップのレベルは自動で上げない | 自動で上げる |
| 工程実績（量産）との紐づけはせず、金型製作の案件の工程だけを結び付ける | 紐づけを足す |

## この計画の外に残るもの

会計・給与パッケージへの連携の形式。
