# Docs Update Log

## 2026-12-31
* **Update**: [Bolt 44-2](/development/bolt_44-1_plan.md)。仕訳データ取込の画面、一覧、取り消しを実装し、マニュアルと UI 設計の S-04 を合わせた（claude-code）
* **Update**: [Bolt 44-1](/development/bolt_44-1_plan.md)。CSV の検証と「取込」の下書きの作成、取り込みの記録の表を実装した。画面は Bolt 44-2（claude-code）
* **Update**: [Bolt 42-1](/development/bolt_42-1_plan.md)。財務諸表と科目別の残高の CSV 出力を実装した（claude-code）
* **Update**: [Bolt 41-1](/development/bolt_41-1_plan.md)。監査ログの照会と CSV 出力を実装し、US-27 に社長（照会のみ）を足した（claude-code）
* **Update**: 開発者が [監査ログの照会](/development/bolt_41-1_plan.md)、[CSV 出力](/development/bolt_42-1_plan.md)、[CSV 取込](/development/bolt_44-1_plan.md)の Bolt 計画を案 A で承認した（claude-code）
* **Update**: 開発者が [IT7 の Bolt 計画](/development/iteration_plan-7.md)と決めること 1〜5 の案 A を承認した（claude-code）
* **Creation**: [IT7 の Bolt 計画案](/development/iteration_plan-7.md)。開発者の承認前（claude-code）
* **Creation**: IT6 の[レビュー](/review/accounting_it6_review_20261231.md)、[ふりかえり](/development/retrospective-6.md)、[完了報告書](/development/iteration_report-6.md)（claude-code）
* **Creation**: [AWS 環境セットアップ手順書](/operation/aws_environment_setup.md)、[バックアップと復旧訓練の手順書](/operation/backup_restore_runbook.md)、[期首残高の移行の手順](/operation/opening_balance_migration.md)、[Bolt 37-1](/development/bolt_37-1_plan.md)・[37-2](/development/bolt_37-2_plan.md)・[38-1](/development/bolt_38-1_plan.md)。配備はしていない（claude-code）
* **Update**: [課題台帳](/design/open_issues.md) の OI-006、008〜010 を開発者の決定にした（claude-code）

## 2026-12-30
* **Creation**: [ユーザーマニュアル](/manual/index.md) と [Bolt 39-1](/development/bolt_39-1_plan.md)。画面は manualScreenshots で撮る（claude-code）
* **Update**: [Bolt 37-3](/development/bolt_37-3_plan.md)。性能とセキュリティの基準の確認、仕訳一覧の検索の改善（claude-code）
* **Update**: [Bolt 36-4](/development/bolt_36-4_plan.md)。締めと一覧の薄いテストを足す（claude-code）
* **Update**: [Bolt 36-3](/development/bolt_36-3_plan.md)。元帳と CSV の訂正の列、検索条件の保持（claude-code）
* **Update**: [Bolt 36-2](/development/bolt_36-2_plan.md)。次の操作の案内、財務諸表の初期の月、締めの履歴、訂正後の金額（claude-code）
* **Update**: [Bolt 36-1](/development/bolt_36-1_plan.md)。決算整理の区分を一覧などに出し、続けて入力するときに引き継ぐ（claude-code）
* **Update**: [Bolt 35-4](/development/bolt_35-4_plan.md)・[35-5](/development/bolt_35-5_plan.md)。締めた後の期首残高の訂正と、締めの承認の通知（claude-code）
* **Update**: [Bolt 35-1](/development/bolt_35-1_plan.md)〜[35-3](/development/bolt_35-3_plan.md)。IT6 の計画を開発者が承認し、翌年度の締めを断る、財務諸表の印刷を監査に残す（claude-code）
* **Creation**: [IT6 の Bolt 計画案](/development/iteration_plan-6.md)を追加した。開発者の承認前。GitHub Project の同期は行っていない（claude-code）
* **Creation**: [IT5 のレビュー](/review/accounting_it5_review_20261230.md)、[ふりかえり](/development/retrospective-5.md)、[完了報告書](/development/iteration_report-5.md)を追加した（claude-code）
* **Update**: 設計文書の古い記述（訂正の記帳先、決算月の決算整理、通知、ロック、繰越）を実装に合わせた（claude-code）
* **Update**: [Bolt 34-2](/development/bolt_34-2_plan.md)。IT4 から持ち越した画面の直し 3 件（claude-code）
* **Update**: [Bolt 34-1](/development/bolt_34-1_plan.md)。財務諸表の印刷用の表示（US-19・US-20）（claude-code）
* **Update**: [Bolt 33-2](/development/bolt_33-2_plan.md)。締めた月への記帳を断ることの通しの確認（claude-code）
* **Update**: [Bolt 32-2](/development/bolt_32-2_plan.md)。締めの通知の印（US-17・US-18）（claude-code）
* **Update**: [Bolt 33-1](/development/bolt_33-1_plan.md)。締めの承認・差し戻し、訂正・決算整理の一覧、月次残高の確定（US-18）（claude-code）
* **Update**: [Bolt 32-1](/development/bolt_32-1_plan.md)。締めの申請・取り下げと、会計期間の履歴の表（US-17）（claude-code）
* **Update**: [Bolt 31-4](/development/bolt_31-4_plan.md)。与件の令和 4 年度の財務諸表を受け入れシナリオで再現した（claude-code）
* **Update**: [Bolt 31-3](/development/bolt_31-3_plan.md)。損益計算書と、月次・累計の切り替え（US-20）（claude-code）
* **Update**: [Bolt 31-2](/development/bolt_31-2_plan.md)。貸借対照表の画面（US-19）（claude-code）
* **Update**: [Bolt 31-1](/development/bolt_31-1_plan.md)。流動と固定の見出しを移行で足した。[データモデル](/design/data-model.md) 4.1.2 に追記した（claude-code）
* **Update**: [Bolt 30-1](/development/bolt_30-1_plan.md)。決算整理仕訳の入力（US-16）。[UI 設計](/design/ui_design.md) 6.1.2 に仕訳一覧の入口を足した（claude-code）
* **Update**: [Bolt 29-3](/development/bolt_29-3_plan.md)。決算仕訳フラグを残高に届けた（IT4 のレビュー H13）（claude-code）
* **Update**: [Bolt 29-2](/development/bolt_29-2_plan.md)。下書きの保存中に会計期間の行をロックする。設計のロックの方式と順序を改めた（claude-code）

## 2026-12-29
* **Update**: IT5 の Bolt 計画を開発者が承認した。[Bolt 29-1](/development/bolt_29-1_plan.md) で失敗するテストを足した（claude-code）
* **Creation**: [IT5 の Bolt 計画案](/development/iteration_plan-5.md)を追加した。GitHub Project の同期は行っていない（claude-code）
* **Update**: 開発者の決定により、訂正の日付の決まりと US-06 の受入条件を改めた（[Bolt 28-1](/development/bolt_28-1_plan.md)）。[ADR-002](/adr/002-correct-confirmed-journals-by-reversal.md) と設計を更新（claude-code）
* **Creation**: IT4 のクローズとして、[レビュー](/review/accounting_it4_review_20261229.md)・[ふりかえり](/development/retrospective-4.md)・[完了報告書](/development/iteration_report-4.md)を作成し、[リリース計画](/development/release_plan.md)に実績を反映した（claude-code）
* **Update**: [Bolt 26-2](/development/bolt_26-2_plan.md) の承認と結果を記録し、[UI 設計](/design/ui_design.md) の期首残高の決まりを直した（claude-code）
* **Update**: [Bolt 26-1](/development/bolt_26-1_plan.md) の承認と結果を記録（claude-code）

## 2026-12-28
* **Creation**: [Bolt 26-1](/development/bolt_26-1_plan.md)・[26-2](/development/bolt_26-2_plan.md) のステップ計画を作成し、承認を待つ（claude-code）
* **Update**: [Bolt 25-2](/development/bolt_25-2_plan.md) の結果を記録し、[UI 設計](/design/ui_design.md)に実装との差を追記（claude-code）
* **Update**: [Bolt 25-1](/development/bolt_25-1_plan.md) の結果を記録し、[データモデル](/design/data-model.md)に赤伝の作り方を追記（claude-code）
* **Update**: [Bolt 24-3](/development/bolt_24-3_plan.md) の結果を記録し、[UI 設計](/design/ui_design.md)と[データモデル](/design/data-model.md)を更新（claude-code）
* **Update**: [Bolt 27-1](/development/bolt_27-1_plan.md) の結果を記録し、[UI 設計](/design/ui_design.md)に CSV の形式を追記（claude-code）
* **Update**: [Bolt 22-1](/development/bolt_22-1_plan.md) の結果を記録し、[データモデル](/design/data-model.md)と [UI 設計](/design/ui_design.md)を更新。Bolt 27-1・24-3・25-1・25-2 の承認を記録（claude-code）

## 2026-12-27
* **Creation**: [Bolt 24-3](/development/bolt_24-3_plan.md)・[25-1](/development/bolt_25-1_plan.md)・[25-2](/development/bolt_25-2_plan.md) のステップ計画を作成し、承認を待つ（claude-code）
* **Update**: [Bolt 24-1](/development/bolt_24-1_plan.md) の結果を記録（claude-code）
* **Creation**: [Bolt 24-1 ステップ計画](/development/bolt_24-1_plan.md) を作成（claude-code）
* **Creation**: [Bolt 27-1 ステップ計画](/development/bolt_27-1_plan.md)（CSV 出力と監査の記録）を作成し、承認を待つ（claude-code）
* **Creation**: [Bolt 27-3](/development/bolt_27-3_plan.md) で元帳と試算表の印刷用の表示を足した（claude-code）
* **Update**: [Bolt 27-2](/development/bolt_27-2_plan.md) の結果を記録し、[UI 設計](/design/ui_design.md)を更新（claude-code）
* **Creation**: [Bolt 27-2 ステップ計画](/development/bolt_27-2_plan.md) を作成（claude-code）
* **Creation**: [Bolt 24-2](/development/bolt_24-2_plan.md) で仕訳の詳細の画面を足した（claude-code）
* **Creation**: [Bolt 23-1](/development/bolt_23-1_plan.md) で IT4 のデモ項目を受け入れシナリオ（`@wip`）にした（claude-code）
* **Update**: [Bolt 22-4](/development/bolt_22-4_plan.md) の結果を記録し、[UI 設計](/design/ui_design.md)を更新（claude-code）
* **Creation**: [Bolt 22-4 ステップ計画](/development/bolt_22-4_plan.md) を作成（claude-code）
* **Creation**: [Bolt 22-2](/development/bolt_22-2_plan.md)・[Bolt 22-3](/development/bolt_22-3_plan.md) の計画と結果を記録し、[UI 設計](/design/ui_design.md)を更新（claude-code）
* **Creation**: [Bolt 22-1 ステップ計画](/development/bolt_22-1_plan.md) の案を作成（claude-code）
* **Update**: [IT4 の Bolt 計画](/development/iteration_plan-4.md)の承認を記録（claude-code）
* **Creation**: [IT4 の Bolt 計画の案](/development/iteration_plan-4.md)を作成（claude-code）
* **Creation**: IT3 の[レビュー](/review/accounting_it3_review_20261227.md)、[ふりかえり](/development/retrospective-3.md)、[完了報告書](/development/iteration_report-3.md)を作成し、IT3 の完了条件とリリース計画の進捗、データモデルの変更ログと UI 設計の記述を更新（claude-code）
* **Update**: [Bolt 21-2](/development/bolt_21-2_plan.md) の結果を記録（claude-code）
* **Update**: [Bolt 21-1](/development/bolt_21-1_plan.md) の承認と結果を記録（claude-code）
* **Creation**: [Bolt 21-1 ステップ計画](/development/bolt_21-1_plan.md) と [Bolt 21-2 ステップ計画](/development/bolt_21-2_plan.md) の案を作成（claude-code）
* **Update**: [Bolt 20-3](/development/bolt_20-3_plan.md) の結果を記録（claude-code）
* **Creation**: [Bolt 20-2 ステップ計画](/development/bolt_20-2_plan.md) を作成し、結果を記録（claude-code）
* **Update**: [Bolt 20-1](/development/bolt_20-1_plan.md) の結果を記録し、[データモデル](/design/data-model.md) の監査操作に「削除」を追加（claude-code）
* **Update**: [Bolt 19-2](/development/bolt_19-2_plan.md) の結果を記録（claude-code）
* **Update**: [Bolt 19-1](/development/bolt_19-1_plan.md) の結果を記録（claude-code）
* **Update**: Bolt 19-1・19-2・20-1・20-3 のステップ計画の承認を記録（claude-code）
* **Creation**: [Bolt 19-1](/development/bolt_19-1_plan.md)・[Bolt 19-2](/development/bolt_19-2_plan.md)・[Bolt 20-1](/development/bolt_20-1_plan.md)・[Bolt 20-3](/development/bolt_20-3_plan.md) のステップ計画の案を作成（claude-code）
* **Update**: [Bolt 16-2](/development/bolt_16-2_plan.md)・[Bolt 17-2](/development/bolt_17-2_plan.md) の結果を記録（claude-code）
* **Creation**: [Bolt 16-2](/development/bolt_16-2_plan.md)・[Bolt 17-2](/development/bolt_17-2_plan.md) のステップ計画を作成（claude-code）
* **Update**: [Bolt 17-1](/development/bolt_17-1_plan.md) の結果と、H2 の登録番号の制約の修正を記録（claude-code）
* **Update**: [Bolt 16-1](/development/bolt_16-1_plan.md) の承認と結果を記録し、[データモデル](/design/data-model.md)の採番の記述を手入力のコードに合わせて更新（claude-code）
* **Update**: [Bolt 18-1](/development/bolt_18-1_plan.md) の結果を記録（claude-code）
* **Creation**: [Bolt 16-1](/development/bolt_16-1_plan.md)・[Bolt 17-1](/development/bolt_17-1_plan.md) のステップ計画の案を作成（claude-code）
* **Creation**: [Bolt 15-2](/development/bolt_15-2_plan.md) の計画と結果を記録（claude-code）
* **Update**: [Bolt 15-1](/development/bolt_15-1_plan.md) の結果を記録し、[ADR-012](/adr/012-explicit-audit-recording.md) の監査の漏れの検査の範囲を更新（claude-code）
* **Update**: [IT3 の Bolt 計画](/development/iteration_plan-3.md)の承認を記録し、US-24・UC-18 の案内の記述を仮のパスワードの手渡しに修正。[Bolt 15-1](/development/bolt_15-1_plan.md) のステップ計画を作成（claude-code）

## 2026-12-26
* **Creation**: IT2 の[ふりかえり](/development/retrospective-2.md)と[完了報告書](/development/iteration_report-2.md)、[IT3 の Bolt 計画の案](/development/iteration_plan-3.md)を作成し、IT2 の完了条件とリリース計画の進捗、最後の責任者の規則を更新（claude-code）
* **Creation**: [会計アプリ IT2 のコードレビュー](/review/accounting_it2_review_20261226.md)と [Bolt 14-1](/development/bolt_14-1_plan.md)・[Bolt 14-2](/development/bolt_14-2_plan.md) の計画の案を作成し、設計書と手順書の古い記述を直した（claude-code）
* **Creation**: [Bolt 11-2](/development/bolt_11-2_plan.md)・[Bolt 13-1](/development/bolt_13-1_plan.md)・[Bolt 13-2](/development/bolt_13-2_plan.md)・[Bolt 13-3](/development/bolt_13-3_plan.md) の計画と結果を記録し、[手順書](/operation/heroku_demo_setup.md)に照会だけの利用者を追記（claude-code）
* **Update**: [Bolt 12-1](/development/bolt_12-1_plan.md)・[Bolt 12-2](/development/bolt_12-2_plan.md)・[Bolt 12-3](/development/bolt_12-3_plan.md) の結果を記録（claude-code）
* **Creation**: [ADR-013](/adr/013-authorize-at-declared-entry-points.md) を作成し、[Bolt 10-1](/development/bolt_10-1_plan.md)・[Bolt 10-2](/development/bolt_10-2_plan.md)・[Bolt 11-1](/development/bolt_11-1_plan.md) の結果を記録。認可の置き場と、登録のない ID の失敗の残し方を設計書に反映。[Bolt 12-1](/development/bolt_12-1_plan.md)・[Bolt 12-2](/development/bolt_12-2_plan.md)・[Bolt 12-3](/development/bolt_12-3_plan.md) の計画の案を作成（claude-code）
* **Creation**: [ADR-012](/adr/012-explicit-audit-recording.md) を作成し、[Bolt 8-3](/development/bolt_8-3_plan.md)・[Bolt 9-1](/development/bolt_9-1_plan.md)・[Bolt 9-2](/development/bolt_9-2_plan.md) の結果を記録。税区分と監査の記録方式を設計書に反映し、[Bolt 10-1](/development/bolt_10-1_plan.md)・[Bolt 10-2](/development/bolt_10-2_plan.md)・[Bolt 11-1](/development/bolt_11-1_plan.md) の計画の案を作成（claude-code）
* **Creation**: [会計アプリ IT1 のコードレビュー](/review/accounting_it1_review_20261226.md)と、[Bolt 8-1](/development/bolt_8-1_plan.md)・[Bolt 8-2](/development/bolt_8-2_plan.md) の計画と結果、[Bolt 8-3](/development/bolt_8-3_plan.md)・[Bolt 9-1](/development/bolt_9-1_plan.md)・[Bolt 9-2](/development/bolt_9-2_plan.md) の計画の案を作成。[IT2 の計画](/development/iteration_plan-2.md)の承認を記録（claude-code）
* **Update**: Gradle の依存検証を導入し、更新の手順を[手順書](/operation/heroku_demo_setup.md)に追加（claude-code/claude-sonnet-5-5）
* **Creation**: [Bolt 7-1](/development/bolt_7-1_plan.md) を作成し、デモ環境の起動時に業務を再現した科目と仕訳を登録する機能と、[手順書](/operation/heroku_demo_setup.md)の説明を追加（claude-code/claude-sonnet-5-5）
* **Creation**: IT1 の[ふりかえり](/development/retrospective-1.md)と[完了報告書](/development/iteration_report-1.md)、[IT2 の Bolt 計画の案](/development/iteration_plan-2.md)を作成し、IT1 の完了条件とリリース計画の進捗を更新（claude-code）
* **Update**: [Bolt 7](/development/bolt_7_plan.md) の承認と結果を記録（claude-code/claude-opus-5-6）
* **Update**: [Bolt 6-3](/development/bolt_6-3_plan.md) の承認と結果を記録（claude-code/claude-opus-5-6）

## 2026-12-25
* **Creation**: [Bolt 6-2](/development/bolt_6-2_plan.md) の結果を記録し、[Bolt 6-3](/development/bolt_6-3_plan.md)・[Bolt 7](/development/bolt_7_plan.md) のステップ計画を作成（claude-code/claude-opus-5-6）
* **Update**: [Bolt 6-1](/development/bolt_6-1_plan.md) の結果を記録（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 5-3](/development/bolt_5-3_plan.md) の結果を記録し、[Bolt 6-1](/development/bolt_6-1_plan.md)・[Bolt 6-2](/development/bolt_6-2_plan.md) のステップ計画を作成（claude-code/claude-opus-5-6）
* **Update**: [Bolt 5-2](/development/bolt_5-2_plan.md) の結果を記録（claude-code/claude-opus-5-6）
* **Update**: デモ環境のログインの画面に `keiri` の初期パスワードを入力しておく決定を [ADR-011](/adr/011-heroku-demo-environment.md) と[手順書](/operation/heroku_demo_setup.md)に反映（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 4](/development/bolt_4_plan.md) の結果を記録し、[Bolt 5-2](/development/bolt_5-2_plan.md)・[Bolt 5-3](/development/bolt_5-3_plan.md) のステップ計画を作成（claude-code/claude-opus-5-6）
* **Creation**: [ADR-011](/adr/011-heroku-demo-environment.md) と [Heroku デモ環境セットアップ手順書](/operation/heroku_demo_setup.md)を作成（claude-code/claude-opus-5-6）
* **Update**: [Bolt 5-1](/development/bolt_5-1_plan.md) の結果を記録し、性質テストを JUnit で書くことを[テスト戦略](/design/test_strategy.md)と[技術スタック](/design/tech_stack.md)に反映。[トップページ](/index.md)に、JIG と SchemaSpy の生成ドキュメントへのリンクを追加（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 3-2](/development/bolt_3-2_plan.md) の結果を記録し、[Bolt 5-1](/development/bolt_5-1_plan.md)・[Bolt 4](/development/bolt_4_plan.md) のステップ計画を作成（claude-code/claude-opus-5-6）
* **Creation**: [ADR-010](/adr/010-jmolecules-role-annotations.md) を作成し、[Bolt 3-1](/development/bolt_3-1_plan.md) の結果を記録（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 3-1](/development/bolt_3-1_plan.md)・[Bolt 3-2](/development/bolt_3-2_plan.md) のステップ計画を作成（claude-code/claude-opus-5-6）
* **Update**: [Bolt 2-2](/development/bolt_2-2_plan.md) の結果と、[ADR-007](/adr/007-server-rendered-ui-with-journal-entry-island.md) の承認を記録（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 2-1](/development/bolt_2-1_plan.md) の結果を記録し、[Bolt 2-2 のステップ計画](/development/bolt_2-2_plan.md)を作成（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 2-1 のステップ計画](/development/bolt_2-1_plan.md)を作成（claude-code/claude-opus-5-6）
* **Update**: [Bolt 1-4](/development/bolt_1-4_plan.md) の結果を記録。ADR-004・005・006・009 と IT1 の計画を承認済みに変更。[データモデル設計](/design/data-model.md)の権限の一覧と勘定科目マスタの列を修正（claude-code/claude-opus-5-6）
* **Update**: [IT1 の計画](/development/iteration_plan-1.md)に、日程、対象範囲の設計、設計との整合性の確認を追加（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 1-3 のステップ計画](/development/bolt_1-3_plan.md)と結果、[Bolt 1-4 のステップ計画](/development/bolt_1-4_plan.md)を作成（claude-code/claude-opus-5-6）
* **Creation**: [Bolt 1-2 のステップ計画](/development/bolt_1-2_plan.md)と結果を作成。[データモデル設計](/design/data-model.md) 7.6 のマイグレーションの版番号の重複を修正（claude-code/claude-opus-5-6）
* **Creation**: Phase 1 の[リリース計画](/development/release_plan.md)と [IT1 の Bolt 計画](/development/iteration_plan-1.md)を作成（2026-12-25 に開発者が承認）（claude-code/claude-opus-5-6）
* **Creation**: [開発戦略](/development/development_strategy.md)（案）と [Bolt 1-1 のステップ計画](/development/bolt_1-1_plan.md)を、`case-1/take-1` と同じ構成で作成（claude-code/claude-opus-5-6）
* **Update**: Bolt 1-1 の結果を記録。[ドメインモデル設計](/design/domain-model.md)のコードの命名を日本語に、[技術スタック](/design/tech_stack.md)の性質テストを再検討に変更（claude-code/claude-opus-5-6）
* **Update**: 設計レビューの高指摘（H1〜H19）に沿って[設計ドキュメント](/design/index.md)と ADR-002・004・005・009 を修正し、[未決事項台帳](/design/open_issues.md)を作成（claude-code/claude-sonnet-5-5）
* **Creation**: 設計ドキュメントの[マルチパースペクティブレビュー](/review/design_review_20261225.md)を作成（5 視点。`status: draft`）（claude-code/claude-sonnet-5-5）
* **Creation**: D 社 会計システムの設計ドキュメント 10 件（[バックエンド](/design/architecture_backend.md)・[フロントエンド](/design/architecture_frontend.md)・[インフラ](/design/architecture_infrastructure.md)・[データモデル](/design/data-model.md)・[ドメインモデル](/design/domain-model.md)・[UI](/design/ui_design.md)・[テスト戦略](/design/test_strategy.md)・[非機能要件](/design/non_functional.md)・[運用要件](/design/operation.md)・[技術スタック](/design/tech_stack.md)）を case-1/take-1 と同じ構成で作成。データモデルは参照資料 第 3 部（財務会計編）に準拠。いずれも `status: draft`（claude-code/claude-sonnet-5-5）
* **Creation**: [ADR](/adr/index.md) 001〜009 を `proposed` で起票（claude-code/claude-sonnet-5-5）

## 2026-12-14
* **Creation**: [JIG 導入ガイド](/reference/JIG導入ガイド.md) と [SchemaSpy 導入ガイド](/reference/SchemaSpy導入ガイド.md) を作成し、[オブジェクト指向開発ガイド](/reference/オブジェクト指向開発ガイド.md)、リファレンス索引、MkDocs のナビゲーションに反映（claude-code/claude-sonnet-5-5）

## 2026-12-08
* **Creation**: [オブジェクト指向開発ガイド](/reference/オブジェクト指向開発ガイド.md) を作成。『現場で役立つシステム設計の原則』の読書メモをもとに、章ごとの原則・ガイドライン・コード例・PlantUML 図とレビュー用チェックリストをまとめ、[リファレンス索引](/reference/index.md) と MkDocs のナビゲーションに登録（claude-code/claude-opus-5-5）
* **Creation**: D 社 会計システムの [要件定義書](/requirements/requirements_definition.md)（RDRA 2.0。要求 18 件・BUC 15 件・UC 33 件・情報 23 件）・[ビジネスユースケース](/requirements/business_usecase.md)・[システムユースケース](/requirements/system_usecase.md)・[ユーザーストーリー](/requirements/user_story.md)（US-01〜41）を作成。いずれも `status: draft`（claude-code/claude-fable-5-2）
* **Creation**: D 社（基礎化粧品・サプリメントの企画・開発・販売）を題材に、[企業分析](/strategy/business_case.md)・[経営戦略](/strategy/business_strategy.md)（[BMC 図](/strategy/BMC.svg)）・[ビジネスアーキテクチャ](/strategy/business_architecture.md)・[インセプションデッキ](/strategy/inception-deck.md) を作成。財務会計と管理会計を一つながりにする会計システムの構築を対象とする。いずれも `status: draft`（claude-code/claude-fable-5-2）
* **Update**: [リファレンス索引](/reference/index.md) と MkDocs のナビゲーションに未登録だったガイドを追加（claude-code/claude-sonnet-5-5）

## 2026-12-01
* **Update**: [テンプレートの README](/template/README.md) と [アプリケーション開発環境セットアップ手順書](/template/アプリケーション開発環境セットアップ手順書.md) の Node.js の前提バージョンを 26 に更新（claude-code/claude-sonnet-5-5）

## 2026-11-28
* **Creation**: [関数型プログラミングガイド（TypeScript 編）](/reference/関数型プログラミングガイド_TypeScript編.md) を作成（claude-code/claude-sonnet-5-5）
* **Update**: TypeScript 編の追加に合わせて、[リファレンス索引](/reference/index.md) と MkDocs のナビゲーションに登録し、[Kotlin 編](/reference/関数型プログラミングガイド_Kotlin編.md)・[Rust 編](/reference/関数型プログラミングガイド_Rust編.md)・[Scala 編](/reference/関数型プログラミングガイド_Scala編.md) の参考資料にリンクを追加。TypeScript 編の参考資料にあった、存在しないファイルへのリンクを削除（claude-code/claude-sonnet-5-5）

## 2026-10-03
* **Update**: プロジェクト別 7 カテゴリ（requirements/design/development/operation/adr/journal/review）のカテゴリ索引を「プロジェクト一覧」表の形式に変更し、ドキュメント一覧は `apply-docs-structure` のテンプレートから作る `<category>/<project>/index.md` に移動。[ジャーナル](/journal/index.md) の索引を新規作成し、[ドキュメント構成ガイド](/reference/ドキュメント構成ガイド.md) の追加手順を更新（claude-code/claude-opus-5-5）
* **Update**: MkDocs のナビゲーションをプロジェクト単位で折りたためるように変更（`navigation.sections` を外し、add-project が nav にプロジェクトのグループを追加）。[ドキュメント構成ガイド](/reference/ドキュメント構成ガイド.md) に nav の規約を追記（claude-code/claude-opus-5-5）

## 2026-09-26
* **Creation**: [BDD導入ガイド](/reference/BDD導入ガイド.md) を作成（claude-code/claude-opus-5）

## 2026-09-12
* **Verification**: [AI-DLC用語集](/reference/AI-DLC用語集.md) を human:kakimomokuri が検証
* **Verification**: [コーディングとテストガイド_AI-DLC版](/reference/コーディングとテストガイド_AI-DLC版.md) を human:kakimomokuri が検証
* **Verification**: [ユースケース作成ガイド_AI-DLC版](/reference/ユースケース作成ガイド_AI-DLC版.md) を human:kakimomokuri が検証
* **Verification**: [リリース・イテレーション計画ガイド_AI-DLC版](/reference/リリース・イテレーション計画ガイド_AI-DLC版.md) を human:kakimomokuri が検証
* **Verification**: [開発ガイド_AI-DLC版](/reference/開発ガイド_AI-DLC版.md) を human:kakimomokuri が検証
* **Verification**: [AI-DLC導入ガイド](/reference/AI-DLC導入ガイド.md) を human:kakimomokuri が検証
* **Creation**: [AI-DLC 用語集](/reference/AI-DLC用語集.md) を新規作成。論文・参照実装・本プロジェクトの AI-DLC 版ガイドの用語を 6 区分で定義し、XP・Scrum との対応表と参照先を追加。`CLAUDE.md` の参照表にも登録。
* **Creation**: [開発ガイド（AI-DLC 版）](/reference/開発ガイド_AI-DLC版.md) を新規作成。XP 版の開発ライフサイクル（分析・開発・運用・構築・配置）を AI-DLC の 3 フェーズで読み替え、各活動で AI が生成し人が検証するものを定義。AI-DLC 版ガイド 4 本と XP 版ガイドの対応表を追加。あわせて `CLAUDE.md` に AI-DLC を採用する旨と守るべき 6 原則を明記し、ペルソナの参照先を開発ガイド（AI-DLC 版）に変更。
* **Creation**: [コーディングとテストガイド（AI-DLC 版）](/reference/コーディングとテストガイド_AI-DLC版.md) を新規作成。XP 版の章構成を保ちながら、TDD の三原則を AI に守らせる Bolt 開発フロー、承認ゲートの密度選択、AI 向けのアプローチ指示、ステップ計画、Red/Green/Refactor 各フェーズの人の検証観点、AI 生成コード固有の品質観点、ソース束縛レビュー、テスト戦略の水準、ガードレール化、quick-cement としての技術的負債、開発スキルの読み替え表を定義。
* **Creation**: [ユースケース作成ガイド（AI-DLC 版）](/reference/ユースケース作成ガイド_AI-DLC版.md) を新規作成。XP 版の章構成を保ちながら、Mob Elaboration によるユースケース作成手順、12 ステップの AI と人の分担、トレーサビリティ項目を加えたテンプレート、セマンティクス密度、AI 生成ユースケースの検証観点、ブラウンフィールドのリバースエンジニアリング、プロンプトパターン、分析スキルの読み替え表を定義。
* **Creation**: [リリース・イテレーション計画ガイド（AI-DLC 版）](/reference/リリース・イテレーション計画ガイド_AI-DLC版.md) を新規作成。XP 版の章構成を保ちながら、Intent → Unit → Bolt の計画階層、承認駆動の Bolt 計画、エントロピー評価による見積もり、完了 Unit 数・ゲート通過数・リードタイムによる進捗管理、リスク台帳、Bolt 終了報告テンプレート、計画スキルの読み替え表を定義。
* **Update**: [AI-DLC 導入ガイド](/reference/AI-DLC導入ガイド.md) を一次情報（Method Definition Paper・aidlc-workflows ユーザーガイド）で精査し拡充。10 の基本原則、成果物定義（Intent・Unit・Bolt・Domain/Logical Design・Deployment Unit）、Inception の 6 成果物、グリーンフィールド／ブラウンフィールド実践例、付録 A のプロンプトパターン、参照実装の 5 フェーズ 33 ステージ・スコープ・エージェント・承認ゲート・監査ログ、33 ステージと Skills の対応表を追加。
* **Creation**: [AI-DLC 導入ガイド](/reference/AI-DLC導入ガイド.md) を新規作成。AI-DLC の概要・コア原則・3 フェーズ・ベストプラクティスを整理し、XP と Skills 体系への対応表と段階的な導入ステップを定義。

## 2026-08-26
* **Verification**: [ドキュメント構成ガイド](/reference/ドキュメント構成ガイド.md) を human:kakimomokuri が検証
* **Update**: ドキュメント構成ガイドを更新。docs/review を共通からプロジェクト別カテゴリに変更（プロジェクト別は 7 カテゴリに）。
* **Creation**: ドキュメント構成ガイドを新規作成。単一企業・統合戦略・複数プロジェクトのコンセプトと apps/ との対応規約を定義。

## 2026-08-25
* **Update**: リンク切れ 53 件を修正。`grokking-concurrency` のサンプルコード参照をインラインコード表記に統一、`functional-desgin-ppp/elixir` の目次 6〜10 章を実際の章構成に合わせて書き直し、[Codex CLI MCP アプリケーション開発フロー](/reference/CodexCLIMCPアプリケーション開発フロー.md) の関連ドキュメントを実在ガイドに付け替え、未執筆の付録は「未作成」と明記。`template/まずこれを読もうリスト.md` の 10 件はコピー先基準のパスのため据え置き。
* **Migration**: `docs/` を OKF v0.2 の知識バンドルに移行。601 件のコンセプト（Article 552 件・Reference 31 件・Template 18 件）に `type`・`title`・`description`・`tags`・`generated` を付与し、ルート `index.md` に `okf_version: "0.2"` を宣言。本文は変更していない。Wiki.js 由来のフロントマターは OKF 形式に併合した。
