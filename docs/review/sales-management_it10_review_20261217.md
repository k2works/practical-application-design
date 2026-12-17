---
type: Report
title: "IT10 コードレビュー"
description: "IT10（Bolt 54-1〜55-2）の 5 視点のレビューの統合と、対応の方針。"
tags: [review, it10]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-17T02:30:59Z }
sources:
  - id: iteration-plan-10
    resource: /development/iteration_plan-10.md
    title: "IT10 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-17T03:02:12Z }
---

# IT10 コードレビュー

対象は `2da9f5ce..HEAD`（案内対象の抽出 US-17、shared の窓口 3 つ、IT9 の持ち越し D・F・H・I・J・K の返済、マニュアル 11 章）。programmer・tester・architect・technical-writer・user-representative の 5 視点。

## 総合評価

境界の切り方（shared の窓口 3 つ、ADR-017）、SQL の正しさ（取消の除外、来店日数、分類パス）、個人情報の扱い（URL・監査に氏名を出さない）は、5 視点とも良いと評価した。重要度「高」は、テストの弱さ 1 件、文言とドメインの境界のずれ 1 件、設計の置き場所 1 件、業務の判断 2 件。

## 対応した指摘（クローズ前）

| 指摘 | 指摘元 | 対応 |
| :--- | :--- | :--- |
| 除外のテストが、除外が壊れても通る（高） | tester | 除外あり・なしを比べ、対象が 1 件減ること、除外した顧客の欄に氏名が移ることを確かめる形にした |
| 「次の日数より前」と実装（N 日前ちょうどを含む）がずれる（高） | programmer、technical-writer | 画面とマニュアルを「次の日数以上前」に揃えた |
| 「一度も買っていない顧客は出ない」の注記が狭い（中） | technical-writer、architect、tester | どの条件でも買った履歴のある顧客だけが対象、と書き直した。付録 B に追加した |
| 監査の契機の記述が実装と違う（中） | technical-writer | 「抽出するたびに記録」と直し、対象の表の名前を添えた |
| 付録 B に検証の文言が漏れている（中） | technical-writer | 範囲外の数・上限超えを Q8-1・早見表に足した |
| 店頭で氏名の一覧が見える（懸念）、メニューに出さない理由 | user-representative、technical-writer | 11 章の注意に、お客様の前で開かないこと、メニューに出さない理由を書いた |
| マニュアルに「確認中」と書いている | technical-writer | 3.4 から外した（確認事項は計画で追う） |
| 分類を proposal で展開する案が ADR にない（高） | architect | ADR-017 の却下案に足し、IT11 の判断に持ち越した |

## 持ち越し（IT11 の候補）

| # | 内容 | 指摘元 | 方針 |
| :--- | :--- | :--- | :--- |
| A | 「ギフトセットの購入」と「ギフト送付実績」は別物。ギフト送付先の有無の方が近い（高） | user-representative | 専務の Q26 の回答で決める。回答後に受入条件・実装・マニュアルを直す |
| B | 一覧に最終購入日・来店回数の列が欲しい（除外の判断材料）（高） | user-representative | 窓口の返す値を足す。IT11 の候補（US-18 と一緒に） |
| C | 分類の展開を proposal に移す（retail が product を知らない形）（高） | architect | ADR-017 の却下案に記録。専務の Q26 の回答後に判断 |
| D | 期間の言い方（「最近 N 日以内に買った」「N 日以上買っていない」）、日付の範囲指定（去年の同じ時期） | user-representative | 候補ストーリー |
| E | 一覧の上限・条件ゼロの抜け道（来店回数の最小 0、0 日以上前）（中） | programmer | 条件の検証を見直す。境界のテストを足す |
| F | テストの境界値（500/501、3650、最小=最大、枝番 01、取消とギフトの組み合わせ）（中） | tester | IT11 のテストの返済 |
| G | 分類の商品の IN 句に件数の上限がない（中） | programmer、architect、tester | 配列で渡す形を検討 |
| H | 除外を押すたびに抽出と監査の記録が走る（中） | programmer、user-representative | US-18 の下書きの設計と一緒に決める |
| I | ギフト送付先を集約ルートにする薄いルートの案（中）、`@ValueObject` が `@Entity` を持つ点 | architect | IT11 で判断 |
| J | ArchUnit：店頭販売Mapper の例外の絞り込み、窓口を実装してよい場所の固定、分類の窓口の使い手の規則（中） | architect | IT11 のテストの返済 |
| K | 使われていない API（`ギフト実績の指定.から` など）、ギフト分類コードの二重定義、リンクのコンテキストパス（低） | programmer | IT11 の掃除 |
| L | US-18 の受入条件に「抽出と除外をそのまま送信・宛名印刷に使える」を足す。メニューに載せる時期を計画に書く | user-representative | US-18 の計画で |

## 視点ごとの要点

- programmer：重要度「高」の欠陥はなし。SQL・個人情報・値オブジェクトの不変条件は良い。条件ゼロの抜け道と IN リストの上限を中で指摘。
- tester：受入条件 AC3（除外）のテストが弱い点を高で指摘（対応済み）。境界値と枝番の除外が抜けている。共有 H2 での 500 件の切り落としに注意。
- architect：窓口 3 つは妥当。分類の窓口の置き場所と、ギフト送付先を集約ルートにしなかった理由の弱さを指摘。shared の肥大化に注意。
- technical-writer：画面とマニュアルの文言の境界のずれを高で指摘（対応済み）。付録 B の漏れと、キャプチャの置き場所。
- user-representative：条件付きで受け入れ。ギフト条件のずれと、一覧の列が足りない点を高で指摘（専務の確認と IT11 へ）。
