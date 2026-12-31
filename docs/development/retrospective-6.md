---
type: Retrospective
title: "IT6 ふりかえり"
description: "IT6（受け入れの準備と移行の準備）の KPT と、IT7 への引き継ぎ。"
tags: [retrospective, iteration]
status: draft
generated: { by: process:claude-code, at: 2026-12-30T09:00:00Z }
sources:
  - id: plan
    resource: /development/iteration_plan-6.md
    title: "IT6 の計画"
  - id: report
    resource: /development/iteration_report-6.md
    title: "IT6 完了報告書"
  - id: review
    resource: /review/accounting_it6_review_20261231.md
    title: "IT6 のコードレビュー"
---

# IT6 ふりかえり

2026-12-31 に、AI が作業の記録から起こした案です。チームでの確認はまだです。

## IT5 の Try の結果

| # | 行動 | 結果 |
| :--- | :--- | :--- |
| T17 | 「開いた後に変わった」場合のテストを同じ Bolt で書く | IT6 で足した確かめてから押す操作は、期首残高の訂正だけ。締め申請中の扱いは漏れがあった |
| T18 | 読み込んだ中身だけにある文字を待つ | 実施 |
| T19 | 設計を直すときは全文検索する | 一部。復旧の切り替えの方式が、設計と手順書で食い違った |

## Keep

- 配備しない範囲でも、手元の稽古で移行から復元まで通した。
- 性能を 75 万行で測り、基準を超えた検索を直した。
- 確認 SQL は、わざと壊したデータで失敗させて確かめた。

## Problem

- 手順書を、実行せず、帳票とも突き合わせずに書き、そのままでは止まる箇所が残った。
- 確認 SQL で期首残高を除いたまま、月初残高の突き合わせを忘れた。
- 「締めていない月」に締め申請中を含めるかが、コードの 1 か所で違った。
- ステージングがないので、復旧の目標時間を確かめられていない。

## Try

| # | 行動 | 担当 | 期限 | 期待する効果 |
| :--- | :--- | :--- | :--- | :--- |
| T20 | 検査で対象を除くときは、除いた分を別の検査で見る | AI | IT7 の各 Bolt | 検査の穴を作らない |
| T21 | 手順書は、書いた操作と帳票の列をコードで突き合わせてから出す | AI | IT7 の各 Bolt | 手順の途中で止まらない |
| T22 | 状態で分ける処理は、すべての状態を表にしてテストする | AI | IT7 の各 Bolt | 締め申請中の抜けをなくす |

## IT7 への引き継ぎ

- [IT6 のレビュー](../review/accounting_it6_review_20261231.md)の「IT7 に回すもの」。
- AWS への適用と復旧訓練（アカウント、ドメイン名、通知先が先）。
- Should の US-13、21、22、27。
