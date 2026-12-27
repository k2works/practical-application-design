-- 確定した仕訳の訂正（データモデル 5.4、US-11）。元の仕訳と赤伝・黒伝の関係を、追記だけで残す。

CREATE TABLE "仕訳訂正データ" (
    "ID" SERIAL PRIMARY KEY,
    "元仕訳ID" INTEGER NOT NULL UNIQUE REFERENCES "仕訳" ("ID"),
    "赤伝仕訳ID" INTEGER NOT NULL UNIQUE REFERENCES "仕訳" ("ID"),
    "黒伝仕訳ID" INTEGER UNIQUE REFERENCES "仕訳" ("ID"),
    "訂正理由" VARCHAR(200) NOT NULL CHECK (TRIM("訂正理由") <> ''),
    "訂正者ID" INTEGER NOT NULL REFERENCES "利用者マスタ" ("利用者ID"),
    "訂正日時" TIMESTAMP NOT NULL,
    "訂正要求ID" VARCHAR(36) UNIQUE,
    CHECK ("元仕訳ID" <> "赤伝仕訳ID" AND "元仕訳ID" <> "黒伝仕訳ID" AND "赤伝仕訳ID" <> "黒伝仕訳ID")
);
COMMENT ON TABLE "仕訳訂正データ" IS '確定した仕訳と、赤伝・黒伝の関係 [append-only]';
COMMENT ON COLUMN "仕訳訂正データ"."ID" IS '連番';
COMMENT ON COLUMN "仕訳訂正データ"."元仕訳ID" IS '訂正された、確定した仕訳';
COMMENT ON COLUMN "仕訳訂正データ"."赤伝仕訳ID" IS '貸借を逆にした打ち消しの仕訳';
COMMENT ON COLUMN "仕訳訂正データ"."黒伝仕訳ID" IS '正しい内容の仕訳。打ち消しだけなら NULL';
COMMENT ON COLUMN "仕訳訂正データ"."訂正理由" IS '訂正した理由';
COMMENT ON COLUMN "仕訳訂正データ"."訂正者ID" IS '訂正した利用者';
COMMENT ON COLUMN "仕訳訂正データ"."訂正日時" IS '訂正した日時';
COMMENT ON COLUMN "仕訳訂正データ"."訂正要求ID" IS '訂正の要求。同じ値の再送は記録済みの結果を返す';
