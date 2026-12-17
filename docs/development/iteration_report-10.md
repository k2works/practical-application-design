---
type: Report
title: "IT10 完了報告書 - 案内対象の抽出"
description: "IT10（Bolt 54-1〜55-2）の達成状況、品質の指標、レビューの結果、残っている課題。"
tags: [report, it10]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-17T02:30:59Z }
sources:
  - id: iteration-plan-10
    resource: /development/iteration_plan-10.md
    title: "IT10 Bolt 計画"
  - id: retrospective-10
    resource: /development/retrospective-10.md
    title: "IT10 ふりかえり"
verified:
  - { by: human:k2works, at: 2026-12-17T03:02:12Z }
---

# IT10 完了報告書 - 案内対象の抽出

## エグゼクティブサマリー

US-17（案内対象の抽出）を実装しました。店舗スタッフが、購入した商品区分・最終購入日からの期間・ギフトセットの購入・来店回数で案内の対象を絞り、件数と氏名の一覧で確かめ、個別に除外できます。案内を希望しない顧客は出ません。あわせて IT9 のレビューの持ち越し（D・F・H・I・J・K、T44）を返しました。専務の回答前のため、確認事項（Q26〜Q29）は推奨の既定で実装しています。

## 達成状況

| Bolt | 内容 | 状態 |
| :--- | :--- | :--- |
| 54-1 | 案内抽出の核（条件、窓口 3 つ、SQL、ADR-017） | 完了 |
| 54-2 | 案内対象の抽出の画面（S-07）、監査、マニュアル 11 章、付録 B | 完了 |
| 55-1 | 持ち越しの返済（権限の網羅の逆方向、ArchUnit の型参照、ギフト送付先の判断の移動、監査テスト、ADR-015 追記） | 完了（J の一部と I の一部は持ち越し） |
| 55-2 | 設計書への反映（ドメインモデル・データモデル・UI 設計の注） | 完了 |

持ち越し：専務の確認（Q26〜Q29）、実機の確認・訓練（人の作業）、レビューの持ち越し A〜L。

## 品質の指標

| 項目 | 結果 |
| :--- | :--- |
| ゲート（`check`・`e2eTest`・`postgresTest`・`guidedTour`） | BUILD SUCCESSFUL（各 Bolt。レビュー後の修正は、画面のテストまで） |
| SonarQube の Quality Gate | PASS（未解決の指摘 0。各 Bolt の push 前） |
| OKF | ERROR 0 |
| CI（Sales Management CI） | 54-1・54-2・55-1 の push で成功。レビュー後の修正の push は、クローズ前に確かめる |

## レビューの結果

5 視点のレビューで、高優先度の指摘のうち、除外のテストの弱さと、画面の期間の文言のずれを直しました。ギフト条件のずれ、一覧の列、分類の展開の置き場所は、専務の回答と IT11 に持ち越しました。詳細は [IT10 コードレビュー](../review/sales-management_it10_review_20261217.md)。

## 課題と残作業

- 専務の確認：Q26（ギフト送付実績の意味）が最も影響が大きい。回答で、条件・実装・マニュアルが変わる。
- ユーザーマニュアルは、11 章を新設し、03 章と付録 B を更新した。UI の変更あり。キャプチャは `manualCapture` で再生成した（見本の氏名のみ）。
- 復旧訓練：ステージング環境（AWS）が未構築（IT9 から継続）。

## IT11 への引き継ぎ

[IT10 ふりかえり](retrospective-10.md)の Try（T46〜T50）と、レビューの持ち越し A〜L。
