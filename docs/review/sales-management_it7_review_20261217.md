---
type: Report
title: "IT7 コードレビュー"
description: "IT7（Bolt 44-1〜47-1）の 5 視点のレビューの統合と、対応の方針。"
tags: [review, it7]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T12:41:35Z }
sources:
  - id: iteration-plan-7
    resource: /development/iteration_plan-7.md
    title: "IT7 Bolt 計画"
---

# IT7 コードレビュー

対象は `55d31cc7..HEAD`（反応の追記の冪等、監査ログの仕上げ、前期比の見せ方、販売ごとの明細の CSV、提案画面の氏名表示と後入力の顧客番号、マニュアル）です。programmer、tester、architect、technical-writer、user-representative の 5 視点で見ました。

## 総合評価

専務の決めた Q11〜Q14、Q16〜Q18 は、画面・API・マニュアルに取り込まれています。重複の抽出（区分の控え、CSV の数の書き方）と、氏名を保存しない窓口（shared の顧客の氏名の照会）は良い形です。残った課題は、同じ追記要求の同時送信が「同時に追記しました」の業務エラーになること、販売ごとの CSV が利用者に届きにくいこと（修正済み）、retail が sales の期間の型を借りていることです。

## 対応した指摘（クローズ前）

| # | 指摘 | 指摘元 | 対応 |
| :--- | :--- | :--- | :--- |
| 1 | 販売ごとの CSV を、アドレス欄に打たせる手順は専務に難しい | user-representative、technical-writer | 売上の画面に「販売ごとの明細を CSV で出力する」のリンクを置いた（表示中の期間）。E2E とテストで確認。8.3 を書き直した |
| 2 | 付録 B Q4-2 が「氏名は出ない（仕様）」のまま | user-representative、technical-writer | 実装に合わせて書き直した |
| 3 | 付録 B Q6-3 と 8・10 章が、片方だけの期間の補いと食い違う | technical-writer | 直した |
| 4 | 上限のメッセージの桁区切り（10000 と 10,000）、断られた出力も監査に残ることの明記 | technical-writer、programmer | `10,000` の書式にし、8.3 に書いた |
| 5 | 10,001 行の実データのテストがない | tester | PostgreSQL のテストを足した（1 販売に 10,001 行を入れて 422 の理由を確かめる） |
| 6 | 照らし合わせる先と人が画面とつながっていない（業務フロー・9 章） | user-representative | 専務が 8.3 の CSV の「後入力」の行で照らし合わせる、と書いた |
| 7 | 業務フローへの入口（はじめに）がない、集計の応答で前の期間を 2 回計算、設計書の見出し | technical-writer、programmer | 直した |

## 次の IT へ持ち越す指摘

| # | 指摘 | 指摘元 | 方針 |
| :--- | :--- | :--- | :--- |
| 1 | 同じ追記要求 ID の同時送信が、確認をすり抜けると UNIQUE 違反から業務エラーになる。冪等のはずが、利用者にはエラーに見える。テストも「業務上の失敗を許す」形（データは 2 行で二重にならない） | programmer、tester、architect | 次の IT。PostgreSQL では違反でトランザクションが中断するため、`ON CONFLICT` か、確認を別のトランザクションにする設計が要る。方針を決めてから直す |
| 2 | retail の domain が、sales の `集計期間` を引数に取る（ADR-015 が retail→sales を許した理由は「売上を起こす」） | architect、programmer | ADR-015 に追記した。期間を shared に置くかは、次に retail が期間を使うときに決める |
| 3 | 分離レベルのテストが注釈の確認だけ。実際に途中で計上を入れて一致が崩れないことは未確認 | tester、architect | 次の IT。H2 では意味が違うため、PostgreSQL のテストで作る |
| 4 | 後入力の顧客番号の打ち間違いで、別の会員に結びつく。確かめる手段（氏名の表示）が要る | user-representative | 専務の判断が要る（氏名を後入力の画面に出してよいか）。承認の項目に載せる |
| 5 | 販売ごとの CSV に控えの番号の列がない。紙の控えと突き合わせにくい | user-representative | 専務の判断で次の IT |
| 6 | 上限の 10,000 行が 12 月の繁忙期に足りるか | user-representative | 12 月の実績で確かめる |
| 7 | 日時の書式・日付の読み・税込の CASE 式の重複、取消日時の範囲条件（索引）、監査の SQL の直書き | programmer、architect | 低。次の返済枠 |
| 8 | 後入力で支払手段が残らない（現金の締めとの差） | user-representative | Phase 2（レジとの関係が決まっていない論点） |
| 9 | 「前週比 前期なし」の読みにくさ、店頭タブレットの置き方の注意 | user-representative | 低。次の IT |
| 10 | テストの層が単体と MockMvc に偏る（Cucumber・E2E に販売ごとの CSV がない） | tester | 次の IT |

## 良かった点

- 追記のみの表の方針を守り、取消を負の行で表した（販売ごとの CSV）。
- 氏名を出す窓口を shared の読み取り専用にし、監査の備考に氏名が残らないことをテストにした。
- 上限の「1 行多く読んで判定する」を、一覧のクラスの境界のテストで固定した。
- 追加のマイグレーションは 2 本とも、既存の行に影響しない追加だけ。
