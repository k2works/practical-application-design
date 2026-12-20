---
type: Report
title: "IT21 ふりかえり"
description: "IT21（商品の CSV 一括登録、US-06）の Keep・Problem・Try と、次への引き継ぎ。"
tags: [retrospective, it21]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-19T12:47:19Z }
sources:
  - id: iteration-plan-21
    resource: /development/iteration_plan-21.md
    title: "IT21 Bolt 計画"
  - id: it21-review
    resource: /review/sales-management_it21_review_20261219.md
    title: "IT21 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-20T07:16:34Z }
---

# IT21 ふりかえり

## Keep

- 3 つの Bolt で、計画の文書を先に書き、失敗するテストを確かめてから実装した。
- 登録の規則と監査は、単品の登録を通して使い回した。表も外部ライブラリも足さなかった。
- ファイルの送信は E2E で実際のサーバーに対して確かめ、MockMvc では分からない大きさの上限の動きを見つけた。
- 画面の画像を目で確かめた。

## Problem

- 単品の登録の画面にある価格の説明を、取込画面に写していなかった。
- 画面の入力向けの検証の文を、そのままファイルの誤りの理由に使った。
- 大きさの上限を、受け付ける側の設定だけで扱えると考えていた。

## Try

| # | 改善 | いつ |
| :--- | :--- | :--- |
| T93 | 同じ値を別の入口から入れる機能は、元の画面の項目の説明と検証の文を並べて、足りないものを計画に書く | 入口を足す Bolt |
| T94 | 上限を決めたら、超える側は、実際のサーバーで大きく超える値まで確かめる | 上限のある Bolt |

T74（専務に確認用の一覧を渡す）と T75（IDE のネイティブ実行で案内のテストを確かめる）は、人の作業で、**まだ実施していない**。

## 次への引き継ぎ

- 専務に確かめる：価格の「1,200」の扱い、同じ名前の規格違い、区分と温度帯の組み合わせ、手元の表の価格の単位。
- 残りのストーリーは US-18（案内の送信。送信手段の決定が必要）と US-15（POS 取込。POS の導入の判断が必要）。
