---
type: Plan
title: "Bolt 1-3-1 ステップ計画 - 不足数とロットの作成"
description: "製品ごとの不足数を示し、不足している受注明細からロットを作る画面と、更新の前後を自動で残す変更履歴を作る手順。承認の対象となる表の案を含む。"
tags: [development, bolt, ai-dlc, database, planning]
status: draft
sources:
  - id: iteration-plan-1
    resource: /development/iteration_plan-1.md
    title: "IT1 Bolt 計画 - ウォーキングスケルトン"
  - id: user-story
    resource: /requirements/user_story.md
    title: "ユーザーストーリー"
  - id: data-model
    resource: /design/data-model.md
    title: "データモデル設計"
  - id: domain-model
    resource: /design/domain-model.md
    title: "ドメインモデル設計"
generated: { by: claude-code/2.1.352, at: 2026-12-26T00:46:08Z }
---

# Bolt 1-3-1 ステップ計画 - 不足数とロットの作成

2026-12-26 に承認され、同じ日に実施しました。[結果](#結果2026-12-26-実施)を確認してください。

## ゴール

受注した製品の不足数が画面に出る。不足している受注明細を選んでロットを作ると、`LT-20270105-001` の形のロット番号と、プレス加工、組付、仕上の 3 工程が付き、不足数が 0 になる。

| 項目 | 内容 |
| :--- | :--- |
| 時間 | 1 枠（半日） |
| ゲート | 密（終わりに人が確認する） |
| 承認が必要な操作 | スキーマ、新規ファイル |

ライブラリは足しません。

## 範囲

US-13 の受入条件を、次のように分けます。

| 受入条件 | この Bolt | 後の Bolt |
| :--- | :--- | :--- |
| 不足分の一覧からロットを作成でき、ロット番号が採番される | 作る | — |
| 標準工程から、ロット工程（プレス、組付、仕上）が自動で作られる | 作る | — |
| 受注明細を複数のロットに分ける、複数の明細を 1 ロットにまとめる | 1 明細から 1 ロットだけ。対応数量は保存する | 8 |
| 受注明細に対応しない「見込」ロットを作る | — | 8 |
| 作成したロットは「計画」状態で、確定するまで生産指示に出ない | 「計画」で保存する | 確定は 1-3-2、生産指示は 1-4-1 |

次のものも含めません。

- 予定日、設備、段取順の入力と、設備のデータ（1-3-2）
- 在庫を差し引くこと（1-5）。在庫の表がまだないので、それまで未引当在庫は 0 として計算します。
- 標準工程の編集、設備と金型の登録画面（3）、納期の絞り込みと引当（7）

## スキーマ（承認の対象）

足す表は 8 つです。列は[データモデル設計](../design/data-model.md)のとおりです。設計にない点として、名前の空白、0 以下の数、自分自身を持越元にすることを断る制約と、製品や受注明細からロットを探す索引を足しました。

| 表 | 内容 | アプリケーションからの削除 |
| :--- | :--- | :--- |
| 場所マスタ、工程マスタ | 倉庫と製造の場所、4 つの工程 | できない |
| 設備マスタ、金型マスタ | この Bolt では空のまま | できない |
| 工程表 | 製品の標準工程 | できる（誤登録の訂正のため） |
| 作業指示データ | ロットの番号、製品、数量、状態 | できない |
| 作業指示明細データ | ロットの工程。予定日、設備、段取順は空で作る | できない |
| 作業指示受注対応データ | ロットが応える受注明細と数量 | できる（計画中の組み替えのため） |

使い捨ての PostgreSQL 18 で今の表に足し、ロットを作ると不足数がその分だけ減ることと、変更履歴が 1 件残ることを確かめました。次の 13 個は、どれも拒否されました。

- 数量 0 のロット、存在しない製品のロット、自分を持越元にしたロット
- 工順の重複、同じ設備、日、段取順の重複、標準工程の重複
- 同じ受注明細への二重の対応、対応数量 0
- アプリケーション用の利用者による、ロット、ロットの工程、工程の削除、変更履歴の書き換え、トリガーの停止

次の SQL では、全部の表に共通する作成と更新の 4 列と、列の説明を省いています。実装では、どちらも付けます。

### 工程と標準工程

```sql
-- 工程と標準工程。設備と金型の登録画面は Bolt 3 で足す。

CREATE TYPE "場所区分" AS ENUM ('倉庫', '製造', '検査', '出荷', '外注');
CREATE TYPE "工程区分" AS ENUM ('社内', '外注');

CREATE TABLE "場所マスタ" (
    "場所コード" VARCHAR(20) PRIMARY KEY,
    "場所名" VARCHAR(100) NOT NULL,
    "場所区分" "場所区分" NOT NULL,
    "親場所コード" VARCHAR(20),
    CONSTRAINT "FK_場所_親場所" FOREIGN KEY ("親場所コード") REFERENCES "場所マスタ" ("場所コード")
);
COMMENT ON TABLE "場所マスタ" IS '倉庫と製造の場所 [no-delete]';

CREATE TABLE "工程マスタ" (
    "工程コード" VARCHAR(20) PRIMARY KEY,
    "工程名" VARCHAR(100) NOT NULL,
    "工程区分" "工程区分" NOT NULL,
    "場所コード" VARCHAR(20) NOT NULL,
    "適用停止日" DATE,
    CONSTRAINT "FK_工程_場所" FOREIGN KEY ("場所コード") REFERENCES "場所マスタ" ("場所コード")
);
COMMENT ON TABLE "工程マスタ" IS '工程 [no-delete]';

CREATE TABLE "設備マスタ" (
    "設備コード" VARCHAR(20) PRIMARY KEY,
    "設備名" VARCHAR(100) NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "段取あり" BOOLEAN NOT NULL,
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    CONSTRAINT "FK_設備_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "CK_設備_設備名" CHECK (btrim("設備名") <> '')
);
COMMENT ON TABLE "設備マスタ" IS '工程に属する設備 [no-delete]';

CREATE TABLE "金型マスタ" (
    "金型コード" VARCHAR(20) PRIMARY KEY,
    "金型名" VARCHAR(100) NOT NULL,
    "製作日" DATE,
    "保管場所" VARCHAR(100),
    "適用停止日" DATE,
    CONSTRAINT "CK_金型_金型名" CHECK (btrim("金型名") <> '')
);
COMMENT ON TABLE "金型マスタ" IS 'プレス加工で使う金型 [no-delete]';

CREATE TABLE "工程表" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "工順" INTEGER NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "標準作業時間" DECIMAL(10,2),
    "段取時間" DECIMAL(10,2),
    "基準加工数" DECIMAL(15,2),
    "金型コード" VARCHAR(20),
    CONSTRAINT "UK_工程表_品目コード_工順" UNIQUE ("品目コード", "工順"),
    CONSTRAINT "UK_工程表_品目コード_工程コード" UNIQUE ("品目コード", "工程コード"),
    CONSTRAINT "FK_工程表_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_工程表_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "FK_工程表_金型" FOREIGN KEY ("金型コード") REFERENCES "金型マスタ" ("金型コード"),
    CONSTRAINT "CK_工程表_工順" CHECK ("工順" >= 1),
    CONSTRAINT "CK_工程表_標準作業時間" CHECK ("標準作業時間" >= 0),
    CONSTRAINT "CK_工程表_段取時間" CHECK ("段取時間" >= 0),
    CONSTRAINT "CK_工程表_基準加工数" CHECK ("基準加工数" > 0)
);
COMMENT ON TABLE "工程表" IS '製品の標準工程';
```

### 作業指示

```sql
-- 作業指示（生産ロット）。計画の版は Bolt 1-3-2 で足す。

CREATE TYPE "作業指示ステータス" AS ENUM ('計画', '指示済', '仕掛', '仕上完了', '処置待ち', '検査済', '取消');

CREATE TABLE "作業指示データ" (
    "ID" SERIAL PRIMARY KEY,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "作業指示日" DATE NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "作業指示数" DECIMAL(15,2) NOT NULL,
    "場所コード" VARCHAR(20) NOT NULL,
    "持越元作業指示番号" VARCHAR(20),
    "ステータス" "作業指示ステータス" DEFAULT '計画' NOT NULL,
    "備考" TEXT,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    CONSTRAINT "UK_作業指示_作業指示番号" UNIQUE ("作業指示番号"),
    CONSTRAINT "FK_作業指示_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_作業指示_場所" FOREIGN KEY ("場所コード") REFERENCES "場所マスタ" ("場所コード"),
    CONSTRAINT "FK_作業指示_持越元" FOREIGN KEY ("持越元作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "CK_作業指示_作業指示数" CHECK ("作業指示数" > 0),
    CONSTRAINT "CK_作業指示_持越元" CHECK ("持越元作業指示番号" <> "作業指示番号")
);
COMMENT ON TABLE "作業指示データ" IS '生産ロット [no-delete]';
CREATE INDEX "IDX_作業指示_品目コード" ON "作業指示データ" ("品目コード");

CREATE TABLE "作業指示明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "工順" INTEGER NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "設備コード" VARCHAR(20),
    "予定日" DATE,
    "段取順" INTEGER,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    CONSTRAINT "UK_作業指示明細_作業指示番号_工順" UNIQUE ("作業指示番号", "工順"),
    CONSTRAINT "UK_作業指示明細_設備コード_予定日_段取順" UNIQUE ("設備コード", "予定日", "段取順"),
    CONSTRAINT "FK_作業指示明細_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_作業指示明細_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "FK_作業指示明細_設備" FOREIGN KEY ("設備コード") REFERENCES "設備マスタ" ("設備コード"),
    CONSTRAINT "CK_作業指示明細_工順" CHECK ("工順" >= 1),
    CONSTRAINT "CK_作業指示明細_段取順" CHECK ("段取順" >= 1)
);
COMMENT ON TABLE "作業指示明細データ" IS '生産ロットの工程 [no-delete]';

CREATE TABLE "作業指示受注対応データ" (
    "ID" SERIAL PRIMARY KEY,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "受注明細ID" INTEGER NOT NULL,
    "対応数量" DECIMAL(15,2) NOT NULL,
    CONSTRAINT "UK_作業指示受注対応_作業指示番号_受注明細ID" UNIQUE ("作業指示番号", "受注明細ID"),
    CONSTRAINT "FK_作業指示受注対応_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_作業指示受注対応_受注明細" FOREIGN KEY ("受注明細ID") REFERENCES "受注明細データ" ("ID"),
    CONSTRAINT "CK_作業指示受注対応_対応数量" CHECK ("対応数量" > 0)
);
COMMENT ON TABLE "作業指示受注対応データ" IS '生産ロットが応える受注明細';
CREATE INDEX "IDX_作業指示受注対応_受注明細ID" ON "作業指示受注対応データ" ("受注明細ID");
```

### 変更履歴

更新を許す表に、変更の前後を残すトリガーを付けます。次は受注明細の例です。

```sql
-- 更新の前後の値を、同じトランザクションで変更履歴データに残す。引数は、その表の行を指す列。

CREATE FUNCTION "変更履歴を残す"() RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    old_row JSONB := to_jsonb(OLD) - 'パスワードハッシュ';
    new_row JSONB := to_jsonb(NEW) - 'パスワードハッシュ';
BEGIN
    INSERT INTO "変更履歴データ" (
        "テーブル名", "レコードID", "操作種別", "変更日時", "変更者", "変更前データ", "変更後データ", "作成者", "更新者")
    VALUES (
        TG_TABLE_NAME,
        (SELECT string_agg(new_row ->> k.name, '/' ORDER BY k.position)
           FROM unnest(TG_ARGV) WITH ORDINALITY AS k(name, position)),
        TG_OP, CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo', NEW."更新者", old_row, new_row, NEW."更新者", NEW."更新者");
    RETURN NULL;
END
$$;

CREATE TRIGGER "TR_受注明細_変更履歴" AFTER UPDATE ON "受注明細データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('受注番号', '受注行番号');
```

### 初期データ

```sql
-- 場所、工程、ロット番号の採番。

INSERT INTO "場所マスタ" ("場所コード", "場所名", "場所区分", "作成者", "更新者") VALUES
    ('WH-PRODUCT', '製品倉庫', '倉庫', 'system', 'system'),
    ('MF-PRESS', 'プレス加工場', '製造', 'system', 'system'),
    ('MF-FINISH', '製品仕上場', '製造', 'system', 'system'),
    ('MF-SHEET', '板金加工場', '製造', 'system', 'system'),
    ('INSPECTION', '検査場', '検査', 'system', 'system'),
    ('SHIPPING', '出荷場', '出荷', 'system', 'system');

INSERT INTO "工程マスタ" ("工程コード", "工程名", "工程区分", "場所コード", "作成者", "更新者") VALUES
    ('PRESS', 'プレス加工', '社内', 'MF-PRESS', 'system', 'system'),
    ('ASM', '製品部品組付', '社内', 'MF-FINISH', 'system', 'system'),
    ('FINISH', '製品仕上', '社内', 'MF-FINISH', 'system', 'system'),
    ('SHEET', '板金加工', '社内', 'MF-SHEET', 'system', 'system');

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('WORK_ORDER', '作業指示番号（ロット番号）', 'LT', 'DAILY', 3, 'system', 'system');
```

## 作り方（承認の対象）

| 項目 | 内容 |
| :--- | :--- |
| 画面 | `GET /order-balance`（製品ごとの受注残、計画中、不足数、最早納期と、不足している受注明細）、`POST /production-lots`（受注明細を 1 つ選んでロットを作る） |
| 作成の後 | 同じ画面に、ロット番号、数量、3 つの工程を示す |
| 遮断の一覧 | 上の 2 つを「ログインしていれば使える」に足す。ホームに「受注残・不足数」へのリンクを足す |
| 標準工程 | プレス加工製品を登録すると、プレス加工、組付、仕上の 3 行を自動で作る。板金加工製品には作らず、ロットも作れない |
| 不足数 | 受注残 − 未引当在庫 − 未完成ロットの対応数量。0 未満は 0 とする。計算はドメインで行う |
| 受注明細の状態 | ロットを作ると「受注済」から「計画済」に進む。判断は受注が持ち、`planning` が `sales` のドメインの操作を呼ぶ |
| 同時の操作 | 2 人が同じ明細からロットを作ると、後の人には「すでに計画されています」と示し、何も登録しない |
| 変更履歴 | 更新だけを自動で残す。対象は、更新を許す表のうち、最後の番号を持つだけの採番履歴データを除くもの。パスワードのハッシュは残さない |

変更履歴を付け忘れると黙って記録が抜けるので、対象のすべての表にトリガーがあることをテストで確かめます。

## ステップ

記号は `[ ]` 未着手、`[-]` 進行中、`[?]` 承認待ち、`[x]` 完了、`[S]` スキップです。

- [x] 1. 表
  - [x] 1.1 制約と権限のテストを書き、失敗を確認する
  - [x] 1.2 マイグレーションを足し、成功させる ※スキーマ
- [x] 2. 変更履歴
  - [x] 2.1 前後の値、取り消したときに残らないこと、ハッシュを残さないこと、付け忘れのテストを書き、失敗を確認する
  - [x] 2.2 トリガーを足す ※スキーマ
- [x] 3. 標準工程
  - [x] 3.1 製品の登録で標準工程ができるテストを書き、失敗を確認する
  - [x] 3.2 製品区分ごとの標準工程を作る
- [x] 4. 不足数とロット
  - [x] 4.1 不足数、ロットの作成、受注明細の状態、同時の作成のテストを書き、失敗を確認する
  - [x] 4.2 ドメイン、照会、保存を作る
- [x] 5. 画面
  - [x] 5.1 画面のテスト（不足の表示、作成、作成済みの明細、板金加工製品、未ログインの遮断）を書き、失敗を確認する
  - [x] 5.2 画面を作る
- [x] 6. 検査、CI、結果の記録、設計の修正

## 完了の判定

- [x] 100 個の受注の後、不足数が 100 になり、ロットを作ると 0 になる
- [x] ロットに番号と 3 つの工程が付き、状態が「計画」、受注明細が「計画済」になる
- [x] 同じ受注明細から、二重にロットを作れない
- [x] 受注明細の状態が変わると、変更の前後と操作した人が変更履歴に残る
- [x] アプリケーション用の DB 利用者は、ロットを削除できない
- [x] `check`、`e2eTest`、SonarQube、CI が成功する

## 結果（2026-12-26 実施）

| 確認 | 結果 |
| :--- | :--- |
| `./gradlew check` | 成功（286 件。うち 2 件は未完成のシナリオで、除いている） |
| `./gradlew e2eTest` | 成功（5 件） |
| 表と変更履歴のテスト | 表とトリガーを作る前は失敗し、作ると成功した |
| 不足数、ロット、画面のテスト | 成功。わざと壊すと失敗することを確かめた（計画中の数を引かない、受注明細を押さえない） |
| SonarQube | 指摘 1 件（書き方の改善）を直し、Bug、Vulnerability、Code Smell は 0 件。カバレッジは 99.5%、Quality Gate は合格 |
| CI | 4 つのジョブがすべて成功 |

**計画との違い**

- 3.1、4.1、5.1 は、テストより先に実装を書いた。失敗の確認の代わりに、実装の 2 か所をわざと壊し、テストが失敗することを確かめた。次の Bolt では、テストを先に書く順番に戻す。
- 同時にロットを作る最初のテストは、受注明細を押さえる処理を外しても成功し、二重の作成を見つけられなかった。2 人が必ず待ち合う形に直し、外すと失敗することを確かめた。
- 「ロットを作ると不足数が 0 になる」を、[受け入れシナリオ](../../apps/production-management/src/test/resources/features/不足分からロットを作る.feature)として足した。

## 判断してほしい点

| # | 内容 | 提案 | 理由 |
| :--- | :--- | :--- | :--- |
| 1 | 変更履歴の作り方 | データベースのトリガー。設計の「MyBatis のインターセプター」から変える | 更新の前の値を確実に取れ、どの経路の更新でも漏れない。インターセプターは、更新のたびに SQL を読み解いて前の値を取り直す必要がある。代わりに、処理の一部が DB に置かれる |
| 2 | 標準工程 | 製品の登録で、3 工程を自動で作る | 編集の画面は Bolt 3 で作る。それまで、どの製品でもロットを作れる |
| 3 | 工程の順番 | プレス加工、組付、仕上 | [前の読み合わせ](bolt_1-2-2_plan.md)のとおり |

## AI の仮定

| 仮定 | 違う場合の影響 |
| :--- | :--- |
| ロット番号の日付は、ロットを作った日とする | 採番に渡す日を変える |
| 組付と仕上は、どちらも「製品仕上場」で行う | 工程マスタの初期データを変える |
| 新しく登録した行は変更履歴に残さない。行そのものに、作成した人と日時がある | トリガーの対象に登録を足す |
| 削除は、まだ使う機能がないので履歴の対象にしない。役割の変更（Bolt 2-2、2-3）で足す | この Bolt で、操作者を DB に渡す仕組みも作る |

## リスク

| リスク | 対策 |
| :--- | :--- |
| 最初の「更新」の処理なので、同時の操作の守り方が後の手本になる | 2 つの接続で同時にロットを作るテストを書く |
| 在庫を足す 1-5 で、不足数の計算が変わる | 計算を 1 か所に置き、在庫を引数で受ける形にする |
| 1 枠に収まらない | ステップ 1〜3 と 4〜6 で、1-3-1-1 と 1-3-1-2 に分ける |
