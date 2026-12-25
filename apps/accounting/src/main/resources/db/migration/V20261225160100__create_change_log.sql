-- 変更ログ（データモデル 7.3）。表の説明の末尾の印で、afterMigrate がアプリケーションの権限を絞る（同 7.5）。

CREATE TABLE "変更ログ" (
    "ログID"       SERIAL PRIMARY KEY,
    "テーブル名"   VARCHAR(50) NOT NULL,
    "レコードキー" VARCHAR(100) NOT NULL,
    "操作種別"     "操作種別" NOT NULL,
    "操作前データ" JSONB,
    "操作後データ" JSONB,
    "操作日時"     TIMESTAMP NOT NULL,
    "操作者"       VARCHAR(50) NOT NULL,
    "操作端末"     VARCHAR(100),
    "備考"         TEXT,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者"   VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者"   VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "変更ログ" IS 'マスタの変更前後の値の記録 [append-only]';
COMMENT ON COLUMN "変更ログ"."ログID" IS '連番';
COMMENT ON COLUMN "変更ログ"."テーブル名" IS '変更した表';
COMMENT ON COLUMN "変更ログ"."レコードキー" IS '変更した行の主キー（複合は連結）';
COMMENT ON COLUMN "変更ログ"."操作種別" IS 'INSERT、UPDATE、DELETE';
COMMENT ON COLUMN "変更ログ"."操作前データ" IS '変更前の値';
COMMENT ON COLUMN "変更ログ"."操作後データ" IS '変更後の値';
COMMENT ON COLUMN "変更ログ"."操作日時" IS '変更した日時';
COMMENT ON COLUMN "変更ログ"."操作者" IS '変更した利用者のログイン ID';
COMMENT ON COLUMN "変更ログ"."操作端末" IS '任意の端末の情報';
COMMENT ON COLUMN "変更ログ"."備考" IS '任意の理由';
COMMENT ON COLUMN "変更ログ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "変更ログ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "変更ログ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "変更ログ"."更新者" IS '最終更新した利用者のログイン ID';
