---
type: Plan
title: "Bolt 87-1 ステップ計画 - 一括登録の二度押しを防ぐ"
description: "IT22 の Bolt 87-1。読み込み中は一括登録のボタンを押せなくし、押し直しによる二重登録を防ぐ。"
tags: [plan, bolt, it22]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-23T00:44:26Z }
sources:
  - id: iteration-plan-22
    resource: /development/iteration_plan-22.md
    title: "IT22 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-23T00:44:25Z }
---

# Bolt 87-1 ステップ計画

## 範囲

- 「読み込んで登録する」を押したら、ボタンを無効にし、「読み込んでいます」と出す（D1）。
- 大きさの確認で止めたとき（1 MB を超える）は、ボタンを無効にしない。
- サーバー側は変えない。

## ステップ

- [ ] 1. E2E のテストを書いて失敗を確かめる（押した後にボタンが無効、1 MB 超では無効にならない、誤りの結果の後は押し直せる）
- [ ] 2. 画面の動き（`import-size.js` を整理して足す）
- [ ] 3. マニュアル 2.7 と `ui_design.md` を合わせる
- [ ] 4. `check`・`e2eTest` を実行する
