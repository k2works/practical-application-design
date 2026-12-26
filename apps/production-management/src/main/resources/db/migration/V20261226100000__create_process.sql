-- 工程と標準工程。設備と金型の登録画面は Bolt 3 で足す。

CREATE TYPE "場所区分" AS ENUM ('倉庫', '製造', '検査', '出荷', '外注');
CREATE TYPE "工程区分" AS ENUM ('社内', '外注');

CREATE TABLE "場所マスタ" (
    "場所コード" VARCHAR(20) PRIMARY KEY,
    "場所名" VARCHAR(100) NOT NULL,
    "場所区分" "場所区分" NOT NULL,
    "親場所コード" VARCHAR(20),
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_場所_親場所" FOREIGN KEY ("親場所コード") REFERENCES "場所マスタ" ("場所コード")
);
COMMENT ON TABLE "場所マスタ" IS '倉庫と製造の場所 [no-delete]';
COMMENT ON COLUMN "場所マスタ"."場所コード" IS '場所の識別子';
COMMENT ON COLUMN "場所マスタ"."場所名" IS '名称';
COMMENT ON COLUMN "場所マスタ"."場所区分" IS '倉庫、製造、検査、出荷、外注';
COMMENT ON COLUMN "場所マスタ"."親場所コード" IS 'この場所を含む場所';
COMMENT ON COLUMN "場所マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "場所マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "場所マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "場所マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "工程マスタ" (
    "工程コード" VARCHAR(20) PRIMARY KEY,
    "工程名" VARCHAR(100) NOT NULL,
    "工程区分" "工程区分" NOT NULL,
    "場所コード" VARCHAR(20) NOT NULL,
    "適用停止日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_工程_場所" FOREIGN KEY ("場所コード") REFERENCES "場所マスタ" ("場所コード")
);
COMMENT ON TABLE "工程マスタ" IS '工程 [no-delete]';
COMMENT ON COLUMN "工程マスタ"."工程コード" IS '工程の識別子';
COMMENT ON COLUMN "工程マスタ"."工程名" IS '名称';
COMMENT ON COLUMN "工程マスタ"."工程区分" IS '社内か外注';
COMMENT ON COLUMN "工程マスタ"."場所コード" IS '工程を行う場所';
COMMENT ON COLUMN "工程マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "工程マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "工程マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "工程マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "工程マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "設備マスタ" (
    "設備コード" VARCHAR(20) PRIMARY KEY,
    "設備名" VARCHAR(100) NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "段取あり" BOOLEAN NOT NULL,
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_設備_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "CK_設備_設備名" CHECK (btrim("設備名") <> '')
);
COMMENT ON TABLE "設備マスタ" IS '工程に属する設備 [no-delete]';
COMMENT ON COLUMN "設備マスタ"."設備コード" IS '設備の識別子';
COMMENT ON COLUMN "設備マスタ"."設備名" IS '名称';
COMMENT ON COLUMN "設備マスタ"."工程コード" IS '設備が属する工程';
COMMENT ON COLUMN "設備マスタ"."段取あり" IS '段取時間を入力する設備か';
COMMENT ON COLUMN "設備マスタ"."適用停止日" IS '新しく割り当てられなくなる日';
COMMENT ON COLUMN "設備マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "設備マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "設備マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "設備マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "設備マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "金型マスタ" (
    "金型コード" VARCHAR(20) PRIMARY KEY,
    "金型名" VARCHAR(100) NOT NULL,
    "製作日" DATE,
    "保管場所" VARCHAR(100),
    "適用停止日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "CK_金型_金型名" CHECK (btrim("金型名") <> '')
);
COMMENT ON TABLE "金型マスタ" IS 'プレス加工で使う金型 [no-delete]';
COMMENT ON COLUMN "金型マスタ"."金型コード" IS '金型の識別子';
COMMENT ON COLUMN "金型マスタ"."金型名" IS '名称';
COMMENT ON COLUMN "金型マスタ"."製作日" IS '金型を作った日';
COMMENT ON COLUMN "金型マスタ"."保管場所" IS '保管している場所';
COMMENT ON COLUMN "金型マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "金型マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "金型マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "金型マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "金型マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "工程表" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "工順" INTEGER NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "標準作業時間" DECIMAL(10,2),
    "段取時間" DECIMAL(10,2),
    "基準加工数" DECIMAL(15,2),
    "金型コード" VARCHAR(20),
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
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
COMMENT ON COLUMN "工程表"."ID" IS '連番';
COMMENT ON COLUMN "工程表"."品目コード" IS '製品';
COMMENT ON COLUMN "工程表"."工順" IS '工程の順番。1 から数える';
COMMENT ON COLUMN "工程表"."工程コード" IS '工程';
COMMENT ON COLUMN "工程表"."標準作業時間" IS '分。Phase 1 では使わない';
COMMENT ON COLUMN "工程表"."段取時間" IS '標準の段取時間（分）';
COMMENT ON COLUMN "工程表"."基準加工数" IS '1 日あたりの加工数';
COMMENT ON COLUMN "工程表"."金型コード" IS '使用金型。プレス加工だけが持つ';
COMMENT ON COLUMN "工程表"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "工程表"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "工程表"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "工程表"."更新者" IS '最終更新した利用者のログイン ID';
