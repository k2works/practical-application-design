---
type: Plan
title: "Bolt 27-2 ステップ計画 - 顧客登録の画面（S-05）と顧客の候補の部品"
description: "IT3 の Bolt 27-2。店舗スタッフが氏名と電話番号だけで顧客を登録する画面を作る。同じ電話番号の顧客は、候補として示す。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-15T09:49:09Z }
sources:
  - id: iteration-plan-3
    resource: /development/iteration_plan-3.md
    title: "IT3 Bolt 計画"
---

# Bolt 27-2 ステップ計画 - 顧客登録の画面（S-05）と顧客の候補の部品

## ゴール

店舗スタッフが、氏名と電話番号（または会員番号）で顧客を登録できます。同じ電話番号の顧客がいれば、既存の顧客を示し、同一人物なら選べ、別人なら会員番号で続けられます。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（goal の実行中のため、承認は後でまとめて受ける） |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| S-05 の画面（入力、成功、失敗、重複の候補）と、候補を示す部品（画面の一部）、候補を表示したことの監査 | 顧客の検索（28-1）、履歴と詳細（29-1）、案内可否・メール・ギフト送付先 |
| E2E（Chromium と WebKit） | 販売への顧客の紐づけ（US-13） |

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| 画面 | `GET /customers/new`、`POST /customers`（氏名 name・電話番号 phone・会員番号 memberNumber）。成功は `/customers/new?registered=顧客番号` へ（PRG） |
| 失敗 | 入力の誤りは、同じ画面に理由を出し、入力を残す。候補があれば、表で示す（氏名、会員番号、電話番号の下 4 桁） |
| 候補の部品 | `customer/candidates` の断片。28-1 の検索結果でも使う。「選ぶ」は顧客の詳細（29-1）へ進む |
| 個人情報 | 候補に出す電話番号は下 4 桁だけ。候補を表示したら、顧客ごとに操作「閲覧」を監査に残す。店舗スタッフの役割だけが使える（`顧客` の操作） |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 計画を書く
- [x] 2. 画面のテスト（MockMvc）を書き、失敗を確かめる
- [x] 3. 画面と部品を作る
- [x] 4. E2E を書き、通す
- [x] 5. 設計書（UI 設計 6.4）とマニュアルへの反映を確かめる
- [x] 6. `check`、`e2eTest`、`postgresTest`、SonarQube を通す
- [x] 7. 完了の確認と記録

## 完了の判定

- [x] 氏名と電話番号だけで登録でき、顧客番号が表示される
- [x] 同じ電話番号なら、候補が示され、登録されない。会員番号を入れると登録できる
- [x] 入力の誤りは理由が出て、入力が残る
- [x] 候補の表示が監査に残る。店舗スタッフ以外は使えない
- [x] `check`、`e2eTest`、`postgresTest` が成功し、SonarQube が PASS である

## 結果（2026-12-15）

| 確認 | 結果 |
| :--- | :--- |
| 画面 | S-05。GET /customers/new、POST /customers（name・phone・memberNumber）、成功は PRG（registered）。仮の画面を外した |
| 候補 | 候補の部品（customer/candidates）。電話番号は下 4 桁だけ。表示したら顧客ごとに「閲覧」を監査に残す |
| 権限 | POST /customers は 顧客 の操作（店舗スタッフ） |
| E2E | Chromium・WebKit で、登録→候補→会員番号で続行 |
| ゲート | check・e2eTest・postgresTest・guidedTour 成功、SonarQube PASS |
| ゲート | 設計書は 6.4 の記述どおりで、変更なし |
