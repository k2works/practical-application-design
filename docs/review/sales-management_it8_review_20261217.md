---
type: Report
title: "IT8 コードレビュー"
description: "IT8（Bolt 48-1〜50-1）の 5 視点のレビューの統合と、対応の方針。"
tags: [review, it8]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T14:30:30Z }
sources:
  - id: iteration-plan-8
    resource: /development/iteration_plan-8.md
    title: "IT8 Bolt 計画"
verified:
  - { by: human:k2works, at: 2026-12-16T21:44:02Z }
---

# IT8 コードレビュー

対象は `dc0a9943^..HEAD`（反応の追記の同時送信、集計の分離レベルと取消日時の範囲、後入力の「顧客を確かめる」と控え番号の列、前週比の文、導入の準備）です。5 視点（programmer、tester、architect、technical-writer、user-representative）で見ました。

## 総合評価

IT7 の持ち越しと専務の判断（Q19・Q20）は、画面・API・マニュアルに取り込まれています。同時送信の扱いは、PostgreSQL の挙動に沿っていて、30 回の競争テストで確かめています。一方で、**本番の SQL が `databaseId` の判定に頼っていたこと**、**新しい URL の役割別の権限テストが抜けていたこと**、**前週比の本文が古いままだったこと**が見つかり、クローズ前に直しました。導入の準備（50-1）は、年末の件数と訓練の環境の前提が甘く、直しました。

## 対応した指摘（クローズ前）

| # | 指摘 | 指摘元 | 対応 |
| :--- | :--- | :--- | :--- |
| 1 | 本番の SQL が `databaseId="postgresql"` 付きで、製品名を判定できないと文が無くなる | programmer、architect | PostgreSQL の文を既定にし、H2 だけ `databaseId="h2"` で上書きした。部品の末尾が WHERE 句であることをコメントで残した |
| 2 | 追記の判定が READ COMMITTED に暗黙に頼る | programmer、architect | `@Transactional(isolation = READ_COMMITTED)` と理由のコメントを足した |
| 3 | `追記済み` が追記要求 ID だけで判定し、別の提案の ID でも成功を返す | architect | 提案番号でも絞った |
| 4 | 新 URL `POST /retail-sales/backfill/customer-check` の役割別の権限テストがない | tester | 認可Test の一覧に足した（`POST /api/v1/retail-sales/backfill` と `GET /api/v1/sales/sale-details.csv` の漏れは、持ち越し） |
| 5 | 連番の競合（別々の追記要求の同時送信）の経路が未テスト | tester | PostgreSQL のテストを足した（成功数 1〜2、反応の数が成功数だけ増える、業務ルール違反以外の例外が出ない） |
| 6 | 画面が `'前期なし'` の文字列と比べている | programmer | `summary.comparable()` で分けた |
| 7 | 8.1 の表が、まだ「前期なし」と出る説明 | technical-writer、user-representative | 「前週比 なし（比べる期間の売上がありません）」に直した。付録 B Q5-3、ui_design 6.10 も合わせた |
| 8 | 付録 B の早見表に新しい文言がない、Q5-6 の「半月ずつ」が繁忙期に足りない | technical-writer、user-representative | 早見表に足し、「週ごと（年末は日ごと）」にした |
| 9 | 9 章の「入力した日時の日に計上」が誤読されやすい、氏名の位置、間違えたときの扱い、8 行超の 2 回目 | technical-writer、user-representative | 「控えの日時の日」に直し、注意を足した |
| 10 | 運用要件 6.4 が IT5 のまま（顧客番号の欄なし） | technical-writer | 直した。控えは番号を印刷した複写式にすることも書いた |
| 11 | 50-1 の件数の見積もりが楽観的（年末、通常の月でもぎりぎり）、訓練の環境と片付けが未定 | technical-writer、user-representative | 年末の行を足し、結論を直した。訓練の環境を Q22、上限の扱いを Q21 とした。現金の締め・8 行超・Excel の見た目の確認を足した |
| 12 | `databaseId` での書き分けと、`shared` の窓口の使い手が増えたことが ADR にない | architect | ADR-010、ADR-015 に追記した（基準・出口・氏名は表示のみ） |

## 許容または持ち越し

| # | 指摘 | 指摘元 | 方針 |
| :--- | :--- | :--- | :--- |
| A | 氏名の照会が監査に残らない（個人情報の閲覧の追跡として弱い） | architect、programmer | **専務の判断（Q23）**。IT7 Q11・IT8 Q19 は「氏名を書かない」までを決めている。閲覧の事実だけ（氏名なし）を記録するかを聞く。推奨は「記録する」 |
| B | 「顧客を確かめる」を押し忘れても記録できる。別の会員に結びつく誤りが後で見つけにくい | user-representative | マニュアルに取消と入れ直しを書いた（対応済み）。完了メッセージに氏名を添える案は、Q23 と合わせて聞く |
| C | `'紙の控え'` が SQL に直書き（保存側は定数）。引数が 5 つになるため、期間の record にまとめる必要がある | programmer、architect | 次の IT。重複は 2 か所 |
| D | `ratio` の画面への依存（表示の文字列がドメインに 2 か所） | programmer | 画面は `comparable` に直した。ドメインの `前期比` の表示は、次の IT |
| E | `顧客の氏名の照会` の使い手を presentation に限る ArchUnit の規則 | architect | IT9 の候補（ADR-015 に記録） |
| F | 同時送信の競合経路を決定的に確かめる（`pg_stat_activity` で待ちを観測）、取消日時の境界の精度（マイクロ秒）、開始側の境界、後入力のテストの監査件数と出力の確認 | tester | 次の IT（現在の 30 回の競争は、保険として十分） |
| G | `customer-check` が数量に数字以外が入った状態で 400 になる | programmer | 次の IT。入力の途中で押すボタンなので、画面に戻す形にする |
| H | 上限を超えたときのお断りが JSON で出る | user-representative | 次の IT（売上の画面で普通の文として出す）。当面はマニュアルで案内する |
| I | 前年同月の比較、支払手段、ギフト・予約品は Phase 1 にない | user-representative | Phase 2 以降。導入の判断資料に「障害中の現金の締めはシステム外」と書く |
| J | マニュアルのキャプチャで、下に固定したナビが表に重なる。「顧客を確かめる」を押した後の画面がない | technical-writer | 次の IT |
| K | `認可Test` が停止した利用者を 2 件しか見ていない | tester | 次の IT |

## 判断が必要なこと（IT8 の承認に含める）

| # | 決めること | 推奨 | 決める人 |
| :--- | :--- | :--- | :--- |
| Q21 | 販売ごとの CSV の上限（10,000 行）を、そのままにするか | そのまま。年末は日ごと。繁忙期の前に、去年の件数で確かめる | 専務 |
| Q22 | 紙運用の模擬訓練を、本番で行うか、ステージングができてから行うか | ステージングができてから | 専務 |
| Q23 | 「顧客を確かめる」の照会を、氏名を書かずに監査に残すか。完了メッセージに氏名を添えるか | 残す。添える | 専務 |
