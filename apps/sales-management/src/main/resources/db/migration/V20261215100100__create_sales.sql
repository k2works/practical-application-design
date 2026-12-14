-- 店頭販売と売上（データモデル 5 章）。確定した記録は追記だけで、更新しない。

CREATE TABLE "店頭販売データ" (
    "ID" SERIAL PRIMARY KEY,
    "店頭販売番号" VARCHAR(20) NOT NULL UNIQUE,
    "販売日" DATE NOT NULL,
    "販売日時" TIMESTAMP NOT NULL,
    "担当者コード" VARCHAR(10) NOT NULL REFERENCES "社員マスタ" ("社員コード"),
    "顧客コード" VARCHAR(10),
    "顧客枝番" VARCHAR(2),
    "支払手段" "支払手段",
    "販売金額" DECIMAL(15,2) NOT NULL,
    "消費税額" DECIMAL(15,2) NOT NULL,
    "販売合計" DECIMAL(15,2) NOT NULL,
    "外部システム" VARCHAR(20),
    "外部伝票番号" VARCHAR(50),
    "確定要求ID" UUID NOT NULL UNIQUE,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("顧客コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番"),
    CHECK (("顧客コード" IS NULL) = ("顧客枝番" IS NULL)),
    UNIQUE ("外部システム", "外部伝票番号"),
    CHECK (("外部システム" IS NULL) = ("外部伝票番号" IS NULL))
);
COMMENT ON TABLE "店頭販売データ" IS '店頭販売の見出し。確定の時点の内容 [append-only]';
COMMENT ON COLUMN "店頭販売データ"."ID" IS '連番';
COMMENT ON COLUMN "店頭販売データ"."店頭販売番号" IS '採番した番号';
COMMENT ON COLUMN "店頭販売データ"."販売日" IS '販売した日';
COMMENT ON COLUMN "店頭販売データ"."販売日時" IS '販売した日時';
COMMENT ON COLUMN "店頭販売データ"."担当者コード" IS '担当した社員';
COMMENT ON COLUMN "店頭販売データ"."顧客コード" IS '顧客。匿名は空';
COMMENT ON COLUMN "店頭販売データ"."顧客枝番" IS '顧客の枝番';
COMMENT ON COLUMN "店頭販売データ"."支払手段" IS '支払手段。任意';
COMMENT ON COLUMN "店頭販売データ"."販売金額" IS '明細の金額の合計';
COMMENT ON COLUMN "店頭販売データ"."消費税額" IS '明細の消費税額の合計';
COMMENT ON COLUMN "店頭販売データ"."販売合計" IS '税込の合計';
COMMENT ON COLUMN "店頭販売データ"."外部システム" IS '取り込み元';
COMMENT ON COLUMN "店頭販売データ"."外部伝票番号" IS '取り込み元の番号';
COMMENT ON COLUMN "店頭販売データ"."確定要求ID" IS '端末が確定の操作ごとに発行する ID';
COMMENT ON COLUMN "店頭販売データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "店頭販売データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "店頭販売データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "店頭販売データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "店頭販売明細" (
    "ID" SERIAL PRIMARY KEY,
    "店頭販売ID" INTEGER NOT NULL REFERENCES "店頭販売データ" ("ID"),
    "行番号" INTEGER NOT NULL,
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "商品名" VARCHAR(100) NOT NULL,
    "販売単位" "販売単位" NOT NULL,
    "数量" DECIMAL(15,2) NOT NULL CHECK ("数量" >= 1),
    "単位" VARCHAR(10) NOT NULL,
    "単価" DECIMAL(15,2) NOT NULL,
    "金額" DECIMAL(15,2) NOT NULL,
    "税区分" "税区分" NOT NULL,
    "消費税率" DECIMAL(5,2) NOT NULL,
    "消費税額" DECIMAL(15,2) NOT NULL,
    "構成版" INTEGER,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("店頭販売ID", "行番号"),
    CHECK ("販売単位" <> '個数売り' OR "数量" = FLOOR("数量")),
    CHECK (("販売単位" = '計量売り') = ("単位" = 'g'))
);
COMMENT ON TABLE "店頭販売明細" IS '店頭販売の明細 [append-only]';
COMMENT ON COLUMN "店頭販売明細"."ID" IS '連番';
COMMENT ON COLUMN "店頭販売明細"."店頭販売ID" IS '販売';
COMMENT ON COLUMN "店頭販売明細"."行番号" IS '行の番号';
COMMENT ON COLUMN "店頭販売明細"."商品コード" IS '商品';
COMMENT ON COLUMN "店頭販売明細"."商品名" IS '販売した時点の名称';
COMMENT ON COLUMN "店頭販売明細"."販売単位" IS '販売単位';
COMMENT ON COLUMN "店頭販売明細"."数量" IS '計量売りは g、個数売りは個';
COMMENT ON COLUMN "店頭販売明細"."単位" IS 'g か個';
COMMENT ON COLUMN "店頭販売明細"."単価" IS '販売日に有効な単価';
COMMENT ON COLUMN "店頭販売明細"."金額" IS '明細の金額';
COMMENT ON COLUMN "店頭販売明細"."税区分" IS '税区分';
COMMENT ON COLUMN "店頭販売明細"."消費税率" IS '販売日の税率';
COMMENT ON COLUMN "店頭販売明細"."消費税額" IS '消費税額';
COMMENT ON COLUMN "店頭販売明細"."構成版" IS 'ギフトセットの構成の版';
COMMENT ON COLUMN "店頭販売明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "店頭販売明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "店頭販売明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "店頭販売明細"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "売上データ" (
    "ID" SERIAL PRIMARY KEY,
    "売上番号" VARCHAR(20) NOT NULL UNIQUE,
    "売上日" DATE NOT NULL,
    "販路" "販路" NOT NULL,
    "伝票区分" "伝票区分" NOT NULL,
    "元伝票番号" VARCHAR(20) REFERENCES "売上データ" ("売上番号"),
    "店頭販売ID" INTEGER UNIQUE REFERENCES "店頭販売データ" ("ID"),
    "受注ID" INTEGER,
    "出荷ID" INTEGER,
    "顧客コード" VARCHAR(10),
    "顧客枝番" VARCHAR(2),
    "担当者コード" VARCHAR(10) NOT NULL REFERENCES "社員マスタ" ("社員コード"),
    "売上金額" DECIMAL(15,2) NOT NULL,
    "消費税額" DECIMAL(15,2) NOT NULL,
    "売上合計" DECIMAL(15,2) NOT NULL,
    "ステータス" "売上ステータス" NOT NULL,
    "請求ID" INTEGER,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("顧客コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番"),
    CHECK ("伝票区分" = '通常' OR "元伝票番号" IS NOT NULL),
    CHECK ("店頭販売ID" IS NULL OR ("受注ID" IS NULL AND "出荷ID" IS NULL))
);
COMMENT ON TABLE "売上データ" IS '販路に共通の売上の見出し [append-only]';
COMMENT ON COLUMN "売上データ"."ID" IS '連番';
COMMENT ON COLUMN "売上データ"."売上番号" IS '採番した番号';
COMMENT ON COLUMN "売上データ"."売上日" IS '計上日';
COMMENT ON COLUMN "売上データ"."販路" IS '販路';
COMMENT ON COLUMN "売上データ"."伝票区分" IS '通常、赤伝、黒伝';
COMMENT ON COLUMN "売上データ"."元伝票番号" IS '打ち消す元の売上';
COMMENT ON COLUMN "売上データ"."店頭販売ID" IS '元の店頭販売';
COMMENT ON COLUMN "売上データ"."受注ID" IS 'Phase 2 以降の受注';
COMMENT ON COLUMN "売上データ"."出荷ID" IS 'Phase 2 以降の出荷';
COMMENT ON COLUMN "売上データ"."顧客コード" IS '顧客';
COMMENT ON COLUMN "売上データ"."顧客枝番" IS '顧客の枝番';
COMMENT ON COLUMN "売上データ"."担当者コード" IS '担当した社員';
COMMENT ON COLUMN "売上データ"."売上金額" IS '金額の合計';
COMMENT ON COLUMN "売上データ"."消費税額" IS '消費税額の合計';
COMMENT ON COLUMN "売上データ"."売上合計" IS '税込の合計';
COMMENT ON COLUMN "売上データ"."ステータス" IS '状態';
COMMENT ON COLUMN "売上データ"."請求ID" IS 'Phase 3 の請求';
COMMENT ON COLUMN "売上データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "売上データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "売上データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "売上データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "売上明細" (
    "ID" SERIAL PRIMARY KEY,
    "売上ID" INTEGER NOT NULL REFERENCES "売上データ" ("ID"),
    "行番号" INTEGER NOT NULL,
    "店頭販売明細ID" INTEGER UNIQUE REFERENCES "店頭販売明細" ("ID"),
    "元売上明細ID" INTEGER UNIQUE REFERENCES "売上明細" ("ID"),
    "受注明細ID" INTEGER,
    "出荷明細ID" INTEGER,
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "商品名" VARCHAR(100) NOT NULL,
    "売上数量" DECIMAL(15,2) NOT NULL,
    "単位" VARCHAR(10) NOT NULL,
    "単価" DECIMAL(15,2) NOT NULL,
    "金額" DECIMAL(15,2) NOT NULL,
    "税区分" "税区分" NOT NULL,
    "消費税率" DECIMAL(5,2) NOT NULL,
    "消費税額" DECIMAL(15,2) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("売上ID", "行番号")
);
COMMENT ON TABLE "売上明細" IS '売上の明細 [append-only]';
COMMENT ON COLUMN "売上明細"."ID" IS '連番';
COMMENT ON COLUMN "売上明細"."売上ID" IS '売上';
COMMENT ON COLUMN "売上明細"."行番号" IS '行の番号';
COMMENT ON COLUMN "売上明細"."店頭販売明細ID" IS '元の販売の明細';
COMMENT ON COLUMN "売上明細"."元売上明細ID" IS '打ち消す元の明細';
COMMENT ON COLUMN "売上明細"."受注明細ID" IS 'Phase 2 以降';
COMMENT ON COLUMN "売上明細"."出荷明細ID" IS 'Phase 2 以降';
COMMENT ON COLUMN "売上明細"."商品コード" IS '商品';
COMMENT ON COLUMN "売上明細"."商品名" IS '名称';
COMMENT ON COLUMN "売上明細"."売上数量" IS '数量。赤伝は負';
COMMENT ON COLUMN "売上明細"."単位" IS 'g か個';
COMMENT ON COLUMN "売上明細"."単価" IS '単価';
COMMENT ON COLUMN "売上明細"."金額" IS '金額';
COMMENT ON COLUMN "売上明細"."税区分" IS '税区分';
COMMENT ON COLUMN "売上明細"."消費税率" IS '税率';
COMMENT ON COLUMN "売上明細"."消費税額" IS '消費税額';
COMMENT ON COLUMN "売上明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "売上明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "売上明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "売上明細"."更新者" IS '最終更新した利用者のログイン ID';
