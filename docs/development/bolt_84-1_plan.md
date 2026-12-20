---
type: Plan
title: "Bolt 84-1 ステップ計画 - CSV を読み込んで商品を登録する"
description: "IT21 の Bolt 84-1。画面で CSV を選び、全部の行が正しければ直営小売の商品として登録して件数を出す。文字コードと上限を含む。"
tags: [plan, bolt, it21]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T11:33:12Z }
sources:
  - id: iteration-plan-21
    resource: /development/iteration_plan-21.md
    title: "IT21 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-20T07:16:33Z }
---

# Bolt 84-1 ステップ計画

## 範囲

`GET /products/import` で CSV を選び、`POST /products/import` で登録する。1 行でも誤りがあれば、行番号と理由を 1 つ出して、何も登録しない（誤りの一覧と、誤りの行以外の登録は 85-1）。

## ステップ

- [x] 1. テストを書いて失敗を確かめる（画面、CSV の読み取り、文字コード、上限）
- [x] 2. CSV の読み取りと、行から商品の内容への変換
- [x] 3. 一括登録（1 つの取引。1 件ごとに監査に残す）
- [x] 4. 画面と、一覧からのリンク
- [x] 5. `check` を実行する

## 設計の判断

| 項目 | 内容 |
| :--- | :--- |
| 読み取りの場所 | ファイルの形は画面の関心なので、`presentation`。値の検査は、単品の登録の画面と同じ `商品の入力` を通す |
| 登録の規則 | `商品の登録` を行ごとに呼ぶ。画面の単品の登録と同じ規則と監査になる |
| 大きさ | 画面の上限は 1 MB。受け付ける側の上限は 2 MB にして、超えた理由を画面に出せるようにする |
| 権限 | 変えない（`/products/**` は「商品の管理」） |

## 結果

- `GET/POST /products/import` と、商品の一覧の「CSV で一括登録する」を足した。表と認可の設定は変えていない。
- テストは、直す前に失敗することを確かめた。`check`・`postgresTest`・`e2eTest` は成功した。
- 実際のサーバーでのファイル送信と、1 MB を超えたときの理由は、E2E（Chromium・WebKit）で確かめた。2 MB を超えるファイルは受け付ける側で断られ、画面の理由は出ない。
- CSV の読み取りは、PMD の規約に合わせて、欄を正規表現で取り出す形にした。
