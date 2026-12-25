-- 顧客（取引先区分「得意先」）と、その発注条件、納品先。

CREATE TYPE "取引先区分" AS ENUM ('仕入先', '外注先', '得意先', '仕入先兼外注先');
CREATE TYPE "顧客区分" AS ENUM ('卸売企業', 'X社PB');
CREATE TYPE "発注方式" AS ENUM ('月次依頼', '週次発注');
CREATE TYPE "納期条件区分" AS ENUM ('納品指定日', '発注日起算');

CREATE TABLE "取引先マスタ" (
    "取引先コード" VARCHAR(20) PRIMARY KEY,
    "取引先名" VARCHAR(100) NOT NULL,
    "取引先カナ" VARCHAR(100),
    "取引先区分" "取引先区分" NOT NULL,
    "郵便番号" VARCHAR(8),
    "住所" VARCHAR(200),
    "電話番号" VARCHAR(20),
    "FAX番号" VARCHAR(20),
    "担当者名" VARCHAR(50),
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "CK_取引先_取引先名" CHECK (btrim("取引先名") <> '')
);
COMMENT ON TABLE "取引先マスタ" IS '取引先。Phase 1 は得意先（顧客）だけ [no-delete]';
COMMENT ON COLUMN "取引先マスタ"."取引先コード" IS '顧客は CUS- と 3 桁の連番';
COMMENT ON COLUMN "取引先マスタ"."取引先名" IS '名称';
COMMENT ON COLUMN "取引先マスタ"."取引先カナ" IS '名称の読み';
COMMENT ON COLUMN "取引先マスタ"."取引先区分" IS 'Phase 1 は得意先だけを使う';
COMMENT ON COLUMN "取引先マスタ"."郵便番号" IS '郵便番号';
COMMENT ON COLUMN "取引先マスタ"."住所" IS '住所';
COMMENT ON COLUMN "取引先マスタ"."電話番号" IS '電話番号';
COMMENT ON COLUMN "取引先マスタ"."FAX番号" IS 'FAX 番号';
COMMENT ON COLUMN "取引先マスタ"."担当者名" IS '取引先の窓口の担当者';
COMMENT ON COLUMN "取引先マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "取引先マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "取引先マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "取引先マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "取引先マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "取引先マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "納品先マスタ" (
    "取引先コード" VARCHAR(20) NOT NULL,
    "納品先番号" INTEGER NOT NULL,
    "納品先名" VARCHAR(100) NOT NULL,
    "郵便番号" VARCHAR(8),
    "住所" VARCHAR(200),
    "電話番号" VARCHAR(20),
    "納品リードタイム日数" INTEGER,
    "適用停止日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_納品先" PRIMARY KEY ("取引先コード", "納品先番号"),
    CONSTRAINT "FK_納品先_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "CK_納品先_納品先番号" CHECK ("納品先番号" >= 1),
    CONSTRAINT "CK_納品先_納品先名" CHECK (btrim("納品先名") <> ''),
    CONSTRAINT "CK_納品先_納品リードタイム日数" CHECK ("納品リードタイム日数" >= 0)
);
COMMENT ON TABLE "納品先マスタ" IS '取引先ごとの納品先';
COMMENT ON COLUMN "納品先マスタ"."取引先コード" IS '取引先';
COMMENT ON COLUMN "納品先マスタ"."納品先番号" IS '取引先ごとに 1 から数える';
COMMENT ON COLUMN "納品先マスタ"."納品先名" IS '名称';
COMMENT ON COLUMN "納品先マスタ"."郵便番号" IS '郵便番号';
COMMENT ON COLUMN "納品先マスタ"."住所" IS '住所';
COMMENT ON COLUMN "納品先マスタ"."電話番号" IS '電話番号';
COMMENT ON COLUMN "納品先マスタ"."納品リードタイム日数" IS '出荷から納品までの日数（暦日）。未定なら空';
COMMENT ON COLUMN "納品先マスタ"."適用停止日" IS '新しく使えなくなる日';
COMMENT ON COLUMN "納品先マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "納品先マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "納品先マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "納品先マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "顧客マスタ" (
    "取引先コード" VARCHAR(20) PRIMARY KEY,
    "顧客区分" "顧客区分" NOT NULL,
    "発注方式" "発注方式" NOT NULL,
    "納期条件区分" "納期条件区分" NOT NULL,
    "納期日数" INTEGER,
    "既定納品先番号" INTEGER,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_顧客_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "FK_顧客_既定納品先" FOREIGN KEY ("取引先コード", "既定納品先番号")
        REFERENCES "納品先マスタ" ("取引先コード", "納品先番号"),
    CONSTRAINT "CK_顧客_納期日数" CHECK (("納期条件区分" = '発注日起算') = ("納期日数" IS NOT NULL)),
    CONSTRAINT "CK_顧客_納期日数の範囲" CHECK ("納期日数" >= 0)
);
COMMENT ON TABLE "顧客マスタ" IS '顧客の発注条件。取引先と 1 対 1';
COMMENT ON COLUMN "顧客マスタ"."取引先コード" IS '取引先';
COMMENT ON COLUMN "顧客マスタ"."顧客区分" IS '卸売企業か X 社 PB';
COMMENT ON COLUMN "顧客マスタ"."発注方式" IS '月次依頼か週次発注';
COMMENT ON COLUMN "顧客マスタ"."納期条件区分" IS '納期の決め方';
COMMENT ON COLUMN "顧客マスタ"."納期日数" IS '発注日起算のときだけ持つ。発注日から納期までの日数';
COMMENT ON COLUMN "顧客マスタ"."既定納品先番号" IS '受注で最初に選ぶ納品先。未定なら空';
COMMENT ON COLUMN "顧客マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "顧客マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "顧客マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "顧客マスタ"."更新者" IS '最終更新した利用者のログイン ID';
