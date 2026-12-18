---
type: Report
title: "IT18 完了報告書 - 使い始めの日の表示と返済"
description: "IT18（Bolt 75-1〜78-1）の達成状況、品質の指標、レビューの結果、計画との差、残っている課題。"
tags: [report, it18]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-18T11:43:28Z }
sources:
  - id: iteration-plan-18
    resource: /development/iteration_plan-18.md
    title: "IT18 Bolt 計画"
  - id: retrospective-18
    resource: /development/retrospective-18.md
    title: "IT18 ふりかえり"
  - id: it18-review
    resource: /review/sales-management_it18_review_20261218.md
    title: "IT18 コードレビュー"
verified:
  - { by: human:k2works, at: 2026-12-18T11:51:43Z }
---

# IT18 完了報告書 - 使い始めの日の表示と返済

## エグゼクティブサマリー

売上ダッシュボードの「期間に初めて購入」の説明に、売上の記録が始まった日が出るようになりました。顧客に紐づかない販売の行は表のすぐ下に移り、2 つの説明は短くなりました。「初めて」の問い合わせは、索引がない状態で大きく速くなりました。スキーマ・外部連携の変更はありません。

## 達成状況

| Bolt | 内容 | 状態 |
| :--- | :--- | :--- |
| 75-1 | 使い始めの日の表示 | 完了 |
| 76-1 | 「初めて」の SQL の比較と差し替え、稼働後に確かめる手順 | 完了 |
| 77-1 | テストと型の低の指摘 6 件 | 完了 |
| 78-1 | 未紐づけの位置、2 つの説明、12 月のキャプチャ | 完了 |
| レビュー対応 | テストの不足、開始日の不変条件、運用の手順 | 完了 |

## 計画との差

| # | 計画 | 結果 | 理由と行き先 |
| :--- | :--- | :--- | :--- |
| 1 | Bolt の計画の文書を着手の前に作る | 76-1 は後になった | 守れなかった（T84） |
| 2 | 「速い方にする（差が小さければ今のまま）」 | 外部結合に差し替えた | 索引がない状態で大きな差があった |
| 3 | IDE のネイティブ実行の結果を記録する（T75） | **未実施（人の作業）** | この環境では確かめられない |
| 4 | 画面 1 回分の表示時間 | 計画になく、測っていない | 次の IT |

完了条件のうち、IDE の実行の記録（T75）だけが未達です。

## 品質の指標

| 項目 | 結果 |
| :--- | :--- |
| ゲート（`check`・`e2eTest`・`postgresTest`・`manualCapture`・`guidedTour`） | 成功 |
| SonarQube の Quality Gate | PASS（新しいコードのカバレッジ 95.0%、新しい指摘 0） |
| CI（GitHub Actions） | 最後のコードの push（bbcb0d95）で、Sales Management CI の全ジョブと Deploy MkDocs が success |
| OKF | ERROR 0 / WARN 16（既存） |

## レビューの結果

[IT18 コードレビュー](../review/sales-management_it18_review_20261218.md)：高はなし。中と低を直し、4 件を持ち越し、画面の文の提案 5 件（P1〜P5）を人の判断に残しました。

## 課題と残作業

- 専務の判断：Q21〜Q47（未回答）。
- 開発者の判断：P1〜P5。
- 人の作業：確認用の一覧を専務に渡す（T74）、IDE での案内のテスト（T75）、実機の確認・訓練。
- スキーマ変更（承認の項目）：住所の列、バージョン列、枝番の CHECK 制約、「送った」印と日付、同意の種類（Q44）、売上データの索引（目安を超えたとき）。
