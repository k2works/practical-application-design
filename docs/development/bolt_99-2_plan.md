---
type: Plan
title: "Bolt 99-2 計画 - IT25 のレビュー指摘の対応"
description: "5 視点のレビューのうち、IT25 の中で閉じられる指摘（未読の件数の範囲、弱いアサーション、文書のずれ）を直す。"
tags: [plan, bolt, it25, review]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T17:03:26Z }
sources:
  - id: it25-review
    resource: /review/sales-management_it25_review_20261225.md
    title: "IT25 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-24T23:22:34Z }
---

# Bolt 99-2 計画 - レビュー指摘の対応

対応の範囲と、持ち越しの方針は、レビューレポート（IT25）に書いた。

## ステップ

- [x] 1. 未読の件数を、一覧と同じ「新しい順の 200 件」に揃える（`期限通知Mapper.xml`）
- [x] 2. テストの弱いアサーションを直す（期限通知E2eTest、棚卸画面Test、期限通知画面Test）
- [x] 3. 文書のずれを直す（mkdocs の nav、付録 B Q12-2 と早見表、14 章の廃棄、data-model の既読、計測の表、マニュアルの索引）
- [ ] 4. `check postgresTest e2eTest` と Sonar を通す
