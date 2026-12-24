---
type: Plan
title: "Bolt 93-5 計画 - 引当・出庫の E2E、マニュアル、設計文書"
description: "S-15 を実ブラウザーで確かめ、マニュアル第 13 章と設計文書に反映する。"
tags: [plan, bolt, it24]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T10:12:26Z }
sources:
  - id: iteration-plan-24
    resource: /development/iteration_plan-24.md
    title: "IT24 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-24T11:31:26Z }
---

# Bolt 93-5 計画 - 引当・出庫の E2E、マニュアル、設計文書

## ゴール

S-15 を、タブレットの幅で、Chromium と WebKit の両方で確かめる。マニュアル第 13 章と設計文書（データモデル・ドメインモデル・UI 設計・権限）を、実装に合わせる。

## ステップ

- [x] 1. 失敗する E2E：引当を確定し、出庫する。足りないときは不足を見せて確定させない
- [x] 2. マニュアルのキャプチャ（13 章用）を足す
- [x] 3. マニュアル第 13 章「引当と出庫」、付録 B、索引、はじめに、mkdocs を足す
- [x] 4. 設計文書（data_model、domain_model、ui_design、権限の表）に反映する
- [ ] 5. e2e・manualCapture・guidedTour を含む全体の確認（IT の終わりにまとめて行う。本 Bolt では E2E の対象テストだけを流す）

## 結果

引当E2eTest（Chromium・WebKit）が通った。マニュアルは第 13 章と付録 B.10 を足した（B.10 以降は 1 つずつ後ろにずらした）。設計文書は、UI 設計（S-15、メニュー、トレーサビリティ）、データモデル（引当の表、ロット内連番）、ドメインモデル（13.2）、バックエンドのアーキテクチャに反映した。待ち時間の上限（T95）の確認と、全体の e2e・manualCapture・guidedTour は、IT24 の終わりにまとめて行う。
