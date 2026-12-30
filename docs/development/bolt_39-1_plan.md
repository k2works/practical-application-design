---
type: Plan
title: "Bolt 39-1 ステップ計画 - ユーザーマニュアル"
description: "利用者向けのマニュアルと、画面を撮り直す仕組みを作る。"
tags: [plan, bolt]
status: stable
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: iteration
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
---

# Bolt 39-1 ステップ計画 - ユーザーマニュアル

## ステップ

- [x] 1. 画面を撮るテスト（`./gradlew manualScreenshots`）を作り、18 枚を撮る
- [x] 2. [ユーザーマニュアル](/manual/index.md) を書く
- [x] 3. 締めの画面に読み込む財務諸表を、財務諸表の画面と同じ体裁にする（撮影で見つかった）

## 決めたこと

| 項目 | 内容 |
| :--- | :--- |
| 画面の撮り方 | 開発用の構成（H2）に見本のデータを入れて撮る。本番相当のビルドではないが、画面の見た目は同じ |
| 丸数字 | 画像に枠と番号を重ねていないため、本文では画面の言葉で項目を示す |
