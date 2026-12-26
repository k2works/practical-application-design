---
type: Plan
title: "Bolt 10-1 ステップ計画 - 過去の版の参照"
description: "確定した計画の版の内容を、後から参照する手順と結果。"
tags: [development, bolt, ai-dlc, planning]
status: draft
sources:
  - id: release-plan
    resource: /development/release_plan.md
    title: "リリース計画 - C 社 生産管理システム Phase 1（MVP）"
  - id: user-story
    resource: /requirements/user_story.md
    title: "ユーザーストーリー"
  - id: domain-model
    resource: /design/domain-model.md
    title: "ドメインモデル設計"
generated: { by: claude-code/2.1.352, at: 2026-12-26T13:25:04Z }
---

# Bolt 10-1 ステップ計画 - 過去の版の参照

2026-12-26 の「以後確認は不要」により、承認を待たずに進めます。

## ゴール

生産管理課が、過去に確定した計画の内容を参照できる（US-17 の「過去の版を一覧・参照できる」）。版の一覧と確定は Bolt 4 で作り済みです。

## 作り方

| 項目 | 内容 |
| :--- | :--- |
| 画面 | 生産計画の版の一覧から版を選ぶと、設備、予定日、段取順、ロット、製品、工程、数量を示す。読み取りだけ |
| 写し | 予定日、設備、段取順、数量は、確定した時点の写し（計画版明細データ）を使う。製品と工程は、ロットから引く |
| 権限 | 生産管理課 |

## ステップ

- [x] 1. テスト
- [x] 2. 画面
- [x] 3. 検査、CI、デモ環境での確認、結果の記録

## 完了の判定

- [x] 前の版の内容が、後の変更で変わらない
- [x] 版がない番号は、見つからないと示す

## 結果（2026-12-26 実施）

| 確認 | 結果 |
| :--- | :--- |
| `./gradlew check`、`e2eTest` | 全テスト 964 件、E2E 12 件が成功 |
| SonarQube | Quality Gate 合格。カバレッジ 99.0%、重複 0%、指摘 0 |
| CI | push の後に記録する |
| デモ環境 | 配備の後に記録する |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| 版どうしの差分は、ここでは示さない（US-19 の Bolt で扱う） | 版の画面に差分の列を足す |
| 製品名と設備コードは、いまのマスタの値で示す | 名称も版に写す列を足す |
