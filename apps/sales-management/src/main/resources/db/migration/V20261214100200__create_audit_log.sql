-- 監査ログ（データモデル 7.4）。閲覧と認証を追記だけで残す。

CREATE TABLE "監査ログデータ" (
    "ID" SERIAL PRIMARY KEY,
    "利用者ID" INTEGER REFERENCES "利用者マスタ" ("利用者ID"),
    "ログインID" VARCHAR(50) NOT NULL,
    "操作" "監査操作" NOT NULL,
    "結果" VARCHAR(10) NOT NULL CHECK ("結果" IN ('成功', '失敗')),
    "テーブル名" VARCHAR(100) NOT NULL,
    "レコードID" VARCHAR(100) NOT NULL,
    "操作日時" TIMESTAMP NOT NULL,
    "備考" TEXT,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "監査ログデータ" IS '閲覧と認証の記録 [append-only]';
COMMENT ON COLUMN "監査ログデータ"."ID" IS '連番';
COMMENT ON COLUMN "監査ログデータ"."利用者ID" IS '利用者。存在しないログイン ID は NULL';
COMMENT ON COLUMN "監査ログデータ"."ログインID" IS '操作した、しようとしたログイン ID';
COMMENT ON COLUMN "監査ログデータ"."操作" IS '操作';
COMMENT ON COLUMN "監査ログデータ"."結果" IS '成功か失敗か';
COMMENT ON COLUMN "監査ログデータ"."テーブル名" IS '対象の表';
COMMENT ON COLUMN "監査ログデータ"."レコードID" IS '対象の行';
COMMENT ON COLUMN "監査ログデータ"."操作日時" IS '操作した日時';
COMMENT ON COLUMN "監査ログデータ"."備考" IS '失敗の理由など';
COMMENT ON COLUMN "監査ログデータ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "監査ログデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "監査ログデータ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "監査ログデータ"."更新者" IS '最終更新した利用者のログイン ID';
