-- 取り込みの記録と、仕訳から取り込みへの参照（データモデル 5.6、US-13）。

CREATE TABLE "取込データ" (
    "ID" SERIAL PRIMARY KEY,
    "取込番号" VARCHAR(15) NOT NULL UNIQUE,
    "取込種別" "取込種別" NOT NULL,
    "ファイル名" VARCHAR(200) NOT NULL,
    "ファイルハッシュ" CHAR(64) NOT NULL,
    "二重取込防止キー" CHAR(64) UNIQUE,
    "取込日時" TIMESTAMP NOT NULL,
    "取込件数" INTEGER NOT NULL,
    "合計金額" DECIMAL(15,0) NOT NULL,
    "取込状態" "取込状態" NOT NULL,
    "取込者ID" INTEGER NOT NULL REFERENCES "利用者マスタ" ("利用者ID"),
    "取消日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK (("取込状態" = '取込済' AND "二重取込防止キー" IS NOT NULL AND "取消日時" IS NULL)
        OR ("取込状態" = '取消' AND "二重取込防止キー" IS NULL AND "取消日時" IS NOT NULL))
);
COMMENT ON TABLE "取込データ" IS 'CSV からの仕訳の取り込みの記録 [no-delete]';
COMMENT ON COLUMN "取込データ"."ID" IS '連番';
COMMENT ON COLUMN "取込データ"."取込番号" IS '「IM-年月-連番」';
COMMENT ON COLUMN "取込データ"."取込種別" IS '売上、給与';
COMMENT ON COLUMN "取込データ"."ファイル名" IS '取り込んだファイルの名前';
COMMENT ON COLUMN "取込データ"."ファイルハッシュ" IS '内容の SHA-256';
COMMENT ON COLUMN "取込データ"."二重取込防止キー" IS '取込済はハッシュと同じ値。取消は NULL';
COMMENT ON COLUMN "取込データ"."取込日時" IS '取り込んだ日時';
COMMENT ON COLUMN "取込データ"."取込件数" IS '作った下書きの仕訳の件数';
COMMENT ON COLUMN "取込データ"."合計金額" IS '作った下書きの借方の合計';
COMMENT ON COLUMN "取込データ"."取込状態" IS '取込済、取消';
COMMENT ON COLUMN "取込データ"."取込者ID" IS '取り込んだ利用者';
COMMENT ON COLUMN "取込データ"."取消日時" IS '取り消した日時';
COMMENT ON COLUMN "取込データ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "取込データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "取込データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "取込データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "取込データ"."更新者" IS '最終更新した利用者のログイン ID';

ALTER TABLE "仕訳" ADD COLUMN "取込ID" INTEGER REFERENCES "取込データ" ("ID");
ALTER TABLE "仕訳" ADD COLUMN "外部伝票番号" VARCHAR(30);
ALTER TABLE "仕訳" ADD CONSTRAINT "仕訳_取込の伝票" UNIQUE ("取込ID", "外部伝票番号");
COMMENT ON COLUMN "仕訳"."取込ID" IS '取り込みで作った下書きの、取り込みの記録';
COMMENT ON COLUMN "仕訳"."外部伝票番号" IS '取込ファイルの伝票番号';
