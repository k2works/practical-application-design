-- 店頭販売の取消（データモデル 5.3）。取り消した販売は削除せず、取消の行と売上の赤伝を追記する。

CREATE TABLE "店頭販売取消データ" (
    "ID" SERIAL PRIMARY KEY,
    "店頭販売ID" INTEGER NOT NULL UNIQUE REFERENCES "店頭販売データ" ("ID"),
    "取消理由" VARCHAR(20) NOT NULL CHECK ("取消理由" IN ('入力の誤り', '客の都合', '商品の誤り', 'その他')),
    "取消日時" TIMESTAMP NOT NULL,
    "取消者コード" VARCHAR(10) NOT NULL REFERENCES "社員マスタ" ("社員コード"),
    "赤伝売上ID" INTEGER NOT NULL UNIQUE REFERENCES "売上データ" ("ID"),
    "備考" VARCHAR(200),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK ("取消理由" <> 'その他' OR "備考" IS NOT NULL)
);
COMMENT ON TABLE "店頭販売取消データ" IS '店頭販売の取消。販売ごとに 1 回 [append-only]';
COMMENT ON COLUMN "店頭販売取消データ"."ID" IS '連番';
COMMENT ON COLUMN "店頭販売取消データ"."店頭販売ID" IS '取り消した販売。一意で、取消は 1 回だけ';
COMMENT ON COLUMN "店頭販売取消データ"."取消理由" IS '入力の誤り、客の都合、商品の誤り、その他';
COMMENT ON COLUMN "店頭販売取消データ"."取消日時" IS '取り消した日時';
COMMENT ON COLUMN "店頭販売取消データ"."取消者コード" IS '取り消した社員';
COMMENT ON COLUMN "店頭販売取消データ"."赤伝売上ID" IS '打ち消した売上（赤伝）';
COMMENT ON COLUMN "店頭販売取消データ"."備考" IS '理由の補足。その他は必須。個人情報は書かない';
COMMENT ON COLUMN "店頭販売取消データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "店頭販売取消データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "店頭販売取消データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "店頭販売取消データ"."更新者" IS '最終更新した利用者のログイン ID';

-- 赤伝は売上を打ち消すので、合計は 0 以下。
ALTER TABLE "売上データ" ADD CONSTRAINT "売上の赤伝は打ち消し" CHECK ("伝票区分" <> '赤伝' OR "売上合計" <= 0);
