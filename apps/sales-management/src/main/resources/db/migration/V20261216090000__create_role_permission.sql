-- 役割と操作の対応（US-24、データモデル 4.1）。初期値は IT2 の決定 Q1 による。

CREATE TABLE "役割操作権限" (
    "役割" "役割" NOT NULL,
    "操作" VARCHAR(30) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("役割", "操作")
);
COMMENT ON TABLE "役割操作権限" IS '役割に許す操作';
COMMENT ON COLUMN "役割操作権限"."役割" IS '役割';
COMMENT ON COLUMN "役割操作権限"."操作" IS '操作の名前。一覧はアプリケーションが持つ';
COMMENT ON COLUMN "役割操作権限"."作成日時" IS '作成日時';
COMMENT ON COLUMN "役割操作権限"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "役割操作権限"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "役割操作権限"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "役割操作権限" ("役割", "操作", "作成者", "更新者") VALUES
    ('店舗スタッフ', '店頭販売', 'system', 'system'),
    ('店舗スタッフ', '販売の取消', 'system', 'system'),
    ('店舗スタッフ', '顧客', 'system', 'system'),
    ('店舗スタッフ', '提案', 'system', 'system'),
    ('店舗スタッフ', '案内', 'system', 'system'),
    ('経営', '商品の管理', 'system', 'system'),
    ('経営', '売上の参照', 'system', 'system'),
    ('管理者', '店頭販売', 'system', 'system'),
    ('管理者', '販売の取消', 'system', 'system'),
    ('管理者', '顧客', 'system', 'system'),
    ('管理者', '提案', 'system', 'system'),
    ('管理者', '案内', 'system', 'system'),
    ('管理者', '商品の管理', 'system', 'system'),
    ('管理者', '売上の参照', 'system', 'system'),
    ('管理者', '利用者の管理', 'system', 'system'),
    ('管理者', '監査ログの参照', 'system', 'system');
