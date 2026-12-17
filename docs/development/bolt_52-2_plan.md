---
type: Plan
title: "Bolt 52-2 ステップ計画 - コードの返済"
description: "IT9 の Bolt 52-2。IT8 のレビューの持ち越し C・D・E・G（紙の控えの直書き、前期比の表示、氏名の照会の使い手、顧客を確かめるの不正入力）を返す。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T23:25:39Z }
sources:
  - id: iteration-plan-9
    resource: /development/iteration_plan-9.md
    title: "IT9 Bolt 計画"
  - id: review-8
    resource: /review/sales-management_it8_review_20261217.md
    title: "IT8 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-17T00:45:18Z }
---

# Bolt 52-2 ステップ計画 - コードの返済

## ゴール

IT8 のレビューで持ち越した、コードの重複と境界の指摘（C・D・E・G）を返す。画面や仕様は変えない。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（IT9 の承認は最後にまとめて受ける）。スキーマの変更なし |
| C | SQL の `'紙の控え'` の直書きをやめ、保存する側の定数（`販売の記録.控えの外部システム`）を MyBatis の `bind` で渡す。引数は増やさない（期間の record にまとめる案は、引数が増えないので不要になった） |
| D | `前期比` の表示の文字（「前期なし」「+8.0%」「105%」）を、ドメインから画面の側（`前期比の表示`）へ移す。ドメインは割合・増減・比べられるかだけを持つ |
| E | `顧客の氏名の照会` を使えるのは、画面の層・shared・実装の `customer.application` だけ、という ArchUnit の規則を足す（見本の違反で検出を確かめる） |
| G | `POST /retail-sales/backfill/customer-check` は、数量や金額に数字以外が入っていても 400 にせず、画面に戻す（`BindingResult` を受ける） |
| 範囲外 | 支払手段、前年同月の比較（Phase 2 以降） |

## ステップ

- [x] 1. テスト（赤）：G（数量が数字でないまま確かめる）。D の表示のテストを画面の側へ移す
- [x] 2. G・C・D の実装
- [x] 3. E の規則と見本の違反
- [x] 4. ゲートと Sonar

## 結果

- G：`customer-check` に `BindingResult` を足し、数量・金額が数字でなくても 200 で画面に戻る。打った控え番号と顧客番号は残る。
- C：`期間の明細` の先頭で `bind` し、`控え番号` の部品は `#{控えの外部システム}` を使う。PostgreSQL のテストも通った。
- D：`前期比の表示`（sales.presentation）を作り、`前期比` から `比率の表示`・`表示` を外した。テストは画面の側と、割合の数だけを見るドメインのテストに分けた。
- E：`顧客の氏名の照会は画面の層だけが使う` を足した。見本の違反（`namelookup`）で検出を確かめた。現在の使い手は、提案と後入力の画面の用意（どちらも presentation）だけで、規則に通る。
- ゲートと Sonar の Quality Gate は PASS（未解決の指摘 0）。画面と仕様に変更なし。マニュアルと付録 B の確認は不要（確認済み）。
