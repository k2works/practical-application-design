-- 案内の下書き（US-18 の一部。IT11 Bolt 57-1）。持つのは、条件・件名・本文・除外した顧客の番号だけ。
-- 氏名・住所・電話番号は持たない（再開のたびに、抽出で読み直す）。破棄は、削除ではなく、破棄日時を入れる。

CREATE TABLE "案内下書き" (
    "案内下書きID" VARCHAR(36) NOT NULL,
    "商品分類コード" VARCHAR(10),
    "期間の向き" VARCHAR(10) NOT NULL,
    "期間の日数" INTEGER DEFAULT 0 NOT NULL,
    "ギフト実績" VARCHAR(10) NOT NULL,
    "来店回数の最小" INTEGER,
    "来店回数の最大" INTEGER,
    "件名" VARCHAR(100) NOT NULL,
    "本文" VARCHAR(2000) NOT NULL,
    "破棄日時" TIMESTAMP,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("案内下書きID"),
    CHECK ("期間の向き" IN ('問わない', '以内', '以上前')),
    CHECK ("ギフト実績" IN ('問わない', 'あり', 'なし')),
    CHECK ("期間の日数" >= 0)
);
COMMENT ON TABLE "案内下書き" IS '案内の下書き。破棄は破棄日時を入れるだけで、消さない [no-delete]';
COMMENT ON COLUMN "案内下書き"."案内下書きID" IS '下書きの番号（UUID）';
COMMENT ON COLUMN "案内下書き"."商品分類コード" IS '購入した商品分類。指定しないときは NULL';
COMMENT ON COLUMN "案内下書き"."期間の向き" IS '最後に買った時期の向き（問わない・以内・以上前）';
COMMENT ON COLUMN "案内下書き"."期間の日数" IS '最後に買った時期の日数。向きが「問わない」のときは 0';
COMMENT ON COLUMN "案内下書き"."ギフト実績" IS 'ギフトセットの購入（問わない・あり・なし）';
COMMENT ON COLUMN "案内下書き"."来店回数の最小" IS '来店回数の下限。指定しないときは NULL';
COMMENT ON COLUMN "案内下書き"."来店回数の最大" IS '来店回数の上限。指定しないときは NULL';
COMMENT ON COLUMN "案内下書き"."件名" IS '案内の件名';
COMMENT ON COLUMN "案内下書き"."本文" IS '案内の本文';
COMMENT ON COLUMN "案内下書き"."破棄日時" IS '破棄した日時。破棄していないときは NULL';
COMMENT ON COLUMN "案内下書き"."作成日時" IS '作成日時';
COMMENT ON COLUMN "案内下書き"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "案内下書き"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "案内下書き"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "案内下書き除外" (
    "案内下書きID" VARCHAR(36) NOT NULL,
    "顧客コード" VARCHAR(10) NOT NULL,
    "顧客枝番" VARCHAR(2) NOT NULL,
    PRIMARY KEY ("案内下書きID", "顧客コード", "顧客枝番"),
    FOREIGN KEY ("案内下書きID") REFERENCES "案内下書き" ("案内下書きID"),
    FOREIGN KEY ("顧客コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番")
);
COMMENT ON TABLE "案内下書き除外" IS '下書きで、案内の対象から外した顧客。顧客の番号だけを持つ';
COMMENT ON COLUMN "案内下書き除外"."案内下書きID" IS '下書きの番号';
COMMENT ON COLUMN "案内下書き除外"."顧客コード" IS '外した顧客の取引先コード';
COMMENT ON COLUMN "案内下書き除外"."顧客枝番" IS '外した顧客の枝番（最終消費者は 00）';
