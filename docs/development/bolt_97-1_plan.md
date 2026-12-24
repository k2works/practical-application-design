---
type: Plan
title: "Bolt 97-1 計画 - 在庫照会の読み取りモデル（US-34）"
description: "温度帯・在庫区分・商品・保管場所・残日数で在庫を絞り込む読み取りモデルを、残数の式を 1 か所のまま、PostgreSQL で確かめて作る。"
tags: [plan, bolt, it25, inventory]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T14:25:03Z }
sources:
  - id: iteration-plan-25
    resource: /development/iteration_plan-25.md
    title: "IT25 Bolt 計画（US-34、決定 E7・E8）"
  - id: bolt-96-2-plan
    resource: /development/bolt_96-2_plan.md
    title: "Bolt 96-2 計画（残数の式の拡張）"
verified:
  - { by: human:k2works, at: 2026-12-24T23:22:34Z }
---

# Bolt 97-1 計画 - 在庫照会の読み取りモデル

IT25 の計画（タスク 3.1、3.2。細目 6-a、6-b、6-c、6-d の読み取り側）。表は足さない（決定 E7）。画面は Bolt 97-3。

## 設計の要点

- 残数の式は、`引当Mapper.xml` の 1 か所だけ（96-2 で、棚卸増・棚卸減・廃棄まで足した）。照会の SQL は、その式を `include` する。**照会の SQL に、残数の式を書き写さない**。照会と引当の候補が、同じ残数を返すことを、PostgreSQL で確かめる。
- 絞り込みは、ロットの列（温度帯・在庫区分・ロケーションコード・商品コード・期限）だけで足りる。商品マスタに触れない（表の持ち主の検査に通る）。商品名は、画面側（Bolt 97-3）で、商品の文脈から足す。
- 残日数の条件は「期限 ≦ 今日 + N 日」（期限切れも含む）。日付の計算は、Java で行って、SQL には日付を渡す。
- 並びは、期限、商品コード、ロット番号の順。残数が 0 のロットは出さない。

## ステップ

- [x] 1. 失敗するテスト：単体（絞り込みの値、残日数）、PostgreSQL（絞り込みの組み合わせ、残数 0 の除外、並び、残数の式の一致、1,000 ロット）
- [x] 2. ドメイン（`在庫の絞り込み`、`在庫の行`、`在庫の一覧`、`在庫照会リポジトリ`）
- [x] 3. データソース（`在庫照会Mapper`、XML、`在庫照会データソース`）
- [x] 4. `check`、`postgresTest`、`sonar-local:check`

## 結果

- 在庫照会は、表を足さない読み取り専用。在庫照会Mapper.xml は、残数の式を `引当Mapper.残数の式` から `include` する（式は 1 か所のまま）。
- PostgreSQL テスト 5 件（絞り込みなし・温度帯と区分・商品と残日数・引当の候補と同じ残数（棚卸の増減を含む）・1,000 ロット 1 秒未満）が緑。
- 在庫の絞り込みの値は、レコードの成分名とアクセサ（`Optional` を返す）が衝突するので、成分名に「の条件」を付けた。
- PMD の指摘（引数 5 個・暗黙の関数型インターフェース）は、検索条件のレコードと `@FunctionalInterface` で解消した。
