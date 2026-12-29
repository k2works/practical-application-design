-- EC 配送依頼の出力の記録（G11。IT29 Bolt 114-3。表の追加は承認ゲート：IT29 の終わりにまとめて承認を求める）。
-- 配送依頼のデータ（CSV）に入れた注文を、出力のたびに 1 行ずつ追記する（追記だけ）。出した人は「作成者」に残る。
-- すでに出した注文を、次の CSV から除くために使う。個人情報は持たない。
CREATE TABLE "EC配送依頼出力データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "出力日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "IDX_EC配送依頼出力データ_EC注文ID" ON "EC配送依頼出力データ" ("EC注文ID");
COMMENT ON TABLE "EC配送依頼出力データ" IS '配送依頼のデータ（CSV）に入れた注文の記録。出力のたびに 1 行 [append-only]';
COMMENT ON COLUMN "EC配送依頼出力データ"."ID" IS '連番';
COMMENT ON COLUMN "EC配送依頼出力データ"."EC注文ID" IS 'CSV に入れた注文';
COMMENT ON COLUMN "EC配送依頼出力データ"."出力日時" IS 'CSV を出力した日時';
COMMENT ON COLUMN "EC配送依頼出力データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC配送依頼出力データ"."作成者" IS '出力した利用者のログイン ID';
COMMENT ON COLUMN "EC配送依頼出力データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC配送依頼出力データ"."更新者" IS '最終更新した利用者のログイン ID';
