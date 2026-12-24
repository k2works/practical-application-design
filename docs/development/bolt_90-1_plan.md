---
type: Plan
title: "Bolt 90-1 ステップ計画 - 在庫のコンテキスト stock とドメイン"
description: "IT23 の Bolt 90-1。新しいコンテキスト stock を足し、受領の判定・ロット番号・期限・在庫ロット・入荷のドメインを作る。ArchitectureRules に stock→product を足す。"
tags: [plan, bolt, it23]
status: draft
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-24T05:03:09Z }
sources:
  - id: iteration-plan-23
    resource: /development/iteration_plan-23.md
    title: "イテレーション 23 計画"
  - id: adr-015
    resource: /adr/015-retail-owns-product-search-and-shared-customer-number.md
    title: "ADR-015 コンテキストの依存の向き"
---

# Bolt 90-1 ステップ計画

## 範囲

新しいコンテキスト `stock`（在庫）を足す（確認必須の構造変更。IT23 計画の D1 を、ユーザーが「推奨どおり」で承認した）。この Bolt はドメイン層だけで、表・保管庫・画面は 90-2 以降。

- 値：`ロット番号`、`期限`、`保管場所`、`入荷番号`。区分：`在庫区分`（原料だけ）、`受領区分`（受領・一部受領・不受領）
- ルール：`受領の判定`（D8：受領のときは期限が必須、今日より前の期限は受領にできない。受入数量が 0 なら不受領、入荷数量に満たなければ一部受領、超えたら拒否）
- 集約：`入荷`（受領のとき在庫ロットを作る。D7：在庫管理対象でない商品は入荷できない判定は応用層）、`在庫ロット`
- D9：数量は、店頭販売の個数と同じ `int`（個数売りは個、計量売りは g）。現場の数え方は職人に確認する（IT23 のオープン事項）
- `ArchitectureRules` の `CONTEXTS` に `stock` を足し、許す向きに `stock → product` を入れる。ADR-015 に追記する

## ステップ

- [x] 1. 失敗するテストを書く：受領の判定、ロット番号・期限の検証、入荷から在庫ロットを作る
- [x] 2. `stock.domain` を実装する（役割の注釈と DomainRing の宣言）
- [x] 3. `ArchitectureRules` に `stock` を足す。ADR-015 に追記する
- [x] 4. `check`（アーキテクチャのテストを含む）を流す
- [x] 5. 計画・ADR・index を更新し、OKF を適用する。コミットする

## 結果

2026-12-24。

- `stock.domain` を実装した：`在庫区分`、`受領区分`、`ロット番号`、`保管場所`、`入荷番号`、`期限`、`受領の判定`（Rule。`@Service`）、`在庫ロット`、`入荷`、`入荷の申込み`。入荷を受け付けるときの引数は、5 つを超えるので `入荷の申込み`（値）にまとめた（Checkstyle と PMD の指摘）。
- テスト：`入荷Test`（受領の判定、期限、入荷から在庫ロットを作る、理由の要否）。先にコンパイルエラーで赤を確認した。
- `ArchitectureRules`：`CONTEXTS` に `stock` を足し、許す向きに `stock → product` を入れた。ADR-015 に追記した。
- 実装中に分かったこと：レコードの成分名と型名が同じ（`受領区分`）ときは、静的ファクトリの中で型を名前で参照できない。完全修飾で参照する。テストの変数名が型名を隠すと `[static]` の警告が出る（`-Werror`）。
- `test`（H2）と Checkstyle・PMD・SpotBugs が成功した。表・保管庫は 90-2。
