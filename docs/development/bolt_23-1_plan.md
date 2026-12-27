---
type: Plan
title: "Bolt 23-1 ステップ計画 - IT4 のデモ項目のシナリオ"
description: "IT4 のデモ項目を受け入れシナリオにして、失敗を確かめる計画。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-27T11:00:00Z }
sources:
  - id: iteration-plan-4
    resource: /development/iteration_plan-4.md
    title: "IT4 Bolt 計画"
---

# Bolt 23-1 ステップ計画 - IT4 のデモ項目のシナリオ

## ゴール

IT4 で作るものを、実行できる受け入れシナリオにする。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| 承認 | IT4 の計画の承認（2026-12-27、開発者） |

## 決まり

| 項目 | 内容 |
| :--- | :--- |
| 文 | [IT4 の Bolt 計画](iteration_plan-4.md)のデモ項目のとおり |
| 未完成の扱い | `@wip` を付けて `check` と CI から除く。実装した Bolt でステップを書き、通ったら `@wip` を外す |
| ステップの定義 | この Bolt では書かない。画面がまだないため、実装する Bolt で書く |

## ステップ

- [x] 1. フィーチャーファイルを書く
- [x] 2. `acceptanceWip` で 3 シナリオが失敗することを確かめる
- [x] 3. `test` に影響しないことを確かめて記録する

## 結果

| 確認 | 結果 |
| :--- | :--- |
| 失敗の確認 | 3 シナリオが、ステップの未定義で失敗することを `acceptanceWip` で確かめた |
| 影響 | `@wip` を除いた `test` は成功する |
