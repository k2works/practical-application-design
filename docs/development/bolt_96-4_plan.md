---
type: Plan
title: "Bolt 96-4 計画 - 棚卸表（印刷用・CSV）、E2E、マニュアル（US-33）"
description: "数える前の棚卸表（印刷用の画面と CSV）、Chromium と WebKit の E2E、マニュアルの新しい章を足して、US-33 を閉じる。"
tags: [plan, bolt, it25, stocktake, manual]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T14:14:48Z }
sources:
  - id: iteration-plan-25
    resource: /development/iteration_plan-25.md
    title: "IT25 Bolt 計画（US-33、決定 E1〜E3）"
  - id: bolt-96-3-plan
    resource: /development/bolt_96-3_plan.md
    title: "Bolt 96-3 計画"
verified:
  - { by: human:k2works, at: 2026-12-24T23:22:34Z }
---

# Bolt 96-4 計画 - 棚卸表（印刷用・CSV）、E2E、マニュアル

IT25 の計画（タスク 2.8、2.9、2.10。細目 2-f、3-c）。画面のキャプチャは `manualCapture` で作る（手で置かない）。

## 設計の要点

- 棚卸表は、数える前に紙で持ち歩く表。ロット・商品・期限・帳簿数に、実数と理由の空欄を付ける。印刷用の画面（`/stock/stocktakes/{番号}/sheet`）と CSV（`.../sheet.csv`）を、棚卸の操作に含める（URL の権限は、既存の `/stock/stocktakes/**` が効く）。
- CSV は、共通の `CSVの文字`（式の無害化・引用符・BOM・CRLF）を使う。ロット番号は人が入れるので、無害化が要る。
- 数える表の入力に `aria-label` を付ける（ロットごとに、どの欄かが分かる）。E2E とスクリーンリーダーの両方に効く。
- E2E は、専用の保管場所を作って、数える対象を 1 ロットに絞る（ほかのテストのロットを巻き込まない）。

## ステップ

- [x] 1. 失敗するテスト：棚卸表（画面・CSV）、CSV の式の無害化
- [x] 2. 棚卸表（`棚卸画面` の 2 つの GET、テンプレート、数える表からのリンク、入力の `aria-label`）
- [x] 3. E2E（`棚卸E2eTest`。Chromium と WebKit。768 px 幅）
- [x] 4. マニュアル `14-棚卸.md`（キャプチャ、付録 B の Q、索引、mkdocs）
- [x] 5. 設計書（UI 設計 S-17 の現状）、`check postgresTest e2eTest manualCapture`、`sonar-local:check`

## 結果

- 棚卸表は、印刷用の画面と CSV（共通の `CSVの文字` を使用）。数える表の入力に、ロットごとの `aria-label` を付けた。
- E2E `棚卸E2eTest` は、Chromium と WebKit（768 px 幅）で緑。専用の保管場所を作って、ほかのテストのロットを巻き込まない。
- マニュアル第 14 章と、付録 B.12（Q12-1〜Q12-4。早見表の追加で、以降を B.13・B.14 に繰り下げ）。画面のキャプチャ 5 枚は `manualCapture` で作った（見本のデータだけ）。
- `MockMvc` のあとに `goBack` すると `ERR_CACHE_MISS` になるので、キャプチャは URL で戻る。
