-- 期限の通知の既読（US-35。IT25 Bolt 98-2）。利用者ごとに、通知を読んだ事実を追記する（取り消さない）。

CREATE TABLE "期限通知の既読データ" (
    "ID" SERIAL PRIMARY KEY,
    "期限通知ID" INTEGER NOT NULL REFERENCES "期限通知データ" ("ID"),
    "ログインID" VARCHAR(50) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "期限通知の既読データ_通知と利用者の一意" UNIQUE ("期限通知ID", "ログインID")
);
COMMENT ON TABLE "期限通知の既読データ" IS '期限の通知を、利用者が読んだ事実。通知と利用者の組で 1 回だけ [append-only]';
COMMENT ON COLUMN "期限通知の既読データ"."ID" IS '連番';
COMMENT ON COLUMN "期限通知の既読データ"."期限通知ID" IS '読んだ通知';
COMMENT ON COLUMN "期限通知の既読データ"."ログインID" IS '読んだ利用者のログイン ID';
COMMENT ON COLUMN "期限通知の既読データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "期限通知の既読データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "期限通知の既読データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "期限通知の既読データ"."更新者" IS '最終更新した利用者のログイン ID';
