---
type: Plan
title: "Bolt 88-1 ステップ計画 - 一括登録の備考と、理由の置き場所と、取込の単体テスト"
description: "IT22 の Bolt 88-1。一括登録の監査の備考を区別し、登録できない理由をドメインへ移し、取込の分け方を単体で確かめる。"
tags: [plan, bolt, it22]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-23T02:47:08Z }
sources:
  - id: iteration-plan-22
    resource: /development/iteration_plan-22.md
    title: "IT22 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-23T00:44:26Z }
  - { by: human:k2works, at: 2026-12-23T03:50:02Z }
---

# Bolt 88-1 ステップ計画

## 範囲

- 一括登録の監査の備考を「CSV 一括登録 N 行目、商品名: …、店頭の単価: … 円」にする（D2）。単品は変えない。
- 「登録できない理由」を商品区分（ドメイン）に持たせる（D3）。文は変えない。
- `商品の一括登録` の分け方を、データベースなしで確かめる（D4）。

## ステップ

- [x] 1. テストを書いて失敗を確かめる（備考の文、ドメインの理由、取込の単体テスト）
- [x] 2. 商品区分に理由を持たせ、`商品の登録` から呼ぶ
- [x] 3. 一括登録の経路で、備考に行番号を付ける
- [x] 4. マニュアル 10 章と付録 B を合わせる
- [x] 5. `check`・`postgresTest`・`e2eTest`・`manualCapture`・`guidedTour` を実行する

## 結果

- 一括登録の監査の備考は「CSV 一括登録 N 行目、商品名: …、店頭の単価: … 円」になりました。単品の登録は変えていません（D2）。
- 「単品として登録できない理由」は商品区分が言います。文は変えていません（D3）。
- 取込の単体テスト（`商品の一括登録Test`、5 件）を、データベースなしで足しました（D4）。
- マニュアル 10 章に「CSV で一括登録した商品を見分ける」を、付録 B に Q6-6 を足しました。
- `clean check postgresTest e2eTest manualCapture guidedTour` はすべて通りました。SonarQube は PASS です（新規カバレッジ 95.3、違反 0、重複 0）。
- 最初の実行は、新しいテスト 2 本が checkstyle（最後の改行）と PMD（`getClassLoader`、テストの中の制御構文）で落ちたので、直しました。
