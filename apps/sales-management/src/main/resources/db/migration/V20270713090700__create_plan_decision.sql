-- 販売反応を見たあとの判断（US-29。IT26 Bolt 103-2）。継続・改良・終了を、理由つきで追記する。追記だけ。
-- 企画の状態（企画状態履歴データ）は変えない。同じ企画に、何度でも残せる（新しい順に読む）。
CREATE TABLE "企画判断データ" (
    "ID" SERIAL PRIMARY KEY,
    "企画ID" INTEGER NOT NULL REFERENCES "商品企画データ" ("ID"),
    "判断" VARCHAR(10) NOT NULL CHECK ("判断" IN ('継続', '改良', '終了')),
    "理由" VARCHAR(200) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "企画判断データ" IS '販売反応を見たあとの、継続・改良・終了の判断。企画の状態は変えない [append-only]';
COMMENT ON COLUMN "企画判断データ"."ID" IS '連番';
COMMENT ON COLUMN "企画判断データ"."企画ID" IS '判断した企画';
COMMENT ON COLUMN "企画判断データ"."判断" IS '継続、改良、終了';
COMMENT ON COLUMN "企画判断データ"."理由" IS '判断の理由（個人情報を入れない）';
COMMENT ON COLUMN "企画判断データ"."作成日時" IS '判断を残した日時';
COMMENT ON COLUMN "企画判断データ"."作成者" IS '判断を残した利用者のログイン ID';
COMMENT ON COLUMN "企画判断データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "企画判断データ"."更新者" IS '最終更新した利用者のログイン ID';
