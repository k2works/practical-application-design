-- EC 配送番号の訂正の記録（G13。IT29 Bolt 117-1。表の追加は承認ゲート：IT29 の終わりにまとめて承認を求める）。
-- 出荷の記録の配送番号は書き換えず、訂正のたびに 1 行を追記する（追記だけ）。いまの配送番号は、いちばん新しい訂正後の番号。
-- 訂正した人は「作成者」に残る。個人情報は持たない。
CREATE TABLE "EC配送番号訂正データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC出荷ID" INTEGER NOT NULL REFERENCES "EC出荷データ" ("ID"),
    "元の配送番号" VARCHAR(30) NOT NULL,
    "訂正後の配送番号" VARCHAR(30) NOT NULL,
    "訂正日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "IDX_EC配送番号訂正データ_EC出荷ID" ON "EC配送番号訂正データ" ("EC出荷ID", "ID");
COMMENT ON TABLE "EC配送番号訂正データ" IS '出荷を記録した注文の配送番号を訂正した記録。訂正のたびに 1 行 [append-only]';
COMMENT ON COLUMN "EC配送番号訂正データ"."ID" IS '連番';
COMMENT ON COLUMN "EC配送番号訂正データ"."EC出荷ID" IS '訂正した出荷の記録';
COMMENT ON COLUMN "EC配送番号訂正データ"."元の配送番号" IS '訂正の前の配送番号';
COMMENT ON COLUMN "EC配送番号訂正データ"."訂正後の配送番号" IS '訂正したあとの配送番号';
COMMENT ON COLUMN "EC配送番号訂正データ"."訂正日時" IS '訂正した日時';
COMMENT ON COLUMN "EC配送番号訂正データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC配送番号訂正データ"."作成者" IS '訂正した利用者のログイン ID';
COMMENT ON COLUMN "EC配送番号訂正データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC配送番号訂正データ"."更新者" IS '最終更新した利用者のログイン ID';
