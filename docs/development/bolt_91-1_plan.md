---
type: Plan
title: "Bolt 91-1 ステップ計画 - S-14 入荷登録の画面と権限"
description: "IT23 の Bolt 91-1。入荷登録の画面（タブレット向け）、操作「入荷の記録」の権限、仕入先の窓口、監査。"
tags: [plan, bolt, it23]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T05:31:40Z }
sources:
  - id: iteration-plan-23
    resource: /development/iteration_plan-23.md
    title: "イテレーション 23 計画"
  - id: bolt-90-2
    resource: /development/bolt_90-2_plan.md
    title: "Bolt 90-2 ステップ計画"
---

# Bolt 91-1 ステップ計画

## 範囲

認可の変更（新しい操作と、役割への割り当て）と新しい画面は確認必須の項目。IT23 の計画（3.1〜3.3）に書いてあり、ユーザーが「推奨どおり」で承認した。

- 操作「入荷の記録」を足す。初期の割り当ては、工場・経営（専務）・管理者（店舗スタッフは使えない）。Flyway で `役割操作権限` に足す
- 画面 S-14：`GET /stock/arrivals/new`（入力）、`POST /stock/arrivals`（確定。成功は PRG、誤りは同じ画面に理由を出す）。タブレット向け（大きな操作）。送信中はボタンを無効にして二重送信を防ぐ（D6）
- 選択肢：商品（在庫を管理する商品だけ）、仕入先（取引先マスタの仕入先。customer が持つので、shared の窓口 `仕入先の照会` で受ける。D4）、保管場所（ロケーションマスタ）
- 監査：入荷の記録は、90-2 の応用層が残している。画面から確かめる
- メニューに「入荷」を足す

## ステップ

- [x] 1. 失敗するテストを書く：画面（選択肢、確定、入力の誤り、重複、二重送信の対策）、認可（役割ごとの表示と拒否）
- [x] 2. 操作と権限の移行、画面の権限、メニュー
- [x] 3. 仕入先の窓口（shared と customer）、入荷の選択肢（応用層）
- [x] 4. 画面（Controller、テンプレート、二重送信の対策の JS）
- [x] 5. `check`（H2）と `postgresTest`、静的解析を流す
- [x] 6. 計画・index を更新し、OKF を適用してコミットする

## 結果

- 画面 5 件、認可（役割 × 要求）、メニュー、アーキテクチャ、postgresTest 全件、Checkstyle・PMD・SpotBugs が成功
- 仕入先の窓口は shared の `仕入先の照会`（customer が実装）。コレクションは専用のクラス（`仕入先の一覧` など）に包んだ（PMD の規約）
- 一覧の初期データ（仕入先の実データ）は専務の確認待ち。画面は仕入先が無いと選べない
- 実ブラウザの E2E とマニュアルは Bolt 91-2
