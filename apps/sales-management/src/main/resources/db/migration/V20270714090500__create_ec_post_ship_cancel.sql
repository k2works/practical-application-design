-- EC 出荷後キャンセルの記録（G6。IT28 Bolt 111-3b。k2works さん本人の承認 2026-12-27）。追記だけで、1 注文に 1 行。
-- 出荷済の注文に EC 側のキャンセルが来たとき、状態は変えずに、人が対応する注文として示すために残す。個人情報は持たない。
CREATE TABLE "EC出荷後キャンセルデータ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL UNIQUE REFERENCES "EC注文データ" ("ID"),
    "受信日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "EC出荷後キャンセルデータ" IS '出荷済の EC 注文に EC 側のキャンセルが来た記録。1 注文に 1 行 [append-only]';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."ID" IS '連番';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."EC注文ID" IS 'キャンセルが来た注文';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."受信日時" IS 'キャンセルを受けた日時';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC出荷後キャンセルデータ"."更新者" IS '最終更新した利用者のログイン ID';
