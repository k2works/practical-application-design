-- 在庫の土台（US-30。IT23 Bolt 90-2）。入荷とロットと入出庫履歴は追記だけ。倉庫とロケーションは削除しない。
-- 数量と状態は、入出庫履歴から導く（データモデル 11 章）。区分の列は、文字列と CHECK 制約にする。

CREATE TABLE "倉庫マスタ" (
    "倉庫コード" VARCHAR(10) PRIMARY KEY,
    "倉庫名" VARCHAR(50) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "倉庫マスタ" IS '在庫を置く倉庫（工場、店頭） [no-delete]';
COMMENT ON COLUMN "倉庫マスタ"."倉庫コード" IS '倉庫コード';
COMMENT ON COLUMN "倉庫マスタ"."倉庫名" IS '名称';
COMMENT ON COLUMN "倉庫マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "倉庫マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "倉庫マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "倉庫マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "ロケーションマスタ" (
    "ロケーションコード" VARCHAR(20) PRIMARY KEY,
    "倉庫コード" VARCHAR(10) NOT NULL REFERENCES "倉庫マスタ" ("倉庫コード"),
    "保管場所区分" VARCHAR(20) NOT NULL CHECK ("保管場所区分" IN ('冷蔵庫', '冷凍庫', '店頭バックヤード')),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "ロケーションマスタ" IS '倉庫の中の保管場所 [no-delete]';
COMMENT ON COLUMN "ロケーションマスタ"."ロケーションコード" IS 'ロケーションコード';
COMMENT ON COLUMN "ロケーションマスタ"."倉庫コード" IS '置かれている倉庫';
COMMENT ON COLUMN "ロケーションマスタ"."保管場所区分" IS '冷蔵庫、冷凍庫、店頭バックヤード';
COMMENT ON COLUMN "ロケーションマスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "ロケーションマスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "ロケーションマスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "ロケーションマスタ"."更新者" IS '最終更新した利用者のログイン ID';

-- 初期の行。名前は職人に確認して、次の版で直す。
INSERT INTO "倉庫マスタ" ("倉庫コード", "倉庫名", "作成者", "更新者") VALUES
    ('FACTORY', '工場', 'system', 'system'),
    ('STORE', '店頭', 'system', 'system');
INSERT INTO "ロケーションマスタ" ("ロケーションコード", "倉庫コード", "保管場所区分", "作成者", "更新者") VALUES
    ('FACTORY-COLD', 'FACTORY', '冷蔵庫', 'system', 'system'),
    ('FACTORY-FREEZE', 'FACTORY', '冷凍庫', 'system', 'system'),
    ('STORE-BACK', 'STORE', '店頭バックヤード', 'system', 'system');

CREATE TABLE "入荷データ" (
    "ID" SERIAL PRIMARY KEY,
    "入荷番号" VARCHAR(20) NOT NULL UNIQUE,
    "仕入先コード" VARCHAR(10) NOT NULL REFERENCES "取引先マスタ" ("取引先コード"),
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "入荷日" DATE NOT NULL,
    "入荷数量" INTEGER NOT NULL CHECK ("入荷数量" >= 1),
    "受入数量" INTEGER NOT NULL CHECK ("受入数量" >= 0),
    "受領区分" VARCHAR(10) NOT NULL CHECK ("受領区分" IN ('受領', '一部受領', '不受領')),
    "期限" DATE,
    "理由" VARCHAR(200),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK ("受入数量" <= "入荷数量")
);
COMMENT ON TABLE "入荷データ" IS '仕入先からの入荷の記録 [append-only]';
COMMENT ON COLUMN "入荷データ"."ID" IS '連番';
COMMENT ON COLUMN "入荷データ"."入荷番号" IS '入荷番号';
COMMENT ON COLUMN "入荷データ"."仕入先コード" IS '仕入先';
COMMENT ON COLUMN "入荷データ"."商品コード" IS '入荷した商品';
COMMENT ON COLUMN "入荷データ"."入荷日" IS '入荷した日';
COMMENT ON COLUMN "入荷データ"."入荷数量" IS '届いた数量（個数売りは個、計量売りは g）';
COMMENT ON COLUMN "入荷データ"."受入数量" IS '受け入れた数量';
COMMENT ON COLUMN "入荷データ"."受領区分" IS '受領、一部受領、不受領';
COMMENT ON COLUMN "入荷データ"."期限" IS '受け入れた品の期限。不受領は空';
COMMENT ON COLUMN "入荷データ"."理由" IS '一部受領と不受領の理由';
COMMENT ON COLUMN "入荷データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "入荷データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "入荷データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "入荷データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "在庫ロット" (
    "ID" SERIAL PRIMARY KEY,
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "ロット番号" VARCHAR(30) NOT NULL,
    "入荷ID" INTEGER NOT NULL REFERENCES "入荷データ" ("ID"),
    "在庫区分" VARCHAR(10) NOT NULL CHECK ("在庫区分" IN ('原料')),
    "温度帯" "温度帯" NOT NULL,
    "ロケーションコード" VARCHAR(20) NOT NULL REFERENCES "ロケーションマスタ" ("ロケーションコード"),
    "期限" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("商品コード", "ロット番号"),
    UNIQUE ("入荷ID")
);
COMMENT ON TABLE "在庫ロット" IS '受け入れた品のロット。数量と状態は入出庫履歴から導く [append-only]';
COMMENT ON COLUMN "在庫ロット"."ID" IS '連番';
COMMENT ON COLUMN "在庫ロット"."商品コード" IS 'ロットの商品';
COMMENT ON COLUMN "在庫ロット"."ロット番号" IS 'ロット番号。商品ごとに一意';
COMMENT ON COLUMN "在庫ロット"."入荷ID" IS 'このロットを作った入荷';
COMMENT ON COLUMN "在庫ロット"."在庫区分" IS '原料（仕掛品・製品は製造で足す）';
COMMENT ON COLUMN "在庫ロット"."温度帯" IS '商品から引き継いだ温度帯';
COMMENT ON COLUMN "在庫ロット"."ロケーションコード" IS '保管場所';
COMMENT ON COLUMN "在庫ロット"."期限" IS '期限';
COMMENT ON COLUMN "在庫ロット"."作成日時" IS '作成日時';
COMMENT ON COLUMN "在庫ロット"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "在庫ロット"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "在庫ロット"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "入出庫履歴データ" (
    "履歴ID" SERIAL PRIMARY KEY,
    "在庫ロットID" INTEGER NOT NULL REFERENCES "在庫ロット" ("ID"),
    "移動区分" VARCHAR(10) NOT NULL CHECK ("移動区分" IN ('入荷入庫')),
    "移動数量" INTEGER NOT NULL CHECK ("移動数量" >= 1),
    "移動日時" TIMESTAMP NOT NULL,
    "伝票番号" VARCHAR(20) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "入出庫履歴データ" IS '在庫の動きの履歴。在庫の数量はここから導く [append-only]';
COMMENT ON COLUMN "入出庫履歴データ"."履歴ID" IS '連番';
COMMENT ON COLUMN "入出庫履歴データ"."在庫ロットID" IS '動いたロット';
COMMENT ON COLUMN "入出庫履歴データ"."移動区分" IS '入荷入庫（引当・出庫・棚卸は IT24 以降で足す）';
COMMENT ON COLUMN "入出庫履歴データ"."移動数量" IS '動いた数量';
COMMENT ON COLUMN "入出庫履歴データ"."移動日時" IS '動いた日時';
COMMENT ON COLUMN "入出庫履歴データ"."伝票番号" IS '動きの元の伝票（入荷番号）';
COMMENT ON COLUMN "入出庫履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "入出庫履歴データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "入出庫履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "入出庫履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('ARRIVAL', '入荷番号', 'AR', 'DAILY', 4, 'system', 'system'),
    ('LOT', 'ロット番号', 'LOT', 'DAILY', 3, 'system', 'system');
