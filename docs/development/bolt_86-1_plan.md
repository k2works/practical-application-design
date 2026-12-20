---
type: Plan
title: "Bolt 86-1 ステップ計画 - ひな形の CSV とマニュアル"
description: "IT21 の Bolt 86-1。見出しだけのひな形の CSV を取り出せるようにし、マニュアルと画面の画像、設計文書を合わせる。"
tags: [plan, bolt, it21]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T12:07:19Z }
sources:
  - id: iteration-plan-21
    resource: /development/iteration_plan-21.md
    title: "IT21 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-20T07:16:34Z }
---

# Bolt 86-1 ステップ計画

## 範囲

- `GET /products/import/template`：見出しだけの CSV を返す。Excel で開けるように、UTF-8 の BOM を付ける。見本の行は、間違って登録しないように入れない。
- 画面に、区分などに書ける値を示す。
- マニュアル 2.7 節、付録 B、画面の画像、`ui_design.md`、`domain-model.md`。

## ステップ

- [x] 1. テストを書いて失敗を確かめる（ひな形、ひな形に行を足して読み込める）
- [x] 2. 実装する
- [x] 3. マニュアルと画像、設計文書
- [x] 4. すべてのゲートと SonarQube

## 結果

- ひな形の取り出し、画面の値の説明、マニュアル 2.7 節、付録 B、画像 2 点、設計文書を足した。
- `clean check postgresTest e2eTest manualCapture guidedTour` は成功し、SonarQube の Quality Gate は PASS（新しいコードのカバレッジ 95.3%、新しい指摘 0）。
