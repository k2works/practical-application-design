-- 棚卸（US-33。IT25 Bolt 96-2）。棚卸・明細・確定は追記だけ。状態（実施中・確定）は、確定データの有無から導く。
-- 差異の調整は、入出庫履歴に「棚卸増」「棚卸減」「廃棄」で追記する（UPDATE しない）。

ALTER TABLE "入出庫履歴データ" DROP CONSTRAINT "入出庫履歴データ_移動区分の値";
ALTER TABLE "入出庫履歴データ" ADD CONSTRAINT "入出庫履歴データ_移動区分の値" CHECK (
    "移動区分" IN ('入荷入庫', '引当', '引当取消', '出庫', '製造使用', '製造入庫', '棚卸増', '棚卸減', '廃棄'));
COMMENT ON COLUMN "入出庫履歴データ"."移動区分" IS '入荷入庫、引当、引当取消、出庫、製造使用、製造入庫、棚卸増、棚卸減、廃棄';

CREATE TABLE "棚卸データ" (
    "ID" SERIAL PRIMARY KEY,
    "棚卸番号" VARCHAR(30) NOT NULL UNIQUE,
    "ロケーションコード" VARCHAR(20) NOT NULL REFERENCES "ロケーションマスタ" ("ロケーションコード"),
    "開始日" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "棚卸データ" IS '保管場所ごとの棚卸の開始。状態（実施中・確定）は、棚卸確定データの有無から導く [append-only]';
COMMENT ON COLUMN "棚卸データ"."ID" IS '連番';
COMMENT ON COLUMN "棚卸データ"."棚卸番号" IS '棚卸番号';
COMMENT ON COLUMN "棚卸データ"."ロケーションコード" IS '棚卸する保管場所';
COMMENT ON COLUMN "棚卸データ"."開始日" IS '棚卸を始めた日';
COMMENT ON COLUMN "棚卸データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "棚卸データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "棚卸データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "棚卸データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "棚卸確定データ" (
    "ID" SERIAL PRIMARY KEY,
    "棚卸ID" INTEGER NOT NULL UNIQUE REFERENCES "棚卸データ" ("ID"),
    "確定日" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "棚卸確定データ" IS '棚卸の確定。棚卸ごとに 1 件だけ（二重の確定を一意制約で止める） [append-only]';
COMMENT ON COLUMN "棚卸確定データ"."ID" IS '連番';
COMMENT ON COLUMN "棚卸確定データ"."棚卸ID" IS '確定した棚卸';
COMMENT ON COLUMN "棚卸確定データ"."確定日" IS '確定した日';
COMMENT ON COLUMN "棚卸確定データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "棚卸確定データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "棚卸確定データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "棚卸確定データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "棚卸明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "棚卸ID" INTEGER NOT NULL REFERENCES "棚卸データ" ("ID"),
    "在庫ロットID" INTEGER NOT NULL REFERENCES "在庫ロット" ("ID"),
    "帳簿数" INTEGER NOT NULL CHECK ("帳簿数" >= 1),
    "実数" INTEGER NOT NULL CHECK ("実数" >= 0),
    "差異理由" VARCHAR(10) CHECK ("差異理由" IN ('数え違い', '破損', '紛失', 'その他')),
    "備考" VARCHAR(200),
    "廃棄" BOOLEAN NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("棚卸ID", "在庫ロットID"),
    CONSTRAINT "棚卸明細データ_差異には理由" CHECK ("廃棄" OR "実数" = "帳簿数" OR "差異理由" IS NOT NULL),
    CONSTRAINT "棚卸明細データ_廃棄は実数0" CHECK (NOT "廃棄" OR "実数" = 0)
);
COMMENT ON TABLE "棚卸明細データ" IS '棚卸で確定したロットごとの帳簿数と実数、差異の理由 [append-only]';
COMMENT ON COLUMN "棚卸明細データ"."ID" IS '連番';
COMMENT ON COLUMN "棚卸明細データ"."棚卸ID" IS '棚卸';
COMMENT ON COLUMN "棚卸明細データ"."在庫ロットID" IS '数えたロット';
COMMENT ON COLUMN "棚卸明細データ"."帳簿数" IS '確定の時点の帳簿の残数';
COMMENT ON COLUMN "棚卸明細データ"."実数" IS '数えた数。廃棄は 0';
COMMENT ON COLUMN "棚卸明細データ"."差異理由" IS '数え違い、破損、紛失、その他。差異 0 と廃棄は空';
COMMENT ON COLUMN "棚卸明細データ"."備考" IS '理由が「その他」のときの説明（個人情報を入れない）';
COMMENT ON COLUMN "棚卸明細データ"."廃棄" IS '期限切れのロットを廃棄したか';
COMMENT ON COLUMN "棚卸明細データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "棚卸明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "棚卸明細データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "棚卸明細データ"."更新者" IS '最終更新した利用者のログイン ID';

ALTER TABLE "入出庫履歴データ" ADD COLUMN "棚卸ID" INTEGER REFERENCES "棚卸データ" ("ID");
COMMENT ON COLUMN "入出庫履歴データ"."棚卸ID" IS '棚卸増・棚卸減・廃棄の元の棚卸。それ以外は空';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('STOCKTAKE', '棚卸番号', 'ST', 'DAILY', 4, 'system', 'system');
