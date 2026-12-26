-- EC 顧客の名寄せ（US-37。IT27 Bolt 107-2）。追記だけ。EC 注文を、既存の顧客に結んだ（統合）か、結びを取り消した（解除）かを行で残す。
-- 顧客は、customer の表を結ばず、顧客番号の値で指す（コンテキストの境界）。いまの統合先は、注文ごとの最後の行から導く。
CREATE TABLE "EC顧客名寄せデータ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "顧客番号" VARCHAR(20) NOT NULL,
    "種類" VARCHAR(10) NOT NULL CHECK ("種類" IN ('統合', '解除')),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "EC顧客名寄せデータ_注文" ON "EC顧客名寄せデータ" ("EC注文ID", "ID");
COMMENT ON TABLE "EC顧客名寄せデータ" IS 'EC 注文と既存の顧客の名寄せ。統合と解除を行で足す。注文ごとの最後の行が、いまの統合先（解除なら無し） [append-only]';
COMMENT ON COLUMN "EC顧客名寄せデータ"."ID" IS '連番';
COMMENT ON COLUMN "EC顧客名寄せデータ"."EC注文ID" IS '名寄せの注文';
COMMENT ON COLUMN "EC顧客名寄せデータ"."顧客番号" IS '結んだ顧客の番号（customer の表は結ばない）';
COMMENT ON COLUMN "EC顧客名寄せデータ"."種類" IS '統合、解除';
COMMENT ON COLUMN "EC顧客名寄せデータ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC顧客名寄せデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "EC顧客名寄せデータ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC顧客名寄せデータ"."更新者" IS '最終更新した利用者のログイン ID';
