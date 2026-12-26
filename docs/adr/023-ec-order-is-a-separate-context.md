---
type: ADR
title: "ADR-023: EC 注文は、新しいコンテキスト ecorder に置く"
description: "EC 注文の取込と EC 顧客の統合（US-36・37）の置き場を、product や sales ではなく新しいコンテキスト ecorder にする理由と、依存の向き、受信の方式（仮）を書く。承認済み。"
tags: [adr, architecture, context, ecorder]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-26T11:45:25Z }
sources:
  - id: iteration-plan-27
    resource: /development/iteration_plan-27.md
    title: "IT27 計画（決定 F1、F2）"
  - id: adr-003
    resource: /adr/003-own-brand-ec-with-internal-allocation.md
    title: "ADR-003 EC は自社ブランド EC とし、在庫引当は本システム側で行う"
  - id: adr-015
    resource: /adr/index.md
    title: "ADR-015（コンテキストの依存の向き）"
  - id: adr-022
    resource: /adr/022-product-planning-is-a-separate-context.md
    title: "ADR-022（新しいコンテキストを足す前例）"
verified:
  - { by: human:k2works, at: 2026-12-26T08:03:08Z }
---

# ADR-023: EC 注文は、新しいコンテキスト ecorder に置く

日付: 2026-12-26

## ステータス

承認済み（2026-12-26）。IT27 の終わりにまとめて承認した。実装は Bolt 106-1 から始めた。

## 文脈

IT27 で、EC の注文を取り込み（US-36）、EC 顧客を既存の顧客に統合する（US-37）。EC 注文は、外部の EC 基盤から来る。注文番号は EC が持つ。商品は EC の商品コードで来るので、対応表で本システムの商品に結ぶ。顧客は、メール・電話で既存の顧客と照合する。EC 基盤の製品は、まだ決まっていない（IT27 の計画 H19）。

依存の向きは、ADR-015 の表で決めたものだけを許している。

## 決定

**新しいコンテキスト `ecorder`（EC 注文）を作る。**

- 置く：EC 注文、明細、EC 顧客、EC 商品対応、名寄せ（顧客の統合）、受信の内容の検査。
- 依存の向き：`ecorder → customer`（電話番号の値、統合先の顧客）。商品コードと金額は `shared` の値を使うので、`product` には依存しない（商品が実在するかの確認が要るときは、`shared` の窓口で尋ねる）。外から `ecorder` へは依存させない。IT28 の引当（`ecorder → stock`）は、IT28 でこの ADR に追記する。
- 受信の方式（仮）：製品に依存しない共通の注文の形を、署名つきの HTTP で受ける。製品が決まったら、その製品の形を共通の形に変えるアダプターだけを足す（計画 F2）。この方式は、製品の決定で見直す。

## 検討した代替案

| 案 | 却下した理由 |
| :--- | :--- |
| `product` に置く | EC 注文が、顧客と商品の両方を知る必要があり、`product` が `customer` に依存して循環する |
| `sales` に置く | 売上は販路をまたぐ共通のモデル（ADR-016）として保つ。EC の受信の事情（署名・保留・名寄せ）を持ち込まない |
| `customer` に置く | 顧客のコンテキストが、注文と商品対応を持つことになり、責務が広がる |

## 影響

- ArchUnit の許可表に、`ecorder` の行を足す。
- 表の持ち主の検査（`表の持ち主Test`）に、EC 注文の表を `ecorder` のものとして足す（Bolt 106-2）。
- EC 基盤の製品が決まったら、受信の方式を追記する。

## 追記（IT28。引当・出荷への依存）

EC 注文の引当・出荷（US-38・39）のために、ecorder は、次の 2 つの窓口を通して、他のコンテキストに頼る。直接の依存は作らない（ADR-015 と同じ形で、窓口の口は shared に置き、受け口は持ち主のコンテキストが満たす）。

- **stock（引当）**：在庫の引当の窓口（不足数量・引き当てる・取り消す）。受け口は stock。引当の規則（先入先出・期限・ギフトセットの展開・再送の防止）は、IT24 のものをそのまま使い、呼び出し元を「EC 注文」と注文番号にして記録する
- **sales（売上の計上）**：出荷のときに、販路を EC にして売上を計上する窓口（Bolt 111-2 で、口の形を決めて足す）。売上は販路をまたぐ共通のモデル（ADR-016）のまま。購買履歴のために、EC の売上に顧客番号は書かず、名寄せをたどって読む（G5）

この追記は、承認（2026-12-26。別セッション経由）の依存の追加（ecorder → stock、sales）に当たる。

## 関連

- [IT27 計画](../development/iteration_plan-27.md)
- [ADR-003](003-own-brand-ec-with-internal-allocation.md)
- [ADR-022](022-product-planning-is-a-separate-context.md)
