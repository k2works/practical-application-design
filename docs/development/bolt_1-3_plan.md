---
type: Plan
title: "Bolt 1-3 ステップ計画 - CI と受け入れ・E2E テストの骨組み"
description: "Phase 0 の 3 番目の Bolt。GitHub Actions の CI と、日本語の Gherkin の受け入れテスト、Playwright の E2E の雛形を用意する手順と結果。"
tags: [plan, bolt, ci]
status: draft
generated: { by: claude-code/claude-opus-5-6, at: 2026-12-25T07:12:08Z }
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画"
  - id: test-strategy
    resource: /design/test_strategy.md
    title: "テスト戦略"
---

# Bolt 1-3 ステップ計画 - CI と受け入れ・E2E テストの骨組み

## ゴール

日本語の Gherkin のシナリオと Playwright の E2E が、手元では Java だけで動く。GitHub Actions で同じテストが実行され、失敗するシナリオは失敗として出る。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 半日以内 |
| 承認 | 2026-12-25 に開発者が承認（Cucumber・Playwright・CI の追加、`case-3/take-1` の push） |

**進め方の反省**：この計画は、着手前に書く決まりでしたが、実装と push の後に書きました。1-4 からは、計画を先に書いて承認を得ます。

## 範囲

| 含める | 含めない（担当） |
| :--- | :--- |
| Web と Actuator の starter（公開するのは稼働の確認だけ） | 画面、Thymeleaf、認証（2-2） |
| Cucumber、Playwright の雛形と、それぞれ 1 本の確認用のテスト | デモ項目のシナリオ（2-1） |
| CI（テスト、静的解析、`postgresTest`、E2E、設計ドキュメント、脆弱性の検査） | 配備、夜間の実行（変異テストなど。`main` に取り込むとき） |

## ステップ

- [x] 1. 依存の追加
- [x] 2. 受け入れテスト（ステップ定義が無い失敗を確認してから実装）
- [x] 3. E2E（PC 1280×800 の Chromium と、タブレット 1024×768 の WebKit）
- [x] 4. `.github/workflows/accounting-ci.yml` と、依存の自動更新（`.github/dependabot.yml`）
- [x] 5. push し、CI の全ジョブの成功を確かめる

## 結果（2026-12-25 実施）

| 確認 | 結果 |
| :--- | :--- |
| 手元の `check`、`postgresTest`、`e2eTest` | 成功。`check` 23 件、`postgresTest` 13 件、`e2eTest` 2 件 |
| ステップ定義の無いシナリオ | 手元の `test` が失敗する。`@wip` を付けると `test` からは除かれ、`acceptanceWip` で失敗する |
| 稼働の確認を公開しない設定 | E2E が 2 件とも失敗する |
| [CI の 1 回目](https://github.com/k2works/practical-application-design/actions/runs/51744736768) | 5 ジョブのうち 4 つが成功。「依存の脆弱性の検査」が失敗した |
| 脆弱性 | Spring Boot 4.2.0 が選ぶ Tomcat 11.0.27 の重大な脆弱性（GHSA-hjgg-fgrg-v37h）。`case-1/take-1` と同じく 11.0.29 に上げた |
| [CI の 2 回目](https://github.com/k2works/practical-application-design/actions/runs/51745503952) | 5 ジョブすべて成功 |

**確かめていないこと**

- 失敗するシナリオで CI が失敗することは、GitHub 上では確かめていません。CI は手元と同じ `check` を実行し、手元では失敗します。CI 上で確かめるには、確認用のブランチの push が必要です（先行案件はこの方法でした）。
- 依存の自動更新は、既定のブランチ `main` に取り込むまで動きません。
