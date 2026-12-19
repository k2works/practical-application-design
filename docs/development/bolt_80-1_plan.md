---
type: Plan
title: "Bolt 80-1 ステップ計画 - 売上画面の表示時間の測定"
description: "IT19 の Bolt 80-1。5 年分の件数を入れた PostgreSQL にアプリをつなぎ、売上画面 1 回分の表示時間を測る。データを作る SQL を残す。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T00:56:39Z }
sources:
  - id: iteration-plan-19
    resource: /development/iteration_plan-19.md
    title: "IT19 Bolt 計画"
  - id: review-18
    resource: /review/sales-management_it18_review_20261218.md
    title: "IT18 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-19T01:51:17Z }
---

# Bolt 80-1 ステップ計画 - 表示時間の測定

## ゴール

5 年分の件数で、売上画面の 1 回分の表示が、性能の目標（NFR-P-06：3 秒以内）と運用の目安（1.5 秒）に収まるかを、作り直せる手順で確かめる。

## 測り方

- 使い捨ての PostgreSQL 18：`apps/sales-management/docker-compose.schemaspy.yml` の `postgres` と `flyway` を、別のプロジェクト名 `it19-bolt80` で使い、ポートだけを手元に公開する。終わったら、このプロジェクトだけを消す。
- アプリ：`bootJar` を、`SALES_DB_URL`・`SALES_DB_PASSWORD`（使い捨ての DB の値）と、その場で作ったパスワードで起動する。
- 画面：専務でログインし、次の 2 つを、1 回目を捨てて 5 回ずつ取り、中央値を書く（サーバーが HTML を返すまでの時間。ブラウザの描画は含まない）。
  - `/sales-dashboard?unit=month&date=2026-12-15`（1 か月。歳暮の月）
  - `/sales-dashboard?unit=range&from=2026-01-01&to=2026-12-31`（1 年）
- 件数：販売 37 万件（1 日 200 件で 5 年）と、余裕を見る 100 万件。顧客 5,000 人、商品 200、販売 1 件に明細 1 行、半分が顧客つき、2022〜2026 年。索引は今あるものだけ。

## 作り直す手順

PowerShell 7 で、`apps/sales-management` から実行します。`seed.sql` は、次の節の SQL を保存したものです。`ports.yml` は、手元にポートを公開する上書きで、中身は `services: { postgres: { ports: ["127.0.0.1:55480:5432"] } }` です。3 つの値は、どれも使い捨ての DB 専用です。

```powershell
$f = '-p','it19-bolt80','-f','docker-compose.schemaspy.yml','-f','ports.yml'
docker compose @f up -d --wait postgres
docker compose @f run --rm flyway
docker cp seed.sql it19-bolt80-postgres-1:/tmp/seed.sql
docker exec it19-bolt80-postgres-1 psql -U sales_owner -d sales -v ON_ERROR_STOP=1 -v sales=370000 -f /tmp/seed.sql
.\gradlew.bat bootJar
$env:SALES_DB_URL = 'jdbc:postgresql://127.0.0.1:55480/sales'
$env:SALES_DB_PASSWORD = 'sales_app'
$env:SALES_INITIAL_PASSWORDS_SENMU = '<その場で決めた専務のパスワード>'
$env:SERVER_SERVLET_SESSION_COOKIE_SECURE = 'false'
java -jar build/libs/sales-management-0.0.1-SNAPSHOT.jar
# 別の端末で。ログインの画面の _csrf を取り、POST /login（username=senmu）のあと、同じセッションで測る
$sw = [Diagnostics.Stopwatch]::StartNew(); Invoke-WebRequest "http://127.0.0.1:8080/sales-dashboard?unit=month&date=2026-12-15" -WebSession $s; $sw.ElapsedMilliseconds
# 終わったら、このプロジェクトだけを消す
docker compose @f down -v
```

## データを作る SQL（T87）

移行を済ませた空の DB に、所有者で流します。`:sales` は件数です（`psql -v sales=370000`）。氏名は見本です。

```sql
INSERT INTO "取引先マスタ" ("取引先コード", "取引先名", "取引先区分", "作成者", "更新者")
SELECT 'T' || lpad(n::text, 6, '0'), '見本 ' || n, '顧客', 'seed', 'seed' FROM generate_series(1, 5000) n;

INSERT INTO "顧客マスタ" ("取引先コード", "顧客枝番", "顧客区分", "顧客名", "会員番号", "作成者", "更新者")
SELECT 'T' || lpad(n::text, 6, '0'), '00', '最終消費者', '見本 ' || n, 'M' || n, 'seed', 'seed'
FROM generate_series(1, 5000) n;

INSERT INTO "商品マスタ" ("商品コード", "商品正式名", "商品名", "商品名カナ", "会計区分", "販売単位", "温度帯",
    "税区分", "税率区分", "商品分類コード", "在庫管理対象区分", "在庫引当区分", "作成者", "更新者")
SELECT 'B' || lpad(n::text, 4, '0'), '見本の商品 ' || n, '見本の商品 ' || n, 'ミホン', '製品', '個数売り', '冷蔵',
    '外税', '軽減税率', (ARRAY['BEEF', 'PORK', 'CHKN', 'PROC', 'DELI'])[1 + n % 5], FALSE, FALSE, 'seed', 'seed'
FROM generate_series(1, 200) n;

CREATE TEMP TABLE 種 AS
SELECT n::int AS n, DATE '2022-01-01' + (n % 1826)::int AS 日,
    CASE WHEN n % 2 = 0 THEN 'T' || lpad((1 + (n::bigint * 7919 / 2) % 5000)::text, 6, '0') END AS 顧客,
    'B' || lpad((1 + n % 200)::text, 4, '0') AS 商品
FROM generate_series(1, :sales) n;

INSERT INTO "店頭販売データ" ("ID", "店頭販売番号", "販売日", "販売日時", "担当者コード", "顧客コード", "顧客枝番",
    "販売金額", "消費税額", "販売合計", "確定要求ID", "作成者", "更新者")
SELECT n, 'P' || n, 日, 日 + TIME '10:00', 'EMP-002', 顧客, CASE WHEN 顧客 IS NOT NULL THEN '00' END,
    800, 64, 864, gen_random_uuid(), 'seed', 'seed' FROM 種;

INSERT INTO "店頭販売明細" ("ID", "店頭販売ID", "行番号", "商品コード", "商品名", "販売単位", "数量", "単位", "単価",
    "金額", "税区分", "消費税率", "消費税額", "作成者", "更新者")
SELECT n, n, 1, 商品, '見本の商品', '個数売り', 1, '個', 800, 800, '外税', 8, 64, 'seed', 'seed' FROM 種;

INSERT INTO "売上データ" ("ID", "売上番号", "売上日", "販路", "伝票区分", "店頭販売ID", "顧客コード", "顧客枝番",
    "担当者コード", "売上金額", "消費税額", "売上合計", "ステータス", "作成者", "更新者")
SELECT n, 'U' || n, 日, '直営小売', '通常', n, 顧客, CASE WHEN 顧客 IS NOT NULL THEN '00' END,
    'EMP-002', 800, 64, 864, '計上済', 'seed', 'seed' FROM 種;

INSERT INTO "売上明細" ("ID", "売上ID", "行番号", "店頭販売明細ID", "商品コード", "商品名", "売上数量", "単位", "単価",
    "金額", "税区分", "消費税率", "消費税額", "作成者", "更新者")
SELECT n, n, 1, n, 商品, '見本の商品', 1, '個', 800, 800, '外税', 8, 64, 'seed', 'seed' FROM 種;

ANALYZE;
```

ID を番号で入れるので、この DB には、あとからアプリで販売を登録しません（連番が進んでいない）。

## ステップ

- [x] 1. 計画を書く（本書。コンテナを起動する前）
- [x] 2. コンテナを起動し、37 万件を入れて測る
- [x] 3. 100 万件に作り直して測る
- [x] 4. `data-model.md` 9 章と運用の手順書に記録し、コンテナを消す
- [x] 5. 結果を記入してコミットする

## 結果

2026-12-19 に完了。条件は、AMD Ryzen 9 8945HS・メモリ 62 GB の開発機、Docker の PostgreSQL 18（設定は初期値）、アプリは同じ機械の jar。

| 販売の件数 | 画面 | 中央値 | 5 回の値（ミリ秒） |
| :--- | :--- | ---: | :--- |
| 370,000 | 1 か月（2026-12） | 0.57 秒 | 591、568、562、545、783 |
| 370,000 | 1 年（2026） | 0.58 秒 | 576、580、581、1567、622 |
| 1,000,000 | 1 か月（2026-12） | 1.30 秒 | 1323、1301、1519、1181、1179 |
| 1,000,000 | 1 年（2026） | 1.09 秒 | 1074、1064、1387、1248、1093 |

- 画面の売上の合計は、入れた件数どおりだった（例：2026-12 は 5,410,368 円）。
- NFR-P-06（3 秒以内）と目安（1.5 秒）に収まるので、索引は足さない。
- 100 万件の 1 か月は、1 回が 1.5 秒を超えた。件数が見込みを大きく超える場合は、手順書の確認で早めに気づく。
- 使い捨てのコンテナと中身は消した。

## この値で言えること、言えないこと

- 時間は、期間の長さではなく、`売上データ` の総行数でほぼ決まる（索引がないので全部を読む。37 万件から 100 万件で、ほぼ 2 倍）。100 万件では 1 回が 1.5 秒を超えたので、余裕は小さい。実行計画は、今回は取っていない。
- データは均一で、次の点が実際より軽い：1 販売に明細 1 行、赤伝・後入力がない、全部が直営小売、顧客ごとの件数がほぼ同じ、12 月の件数の山がない。卸売・EC が同じ表に入ると、総行数が増える。
- 開発機で、DB とアプリが同じ機械、1 人で使い、キャッシュが温まった状態の値。朝一番の表示や、同時に使う場合は測っていない。
