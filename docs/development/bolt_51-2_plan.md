---
type: Plan
title: "Bolt 51-2 ステップ計画 - ギフト送付先"
description: "IT9 の Bolt 51-2。ギフト送付先（宛名・住所・電話番号）を複数登録・編集・無効にでき、変更が監査に残る（US-10 の後半）。新しいテーブル（出荷先マスタ）を足す。"
tags: [plan, bolt]
status: stable
generated: { by: claude-code/claude-sonnet-5-5, at: 2026-12-16T23:11:14Z }
sources:
  - id: iteration-plan-9
    resource: /development/iteration_plan-9.md
    title: "IT9 Bolt 計画"
  - id: bolt-51-1
    resource: /development/bolt_51-1_plan.md
    title: "Bolt 51-1 ステップ計画"
verified:
  - { by: human:k2works, at: 2026-12-17T00:45:18Z }
---

# Bolt 51-2 ステップ計画 - ギフト送付先

## ゴール

店舗スタッフが、顧客ごとにギフト送付先（宛名・住所・電話番号）を複数登録し、直し、使わなくなったものを無効にできる。贈答のたびに送付先を聞き直さずに済む（US-10）。

| 項目 | 内容 |
| :--- | :--- |
| 確認 | **スキーマの変更（新規テーブル）のため承認ゲート**。IT9 の承認でまとめて受ける（goal の実行中）。Q24（上限 10 件）、Q25（無効にする）は推奨のとおり進める |
| テーブル | `出荷先マスタ`（設計は data-model.md の 5 章）。下の DDL。権限の印は `[no-delete]`（無効にするので消さない） |
| 設計 | `ギフト送付先`（宛名・住所・電話番号・有効）、`ギフト送付先の集まり`（有効な件数が 10 件までを守る）、`ギフト送付先リポジトリ`（ドメイン側の口）。進行役は `ギフト送付先の管理`（登録・直す・無効にする）と `ギフト送付先の照会` |
| 画面 | `/customers/{番号}/gifts`（一覧と追加の入力、各行に直す・無効にする）。詳細の画面から「ギフト送付先（n 件）」でたどる |
| URL | `GET /customers/{番号}/gifts`、`POST /customers/{番号}/gifts`、`POST /customers/{番号}/gifts/{出荷先番号}`、`POST /customers/{番号}/gifts/{出荷先番号}/disable`。すべて PRG。権限は `顧客` |
| 監査 | 表示は「閲覧」、登録・直す・無効は「登録」「更新」。対象は顧客マスタの顧客番号、備考は操作名と有効な件数だけ。宛名・住所・電話番号は書かない |
| 範囲外 | 郵便番号・住所 2（EC・卸売の IT で足す）、販売との結びつき、送付先の並べ替え |

## DDL（案。承認を受けて足す）

```sql
CREATE TABLE "出荷先マスタ" (
    "取引先コード" VARCHAR(10) NOT NULL,
    "顧客枝番" VARCHAR(2) NOT NULL,
    "出荷先番号" INTEGER NOT NULL,
    "出荷先名" VARCHAR(100) NOT NULL,
    "出荷先住所1" VARCHAR(200) NOT NULL,
    "出荷先電話番号" VARCHAR(20) NOT NULL,
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("取引先コード", "顧客枝番", "出荷先番号"),
    FOREIGN KEY ("取引先コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番")
);
COMMENT ON TABLE "出荷先マスタ" IS 'ギフト送付先。無効にするだけで消さない [no-delete]';
```

出荷先番号は、顧客ごとに 1 から数える（最大の番号 + 1）。同時に 2 件を足して番号が重なったときは、主キーの違反になり、画面に「もう一度押してください」と出す。

## ステップ

- [x] 1. テスト（赤）：ドメイン（宛名・住所の検査、有効な件数が 10 件で 11 件目を断る、無効は数えない）
- [x] 2. マイグレーションと権限の表（DatabasePermissionTest の一覧に足す）、リポジトリ、SQL
- [x] 3. テスト（赤）：登録・直す・無効にする・一覧（有効だけ）、監査に個人情報が残らない
- [x] 4. 進行役の実装
- [x] 5. テスト（赤）：画面（一覧・追加・直す・無効・404・10 件超えの案内）と権限（認可Test）
- [x] 6. 画面・テンプレート・詳細からの導線
- [x] 7. PostgreSQL のテスト（保存・番号の採番・件数の上限）
- [x] 8. ゲートと Sonar
- [x] 9. 設計書（data-model.md の出荷先マスタ・7.5 の印、domain-model.md、ui_design.md）、マニュアル（3.4）、付録 B の確認

## 結果

- `出荷先マスタ` を足した（`V20261222090000`）。権限の印は `[no-delete]`。`DatabasePermissionTest` の一覧と `表の持ち主Test` の対応表に足した。
- ドメイン：`ギフト送付先`、`宛名`、`住所`、`ギフト送付先の集まり`（有効 10 件まで。無効は数えない）、`ギフト送付先リポジトリ`。進行役：`ギフト送付先の管理`（足す・直す・無効にする）、`ギフト送付先の照会`。
- 画面：`/customers/{番号}/gifts`（一覧・足す・直す・無効にする、PRG。誤りは入力を残して同じ画面）。詳細に「ギフト送付先（n 件）」のリンク。URL 4 本を `画面の権限` と `認可Test` に足した（T37）。
- 監査：表示は「閲覧」、変更は「登録」「更新」。備考は操作名と有効な件数だけ（テストで個人情報が残らないことを確かめた）。
- MyBatis の構築子の対応は、プリミティブの record には `_int`・`_boolean` を使う（`java.lang.Integer` では合わない）。
- PMD（コレクションを返さない）、Checkstyle（120 桁）、Sonar（未使用の例外変数、ラムダの呼び出し 2 つ）に当たり直した（T34 の続き）。
- ゲートと Sonar の Quality Gate は PASS。設計書（data-model.md の出荷先マスタ・7.5、domain-model.md、ui_design.md）とマニュアル（3.3・3.4）を直した。送付先の画面のキャプチャは、53-1 で他の撮り直しと一緒に足す。
