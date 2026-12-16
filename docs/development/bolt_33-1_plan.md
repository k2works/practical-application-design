---
type: Plan
title: "Bolt 33-1 ステップ計画 - マニュアルの画面キャプチャを自動で再生成し、店頭販売・取消・利用者の章を足す（IT3 の T14）"
description: "IT4 の Bolt 33-1。IT3 で「仕組みがない」ため載せなかったキャプチャを、E2E ツールで再生成できるようにし、未作成の章を書く。"
tags: [plan, bolt]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T01:25:10Z }
sources:
  - id: iteration-plan-4
    resource: /development/iteration_plan-4.md
    title: "IT4 Bolt 計画"
---

# Bolt 33-1 ステップ計画 - マニュアルの画面キャプチャを自動で再生成し、店頭販売・取消・利用者の章を足す（IT3 の T14）

## ゴール

`./gradlew manualCapture` で画面の PNG が docs/manual/assets に再生成できる。店頭販売・販売の取消・利用者・権限の章と索引が揃う。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | まとめて（goal の実行中のため、承認は後でまとめて受ける） |

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| 専用のタスク `manualCapture`（既定の test と e2eTest から除く）、ダミーのデータで撮るキャプチャ用テスト、店頭販売・販売の取消・利用者・権限の章、既存章への画像の追加、索引（index・はじめに・mkdocs.yml） | 本番環境への接続、手作業の画像、画面の動画 |
| T14：画面を作る Bolt の計画にマニュアルを入れる |  |

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| 撮り方 | Playwright（Chromium）で、専用の H2 とダミーの商品・販売を用意したアプリに入り、各画面を撮る。本番や実在の顧客は使わない |
| 除外 | タグ `manual` を付け、test と e2eTest から除く。画像を勝手に上書きしないため |
| 命名 | `<章番号>-<スラッグ>.png`（例 `04-retail-sales.png`） |
| 章 | 04 店頭販売、05 販売の取消、06 利用者・権限。節の順は creating-manual の型に従う。ログイン関連は 00 に既にある |

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 計画を書く
- [x] 2. タグ `manual` と `manualCapture` を作り、撮るテストを書く（失敗を確かめる）
- [x] 3. 画像を生成する
- [x] 4. 章 04〜06 を書き、既存章に画像を足す
- [x] 5. 索引（index・はじめに・mkdocs.yml）を揃える
- [x] 6. `check`・`e2eTest` が影響を受けないことを確かめる
- [x] 7. Markdown と OKF を通す
- [x] 8. 完了の確認と記録

## 完了の判定

- [x] `manualCapture` で PNG が再生成できる
- [x] 章 04〜06 が節の型どおりに揃う
- [x] 索引と mkdocs.yml が揃う
- [x] `check` と `e2eTest` が成功する

## 結果（2026-12-15）

| 確認 | 結果 |
| :--- | :--- |
| キャプチャの再生成 | `./gradlew manualCapture` で 6 枚の PNG が docs/manual/assets に出る（専用の H2 とダミーデータ） |
| 章 | 04 店頭販売、05 販売の取消、06 利用者・権限を追加。02・03 に画像を追加。索引と mkdocs.yml を更新 |
| 既定の検証への影響 | タグ manual を test と e2eTest から除外。check・e2eTest・postgresTest・guidedTour が成功 |
| 品質 | SonarQube Quality Gate と未解決の指摘は上の確認のとおり |
