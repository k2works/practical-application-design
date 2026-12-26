-- 監査ログ（データモデル 7.4）。表の説明の末尾の印で、afterMigrate が更新と削除の権限を外す（同 7.5）。

CREATE TABLE "監査ログデータ" (
    "ID" SERIAL PRIMARY KEY,
    "利用者ID" INTEGER REFERENCES "利用者マスタ" ("利用者ID"),
    "ログインID" VARCHAR(50) NOT NULL,
    "操作" "監査操作" NOT NULL,
    "結果" "結果" NOT NULL,
    "対象テーブル" VARCHAR(50),
    "対象キー" VARCHAR(100),
    "変更ログID" INTEGER REFERENCES "変更ログ" ("ログID"),
    "操作日時" TIMESTAMP NOT NULL,
    "備考" TEXT,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "監査ログデータ" IS '誰がいつ何をしたかの記録 [append-only]';
COMMENT ON COLUMN "監査ログデータ"."ID" IS '連番';
COMMENT ON COLUMN "監査ログデータ"."利用者ID" IS '操作した利用者。いないログイン ID での失敗は空';
COMMENT ON COLUMN "監査ログデータ"."ログインID" IS '操作した（しようとした）ログイン ID';
COMMENT ON COLUMN "監査ログデータ"."操作" IS '操作の種類';
COMMENT ON COLUMN "監査ログデータ"."結果" IS '成功、失敗';
COMMENT ON COLUMN "監査ログデータ"."対象テーブル" IS '対象の表';
COMMENT ON COLUMN "監査ログデータ"."対象キー" IS '対象の番号（仕訳番号、科目コードなど）';
COMMENT ON COLUMN "監査ログデータ"."変更ログID" IS '変更の前後の値';
COMMENT ON COLUMN "監査ログデータ"."操作日時" IS '操作した日時';
COMMENT ON COLUMN "監査ログデータ"."備考" IS '失敗の理由、拒否した要求';
COMMENT ON COLUMN "監査ログデータ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "監査ログデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "監査ログデータ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "監査ログデータ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE INDEX "監査ログデータ_操作日時" ON "監査ログデータ" ("操作日時");
CREATE INDEX "監査ログデータ_対象" ON "監査ログデータ" ("対象テーブル", "対象キー");
CREATE INDEX "監査ログデータ_利用者" ON "監査ログデータ" ("利用者ID");
