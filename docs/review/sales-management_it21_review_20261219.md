---
type: Report
title: "IT21 コードレビュー - 商品の CSV 一括登録"
description: "IT21（Bolt 84-1〜86-1）の 5 視点のレビューの統合結果と、対応の方針。"
tags: [review, it21]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T12:47:19Z }
sources:
  - id: iteration-plan-21
    resource: /development/iteration_plan-21.md
    title: "IT21 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-20T07:16:34Z }
---

# IT21 コードレビュー

## レビュー対象

コミット範囲 `1ed29e81..ecf66dcf` の `apps/sales-management` と `docs/`。programmer・tester・architect・technical-writer・user-representative の 5 視点。

## 総合評価

受入条件 3 件は満たし、層の依存と認可に問題はありませんでした。価格の意味が取込画面に書かれていないことは、誤りにならないまま違う値段が店頭に出るため、直しました。

## 対応したもの

| # | 指摘（重要度） | 指摘元 | 対応 |
| :--- | :--- | :--- | :--- |
| 1 | 価格が 1 個か 100 g あたりか、税抜か税込かが書かれていない（高） | user-representative | 画面とマニュアルに書いた |
| 2 | 区分ごとに使える販売単位と温度帯が分からない（高） | user-representative、technical-writer | 画面とマニュアルに表を足した |
| 3 | 誤りの理由が画面の入力の言葉（「単価」「選んでください」）（高） | technical-writer、user-representative | CSV の言葉にし、書ける値を示した。一覧に商品名を足した |
| 4 | 2 MB を超えると理由の出ないエラーになる（高・中） | tester、programmer、architect | 送る前にブラウザーで大きさを確かめる。5 MB を E2E で確かめた |
| 5 | 全部を読んでから件数を確かめる（中） | architect | 欄の数が 10 万を超えたら打ち切る |
| 6 | 誤りの行が、同じ名前の後の正しい行を誤りにする（中） | tester、programmer | 登録できる行だけが商品名を押さえる |
| 7 | 1,000 件の時間を測っていない（中） | architect、tester | PostgreSQL で約 9 秒（目標 1 分以内）。テストにした |
| 8 | 直して読み直す手順、付録 B の抜け、引用符の理由の文（中・低） | technical-writer、programmer | マニュアルと文を直した |
| 9 | 境界、適用開始日と販路、見出しの空白、SQL の注釈の位置、設計文書の記述（中・低） | tester、programmer、architect | テストと記述を直した |

## 対応しなかったもの（次の判断に回す）

| 指摘 | 指摘元 | 理由と行き先 |
| :--- | :--- | :--- |
| 「1,200」や「円」を読み飛ばしてほしい | user-representative | 受け付ける値の決めを変えるので、専務に確かめる |
| 「誤りの行以外」のあとに読み直すと、登録済みの行が誤りに混ざる | user-representative、technical-writer | 「登録済み」を分けて数えるかは決めの変更。今は手順で補った |
| 同じ名前の規格違いは登録できない | user-representative | D3 の決め。専務に確かめる |
| 総菜は常温だけ、加工品に常温がない | user-representative | US-01 の決め。専務に確かめる |
| ボタンを 2 回押すと二重に登録されうる | tester | 計画の T91 で「防ぐ仕組みは足さない」と決めた。マニュアルに書いた。防ぐなら採番の行で順番を取る |
| 監査の備考で、一括登録と単品の登録を区別できない | architect | 計画は「監査も同じ」。区別するかは次の判断 |
| 「登録できない理由」の置き場所、取込の単体テストが画面の結合テストに寄っている | architect、tester | 触るときに直す |
