---
type: Plan
title: "Bolt 113-4 計画"
description: "設計書への反映（IT28 のレビュー「中」の返済）。"
tags: [plan]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-29T06:48:31Z }
---

# Bolt 113-4 計画

設計書への反映（IT28 のレビュー「中」の返済）。`domain-model.md` に EC 注文のコンテキスト（`ecorder`）の要素が無く、`data-model.md` の EC の表は、第 11 章の表の 1 行に長く書かれていて読みにくい。

## 決めたこと

- `domain-model.md` に「13.7 EC 注文（IT27〜IT28）」を足す。集約・状態・値オブジェクト・ルール・リポジトリ・共有の窓口を、実装の名前で載せる。IT29 で入れた変更（状態の判定、まとめて読む、在庫不足）も載せる
- `data-model.md` に「11.1 EC 注文のテーブル」を足す。テーブルごとに、列・制約・備考を表にする（マイグレーションと突き合わせる）
- 表・コードの変更なし（文書だけ）

## ステップ

- [x] 計画を書く（この文書）
- [x] 実装（`ecorder/domain`、`shared`）とマイグレーションを読み、要素と列を洗い出す
- [x] `domain-model.md` 13.7 を書く
- [x] `data-model.md` 11.1 を書く
- [ ] OKF を適用し、`gulp okf:check` が ERROR 0（IT29 の終わりの文書の整理でまとめて行う）
- [x] コミット
