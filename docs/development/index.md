# 開発

開発フェーズのドキュメントです。リリース計画、イテレーション計画、ふりかえり、完了報告書を管理します。

## ドキュメント一覧

### リリース計画

| ドキュメント | 説明 |
|-------------|------|
| [リリース計画](release_plan.md) | Phase 1（MVP）の Unit 分解、日程、見直し点（案） |

### 開発戦略

| ドキュメント | 説明 |
|-------------|------|
| [開発戦略](development_strategy.md) | 局面ごとの TDD アプローチと受け入れの方針（案） |

### イテレーション計画

| イテレーション | 計画 | ふりかえり | 完了報告書 | 状態 |
|---------------|------|-----------|-----------|------|
| IT1 | [Bolt 計画](iteration_plan-1.md)、[Bolt 1-1](bolt_1-1_plan.md)、[Bolt 1-2](bolt_1-2_plan.md)、[Bolt 1-3](bolt_1-3_plan.md)、[Bolt 1-4](bolt_1-4_plan.md)、[Bolt 2-1](bolt_2-1_plan.md)、[Bolt 2-2](bolt_2-2_plan.md)、[Bolt 3-1](bolt_3-1_plan.md)、[Bolt 3-2](bolt_3-2_plan.md)、[Bolt 4-1](bolt_4-1_plan.md)、[Bolt 4-2](bolt_4-2_plan.md)、[Bolt 5](bolt_5_plan.md)、[Bolt 6-1](bolt_6-1_plan.md)、[Bolt 6-2](bolt_6-2_plan.md)、[Bolt 6-3](bolt_6-3_plan.md)、[Bolt 6-4](bolt_6-4_plan.md)、[Bolt 7-1](bolt_7-1_plan.md)、[Bolt 7-2](bolt_7-2_plan.md) | [ふりかえり](retrospective-1.md) | [完了報告書](iteration_report-1.md) | 完了 |
| IT2 | [Bolt 計画](iteration_plan-2.md)、[Bolt 13-1](bolt_13-1_plan.md)、[Bolt 13-2](bolt_13-2_plan.md)、[Bolt 14-1](bolt_14-1_plan.md)、[Bolt 14-2](bolt_14-2_plan.md)、[Bolt 15-1](bolt_15-1_plan.md)、[Bolt 16-1](bolt_16-1_plan.md)、[Bolt 16-2](bolt_16-2_plan.md)、[Bolt 17-1](bolt_17-1_plan.md)、[Bolt 17-2](bolt_17-2_plan.md)、[Bolt 18-1](bolt_18-1_plan.md)、[Bolt 19-1](bolt_19-1_plan.md)、[Bolt 21](bolt_21_plan.md) | [ふりかえり](retrospective-2.md) | [完了報告書](iteration_report-2.md) | クローズ |
| IT4 | [Bolt 計画（案）](iteration_plan-4.md) | — | — | 計画（案） |
| IT3 | [Bolt 計画](iteration_plan-3.md)、[Bolt 23-1](bolt_23-1_plan.md)、[Bolt 24-2](bolt_24-2_plan.md)、[Bolt 25-1](bolt_25-1_plan.md)、[Bolt 25-2](bolt_25-2_plan.md)、[Bolt 26-1](bolt_26-1_plan.md)、[Bolt 27-1](bolt_27-1_plan.md)、[Bolt 27-2](bolt_27-2_plan.md)、[Bolt 28-1](bolt_28-1_plan.md)、[Bolt 29-1](bolt_29-1_plan.md) | [ふりかえり](retrospective-3.md) | [完了報告書](iteration_report-3.md) | クローズ |

### 進捗サマリー

| イテレーション | 計画 SP | 実績 SP | 達成率 |
|---------------|---------|---------|--------|
| IT1 | 8 | 8（一部実装） | 100%（ストーリーの完了は 0 件） |
| IT2 | 25 | 10（受入条件をすべて満たしたストーリー） | 40% |
| **累計** | **33** | **18** | — |

### フェーズ進捗

| フェーズ | 内容 | SP | 完了 SP | 状態 |
|---------|------|-----|---------|------|

### リリース完了報告書

| リリース | 報告書 | 状態 |
|---------|--------|------|

## 補足

- 技術課題の Bolt：[Bolt 8（DDD アノテーション）](bolt_8_plan.md)、[Bolt 9（ガイドツアー）](bolt_9_plan.md)、[Bolt 10（認証のサイトシーイング）](bolt_10_plan.md)、[Bolt 11（アーキテクチャのアノテーション）](bolt_11_plan.md)、[Bolt 12（アーキテクチャのサイトシーイング）](bolt_12_plan.md)、[Bolt 20（デモ環境のログインの入力済み）](bolt_20_plan.md)、[Bolt 22（監査のサイトシーイング）](bolt_22_plan.md)
- 進捗は [GitHub Project](https://github.com/users/k2works/projects/43) と、リポジトリの Issue・Milestone（IT1〜IT5）でも追います。正はリリース計画です。
- リリース計画は案（`status: draft`）です。承認後にイテレーション計画を追加します。
- テンプレートは [template/リリース計画.md](../template/リリース計画.md)、[template/イテレーション計画.md](../template/イテレーション計画.md)、[template/イテレーション完了報告書.md](../template/イテレーション完了報告書.md)、[template/リリース完了報告書.md](../template/リリース完了報告書.md) を利用できます。
* [Bolt 23-2 ステップ計画 - 返済（今日を 1 回で求める、専用の DB、拒否の記録）](./bolt_23-2_plan.md) - IT3 の Bolt 23-2。IT2 のふりかえりの Try を価格と顧客の前に済ませる。拒否した要求を監査ログに残す形を決める。
* [Bolt 24-1 ステップ計画 - 価格のドメイン](./bolt_24-1_plan.md) - IT3 の Bolt 24-1。販路別販売条件に適用期間を持たせ、価格の追加の規則（前の価格を閉じる、重なりと過去の日付の拒否）を、ドメインだけで作る。
* [Bolt 24-2 ステップ計画 - 価格の保存・履歴・監査と、S-08 の単価の追加](./bolt_24-2_plan.md) - IT3 の Bolt 24-2。価格の追加を保存し、変更履歴と監査ログに残し、S-08 から単価を追加できるようにする。
* [Bolt 25-1 ステップ計画 - 商品の更新と販売終了のドメイン・保存](./bolt_25-1_plan.md) - IT3 の Bolt 25-1。商品の名称・読み・規格・原価・温度帯の更新と、販売終了日の設定を、ドメインと保存で作る。
* [Bolt 25-2 ステップ計画 - 商品の一覧・更新・販売終了の画面](./bolt_25-2_plan.md) - IT3 の Bolt 25-2。S-08 の商品を一覧し、更新し、販売終了にする画面を作る。
* [Bolt 26-1 ステップ計画 - 店頭の商品検索を retail へ移し、区分・名称・よく売れる順](./bolt_26-1_plan.md) - IT3 の Bolt 26-1。店頭の商品検索を retail に移し、区分の絞り込みとよく売れる順を足す。S-02 に区分のタップを足す。
* [Bolt 27-1 ステップ計画 - 顧客のドメイン・保存・採番、識別キー、同じ電話番号の候補、登録の監査](./bolt_27-1_plan.md) - IT3 の Bolt 27-1。顧客を登録できるようにする。ドメインの規則、保存、顧客番号の採番、重複の候補、監査まで。画面は 27-2。
* [Bolt 27-2 ステップ計画 - 顧客登録の画面（S-05）と顧客の候補の部品](./bolt_27-2_plan.md) - IT3 の Bolt 27-2。店舗スタッフが氏名と電話番号だけで顧客を登録する画面を作る。同じ電話番号の顧客は、候補として示す。
* [Bolt 28-1 ステップ計画 - 顧客の特定（S-04 検索）](./bolt_28-1_plan.md) - IT3 の Bolt 28-1。電話番号の下 4 桁・会員番号・氏名から来店客を探し、候補を氏名・会員番号・最終来店日つきで示す。デモ項目の顧客のシナリオを通す。
* [Bolt 29-1 ステップ計画 - 購買履歴の照会と、顧客の閲覧の監査（S-04 の詳細）](./bolt_29-1_plan.md) - IT3 の Bolt 29-1。顧客を選ぶと、基本情報と直近 10 件の購買履歴を出す。表示したことを監査に残し、店舗スタッフの役割だけが見られる。
* [Bolt 30-1 ステップ計画 - IT3 の残りの返済（N+1、登録の結果、文言、設計書、README）](./bolt_30-1_plan.md) - IT4 の Bolt 30-1。IT3 のレビューが残した指摘のうち、最終来店日の N+1、登録の結果の返し方、画面の文言、設計書の差、README、テストの不足を直す。
* [Bolt 30-2 ステップ計画 - IT4 のデモ項目のシナリオ](./bolt_30-2_plan.md) - IT4 の Bolt 30-2。計量売り 253 g、当日の取消、前日以前の取消の 3 つのシナリオを、実装の前に書いて、未実装の理由で失敗することを確かめる。
* [Bolt 30-3 ステップ計画 - 計量売りの販売（US-12）](./bolt_30-3_plan.md) - IT4 の Bolt 30-3。計量売り商品の重量（g）を入力すると、単価（100 g あたり）から金額が計算され、端数は商品ごとの丸め方で処理されて、確定できる。
* [Bolt 31-1 ステップ計画 - 販売への顧客の紐づけと支払手段（US-13、US-11）](./bolt_31-1_plan.md) - IT4 の Bolt 31-1。確定の入力に、顧客番号（任意）と支払手段（任意）を足す。紐づけた販売は顧客の購買履歴に出る。存在しない顧客は断る。匿名でも確定できる。
