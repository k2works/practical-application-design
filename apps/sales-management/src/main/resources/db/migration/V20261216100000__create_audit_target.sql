-- 監査ログに記録する操作の設定（US-25、データモデル 4.1）。

CREATE TABLE "監査対象設定" (
    "操作" "監査操作" PRIMARY KEY,
    "記録する" BOOLEAN NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "監査対象設定" IS '監査ログに記録する操作';
COMMENT ON COLUMN "監査対象設定"."操作" IS '操作';
COMMENT ON COLUMN "監査対象設定"."記録する" IS '記録するか。ログイン失敗と権限変更は、偽にしても記録する';
COMMENT ON COLUMN "監査対象設定"."作成日時" IS '作成日時';
COMMENT ON COLUMN "監査対象設定"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "監査対象設定"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "監査対象設定"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "監査対象設定" ("操作", "記録する", "作成者", "更新者") VALUES
    ('閲覧', TRUE, 'system', 'system'),
    ('登録', TRUE, 'system', 'system'),
    ('更新', TRUE, 'system', 'system'),
    ('取消', TRUE, 'system', 'system'),
    ('価格変更', TRUE, 'system', 'system'),
    ('権限変更', TRUE, 'system', 'system'),
    ('ログイン成功', TRUE, 'system', 'system'),
    ('ログイン失敗', TRUE, 'system', 'system');
