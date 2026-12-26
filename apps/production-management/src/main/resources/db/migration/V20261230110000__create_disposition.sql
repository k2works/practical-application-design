-- 検査の不合格の処置。書き換えも削除もせず、追記だけにする。
CREATE TYPE "検査処置区分" AS ENUM ('手直し', '廃棄');

CREATE TABLE "検査処置データ" (
    "ID" SERIAL PRIMARY KEY,
    "工程検査番号" VARCHAR(20) NOT NULL,
    "処置区分" "検査処置区分" NOT NULL,
    "処置数量" DECIMAL(15,2) NOT NULL,
    "処置日時" TIMESTAMP NOT NULL,
    "理由" TEXT,
    "処置要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_検査処置データ_工程検査番号" UNIQUE ("工程検査番号"),
    CONSTRAINT "UK_検査処置データ_処置要求ID" UNIQUE ("処置要求ID"),
    CONSTRAINT "FK_検査処置_工程検査" FOREIGN KEY ("工程検査番号") REFERENCES "工程検査データ" ("工程検査番号"),
    CONSTRAINT "CK_検査処置_処置数量" CHECK ("処置数量" > 0)
);
COMMENT ON TABLE "検査処置データ" IS '不合格の後の、生産管理課の判断の記録 [append-only]';
COMMENT ON COLUMN "検査処置データ"."ID" IS '連番';
COMMENT ON COLUMN "検査処置データ"."工程検査番号" IS '不合格があった検査';
COMMENT ON COLUMN "検査処置データ"."処置区分" IS '手直しか廃棄';
COMMENT ON COLUMN "検査処置データ"."処置数量" IS '処置した数。その検査の不合格数の全量';
COMMENT ON COLUMN "検査処置データ"."処置日時" IS '処置を決めた日時';
COMMENT ON COLUMN "検査処置データ"."理由" IS '処置の理由';
COMMENT ON COLUMN "検査処置データ"."処置要求ID" IS '同じ登録を 2 度受け付けないための番号';
COMMENT ON COLUMN "検査処置データ"."作成日時" IS '行を作成した日時';
COMMENT ON COLUMN "検査処置データ"."作成者" IS '行を作成した利用者';
COMMENT ON COLUMN "検査処置データ"."更新日時" IS '行を更新した日時';
COMMENT ON COLUMN "検査処置データ"."更新者" IS '行を更新した利用者';
