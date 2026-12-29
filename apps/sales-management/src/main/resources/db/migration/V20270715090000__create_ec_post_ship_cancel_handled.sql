-- EC 出荷後キャンセルの対応済みの記録（G9。IT29 Bolt 114-1。表の追加は承認ゲート：IT29 の終わりにまとめて承認を求める）。
-- 追記だけで、1 件のキャンセルに 1 行。対応した人は「作成者」に残る。個人情報は持たない。
CREATE TABLE "EC出荷後キャンセル対応データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC出荷後キャンセルID" INTEGER NOT NULL UNIQUE REFERENCES "EC出荷後キャンセルデータ" ("ID"),
    "対応日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "EC出荷後キャンセル対応データ" IS '出荷後キャンセルの注文を、人が対応済みにした記録。1 件のキャンセルに 1 行 [append-only]';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."ID" IS '連番';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."EC出荷後キャンセルID" IS '対応したキャンセル';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."対応日時" IS '対応済みにした日時';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."作成者" IS '対応した利用者のログイン ID';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC出荷後キャンセル対応データ"."更新者" IS '最終更新した利用者のログイン ID';
