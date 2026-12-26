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
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_作業指示_作業指示番号" UNIQUE ("作業指示番号"),
    CONSTRAINT "FK_作業指示_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_作業指示_場所" FOREIGN KEY ("場所コード") REFERENCES "場所マスタ" ("場所コード"),
    CONSTRAINT "FK_作業指示_持越元" FOREIGN KEY ("持越元作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "CK_作業指示_作業指示数" CHECK ("作業指示数" > 0),
    CONSTRAINT "CK_作業指示_持越元" CHECK ("持越元作業指示番号" <> "作業指示番号")
);
COMMENT ON TABLE "作業指示データ" IS '生産ロット [no-delete]';
COMMENT ON COLUMN "作業指示データ"."ID" IS '連番';
COMMENT ON COLUMN "作業指示データ"."作業指示番号" IS 'ロット番号。LT-、作成した年月日、3 桁の連番';
COMMENT ON COLUMN "作業指示データ"."作業指示日" IS 'ロットを作成した日';
COMMENT ON COLUMN "作業指示データ"."品目コード" IS '作る製品';
COMMENT ON COLUMN "作業指示データ"."作業指示数" IS 'ロット数量';
COMMENT ON COLUMN "作業指示データ"."場所コード" IS '完成品を入れる場所';
COMMENT ON COLUMN "作業指示データ"."持越元作業指示番号" IS '残数を分けたときの、元のロット';
COMMENT ON COLUMN "作業指示データ"."ステータス" IS 'ロットの状態';
COMMENT ON COLUMN "作業指示データ"."備考" IS '任意のメモ';
COMMENT ON COLUMN "作業指示データ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "作業指示データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "作業指示データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "作業指示データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "作業指示データ"."更新者" IS '最終更新した利用者のログイン ID';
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
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_作業指示明細_作業指示番号_工順" UNIQUE ("作業指示番号", "工順"),
    CONSTRAINT "UK_作業指示明細_設備コード_予定日_段取順" UNIQUE ("設備コード", "予定日", "段取順"),
    CONSTRAINT "FK_作業指示明細_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_作業指示明細_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "FK_作業指示明細_設備" FOREIGN KEY ("設備コード") REFERENCES "設備マスタ" ("設備コード"),
    CONSTRAINT "CK_作業指示明細_工順" CHECK ("工順" >= 1),
    CONSTRAINT "CK_作業指示明細_段取順" CHECK ("段取順" >= 1)
);
COMMENT ON TABLE "作業指示明細データ" IS '生産ロットの工程 [no-delete]';
COMMENT ON COLUMN "作業指示明細データ"."ID" IS '連番';
COMMENT ON COLUMN "作業指示明細データ"."作業指示番号" IS 'ロット番号';
COMMENT ON COLUMN "作業指示明細データ"."工順" IS '工程の順番。標準工程から写す';
COMMENT ON COLUMN "作業指示明細データ"."工程コード" IS '工程';
COMMENT ON COLUMN "作業指示明細データ"."設備コード" IS '使う設備。計画の作成中は空';
COMMENT ON COLUMN "作業指示明細データ"."予定日" IS '工程を行う日。計画の作成中は空';
COMMENT ON COLUMN "作業指示明細データ"."段取順" IS '同じ設備、同じ日の中の順番';
COMMENT ON COLUMN "作業指示明細データ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "作業指示明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "作業指示明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "作業指示明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "作業指示明細データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "作業指示受注対応データ" (
    "ID" SERIAL PRIMARY KEY,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "受注明細ID" INTEGER NOT NULL,
    "対応数量" DECIMAL(15,2) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_作業指示受注対応_作業指示番号_受注明細ID" UNIQUE ("作業指示番号", "受注明細ID"),
    CONSTRAINT "FK_作業指示受注対応_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_作業指示受注対応_受注明細" FOREIGN KEY ("受注明細ID") REFERENCES "受注明細データ" ("ID"),
    CONSTRAINT "CK_作業指示受注対応_対応数量" CHECK ("対応数量" > 0)
);
COMMENT ON TABLE "作業指示受注対応データ" IS '生産ロットが応える受注明細';
COMMENT ON COLUMN "作業指示受注対応データ"."ID" IS '連番';
COMMENT ON COLUMN "作業指示受注対応データ"."作業指示番号" IS 'ロット番号';
COMMENT ON COLUMN "作業指示受注対応データ"."受注明細ID" IS 'ロットが応える受注明細';
COMMENT ON COLUMN "作業指示受注対応データ"."対応数量" IS 'ロットのうち、この受注明細に充てる数';
COMMENT ON COLUMN "作業指示受注対応データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "作業指示受注対応データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "作業指示受注対応データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "作業指示受注対応データ"."更新者" IS '最終更新した利用者のログイン ID';
CREATE INDEX "IDX_作業指示受注対応_受注明細ID" ON "作業指示受注対応データ" ("受注明細ID");
