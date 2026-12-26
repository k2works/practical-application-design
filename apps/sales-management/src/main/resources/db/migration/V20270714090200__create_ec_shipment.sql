-- EC 注文の出荷の記録（US-39。IT28 Bolt 111-2。承認 1 の範囲）。追記だけで、1 注文に 1 行。
-- 注文の状態は、EC 注文状態履歴データに「出荷済」を足して表す。
CREATE TABLE "EC出荷データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL UNIQUE REFERENCES "EC注文データ" ("ID"),
    "配送方法" VARCHAR(10) NOT NULL CHECK ("配送方法" IN ('常温便', '冷蔵便', '冷凍便')),
    "配送番号" VARCHAR(30) NOT NULL,
    "出荷日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "EC出荷データ" IS 'EC 注文の出荷の記録。1 注文に 1 行（配送業者の配送番号と、決めた配送方法） [append-only]';
COMMENT ON COLUMN "EC出荷データ"."ID" IS '連番';
COMMENT ON COLUMN "EC出荷データ"."EC注文ID" IS '出荷した注文';
COMMENT ON COLUMN "EC出荷データ"."配送方法" IS '常温便、冷蔵便、冷凍便（温度帯から決めた。表は仮）';
COMMENT ON COLUMN "EC出荷データ"."配送番号" IS '配送業者が付けた番号';
COMMENT ON COLUMN "EC出荷データ"."出荷日時" IS '出荷を記録した日時';
COMMENT ON COLUMN "EC出荷データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC出荷データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "EC出荷データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC出荷データ"."更新者" IS '最終更新した利用者のログイン ID';
