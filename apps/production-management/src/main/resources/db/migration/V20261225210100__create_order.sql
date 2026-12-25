-- 受注と受注明細。取込履歴への参照は、発注ファイルの取込（Bolt 6）で足す。

CREATE TYPE "受注明細ステータス" AS ENUM ('受注済', '計画済', '引当済', '出荷指示済', '納品済', '取消');

CREATE TABLE "受注データ" (
    "ID" SERIAL PRIMARY KEY,
    "受注番号" VARCHAR(20) NOT NULL,
    "取引先コード" VARCHAR(20) NOT NULL,
    "受注日" DATE NOT NULL,
    "発注方式" "発注方式" NOT NULL,
    "発注日" DATE,
    "備考" VARCHAR(200),
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_受注_受注番号" UNIQUE ("受注番号"),
    CONSTRAINT "UK_受注_受注番号_取引先コード" UNIQUE ("受注番号", "取引先コード"),
    CONSTRAINT "FK_受注_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "CK_受注_発注日" CHECK (("発注方式" = '週次発注') = ("発注日" IS NOT NULL))
);
COMMENT ON TABLE "受注データ" IS '受注 [no-delete]';
COMMENT ON COLUMN "受注データ"."ID" IS '連番';
COMMENT ON COLUMN "受注データ"."受注番号" IS 'SO-、受注日の年月、4 桁の連番';
COMMENT ON COLUMN "受注データ"."取引先コード" IS '顧客';
COMMENT ON COLUMN "受注データ"."受注日" IS '受注を登録した日';
COMMENT ON COLUMN "受注データ"."発注方式" IS '登録したときの発注方式';
COMMENT ON COLUMN "受注データ"."発注日" IS '週次発注だけが持つ';
COMMENT ON COLUMN "受注データ"."備考" IS '任意の文';
COMMENT ON COLUMN "受注データ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "受注データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "受注データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "受注データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "受注データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "受注明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "受注番号" VARCHAR(20) NOT NULL,
    "受注行番号" INTEGER NOT NULL,
    "取引先コード" VARCHAR(20) NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "顧客側製品コード" VARCHAR(50),
    "受注数量" DECIMAL(15,2) NOT NULL,
    "納期" DATE NOT NULL,
    "納品先番号" INTEGER NOT NULL,
    "ステータス" "受注明細ステータス" DEFAULT '受注済' NOT NULL,
    "取消日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_受注明細_受注番号_受注行番号" UNIQUE ("受注番号", "受注行番号"),
    CONSTRAINT "FK_受注明細_受注" FOREIGN KEY ("受注番号", "取引先コード")
        REFERENCES "受注データ" ("受注番号", "取引先コード"),
    CONSTRAINT "FK_受注明細_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_受注明細_納品先" FOREIGN KEY ("取引先コード", "納品先番号")
        REFERENCES "納品先マスタ" ("取引先コード", "納品先番号"),
    CONSTRAINT "CK_受注明細_受注行番号" CHECK ("受注行番号" >= 1),
    CONSTRAINT "CK_受注明細_受注数量" CHECK ("受注数量" > 0),
    CONSTRAINT "CK_受注明細_取消日時" CHECK (("ステータス" = '取消') = ("取消日時" IS NOT NULL))
);
COMMENT ON TABLE "受注明細データ" IS '受注の明細 [no-delete]';
COMMENT ON COLUMN "受注明細データ"."ID" IS '連番';
COMMENT ON COLUMN "受注明細データ"."受注番号" IS '受注';
COMMENT ON COLUMN "受注明細データ"."受注行番号" IS '受注の中で 1 から数える';
COMMENT ON COLUMN "受注明細データ"."取引先コード" IS '受注と同じ顧客';
COMMENT ON COLUMN "受注明細データ"."品目コード" IS '製品';
COMMENT ON COLUMN "受注明細データ"."顧客側製品コード" IS '取込のときの元の製品コード。手入力では空';
COMMENT ON COLUMN "受注明細データ"."受注数量" IS '製品は整数';
COMMENT ON COLUMN "受注明細データ"."納期" IS '登録したときに決めた納期';
COMMENT ON COLUMN "受注明細データ"."納品先番号" IS '納品先';
COMMENT ON COLUMN "受注明細データ"."ステータス" IS '明細の状態';
COMMENT ON COLUMN "受注明細データ"."取消日時" IS '取消の日時（日本時間）';
COMMENT ON COLUMN "受注明細データ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "受注明細データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "受注明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "受注明細データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "受注明細データ"."更新者" IS '最終更新した利用者のログイン ID';
CREATE INDEX "IDX_受注明細_品目コード" ON "受注明細データ" ("品目コード");
