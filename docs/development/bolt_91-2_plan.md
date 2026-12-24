---
type: Plan
title: "Bolt 91-2 ステップ計画 - 入荷登録の E2E・マニュアル・設計書の反映"
description: "IT23 の Bolt 91-2。実ブラウザでの入荷登録の E2E、マニュアル第 12 章、設計書への反映、品質ゲート。"
tags: [plan, bolt, it23]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T05:50:12Z }
sources:
  - id: iteration-plan-23
    resource: /development/iteration_plan-23.md
    title: "イテレーション 23 計画"
  - id: bolt-91-1
    resource: /development/bolt_91-1_plan.md
    title: "Bolt 91-1 ステップ計画"
---

# Bolt 91-2 ステップ計画

## 範囲

入荷登録（S-14）を、実ブラウザ（Chromium・WebKit）で確かめ、業務担当者が読むマニュアル第 12 章を足し、設計書に実装を反映する。IT23 の計画 3.4〜4.x に当たる。

- E2E：専務（経営）でログインし、仕入先と商品を選んで受領を記録する。期限切れの受領は理由つきで断られる。タブレット幅（768 px）で操作できる
- マニュアル：第 12 章「入荷と在庫」。画面キャプチャは `manualCapture` で撮る（ダミーの仕入先・商品だけ。個人情報なし）
- 設計書：ドメインモデル、データモデル、UI 設計、アーキテクチャ、ADR-014・015
- 品質ゲート：`clean check postgresTest e2eTest manualCapture guidedTour`

## ステップ

- [x] 1. 入荷登録の E2E を書き（Chromium・WebKit、タブレット幅）、通す
- [x] 2. キャプチャの spec に入荷の画面を足し、マニュアル第 12 章を書く。索引（`index.md`・`00-はじめに.md`・`mkdocs.yml`）を揃える
- [x] 3. 設計書への反映（`domain-model.md`・`data-model.md`・`ui_design.md`・`architecture_backend.md`・ADR-014・015）
- [x] 4. 品質ゲートを流す。関係のないキャプチャは戻す
- [x] 5. 計画・index を更新し、OKF を適用してコミットする

## 結果

- ゲート `clean check postgresTest e2eTest manualCapture guidedTour` が成功（9 分 12 秒）。入荷登録の E2E は Chromium・WebKit の両方で通った
- メニューに「入荷」が増えたため、専務で撮る既存のキャプチャも撮り直した（キャプチャのメニュー部分だけの差）
- 第 12 章は draft。人の確認で verify する
