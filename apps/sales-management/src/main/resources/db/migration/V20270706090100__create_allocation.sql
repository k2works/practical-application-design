-- 引当と出庫（US-32。IT24 Bolt 93-2、ADR-019）。引当・引当明細・入出庫履歴は追記だけ。
-- 状態（引当済み・出庫済・取消）は列に持たず、入出庫履歴から導く。残数 = 入庫 − 引当 + 引当取消。

-- 入出庫履歴データ：ロット内連番（同時の引当を、一意制約で守る）と、引当への参照を足す。
ALTER TABLE "入出庫履歴データ" ADD COLUMN "ロット内連番" INTEGER;
UPDATE "入出庫履歴データ" h SET "ロット内連番" = (
    SELECT COUNT(*) FROM "入出庫履歴データ" p
    WHERE p."在庫ロットID" = h."在庫ロットID" AND p."履歴ID" <= h."履歴ID");
ALTER TABLE "入出庫履歴データ" ALTER COLUMN "ロット内連番" SET NOT NULL;
ALTER TABLE "入出庫履歴データ" ADD CONSTRAINT "入出庫履歴データ_ロット内連番の一意" UNIQUE ("在庫ロットID", "ロット内連番");
ALTER TABLE "入出庫履歴データ" ADD CONSTRAINT "入出庫履歴データ_移動区分の値" CHECK (
    "移動区分" IN ('入荷入庫', '引当', '引当取消', '出庫', '製造使用', '製造入庫'));
COMMENT ON COLUMN "入出庫履歴データ"."ロット内連番" IS 'ロットごとの 1 から始まる連番。同じロットに同時に書いた側を、一意制約で止める';
COMMENT ON COLUMN "入出庫履歴データ"."移動区分" IS '入荷入庫、引当、引当取消、出庫、製造使用、製造入庫';

CREATE TABLE "引当データ" (
    "ID" SERIAL PRIMARY KEY,
    "引当番号" VARCHAR(20) NOT NULL UNIQUE,
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "呼び出し元の種別" VARCHAR(20) NOT NULL,
    "呼び出し元の番号" VARCHAR(30) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "引当データ" IS '在庫の引当。状態（引当済み・出庫済・取消）は入出庫履歴から導く [append-only]';
COMMENT ON COLUMN "引当データ"."ID" IS '連番';
COMMENT ON COLUMN "引当データ"."引当番号" IS '引当番号';
COMMENT ON COLUMN "引当データ"."商品コード" IS '引き当てた商品';
COMMENT ON COLUMN "引当データ"."呼び出し元の種別" IS '引当を求めた伝票の種別（出庫指示、製造など）';
COMMENT ON COLUMN "引当データ"."呼び出し元の番号" IS '引当を求めた伝票の番号';
COMMENT ON COLUMN "引当データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "引当データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "引当データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "引当データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "引当明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "引当ID" INTEGER NOT NULL REFERENCES "引当データ" ("ID"),
    "在庫ロットID" INTEGER NOT NULL REFERENCES "在庫ロット" ("ID"),
    "数量" INTEGER NOT NULL CHECK ("数量" >= 1),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("引当ID", "在庫ロットID")
);
COMMENT ON TABLE "引当明細データ" IS '引当のロットごとの数量 [append-only]';
COMMENT ON COLUMN "引当明細データ"."ID" IS '連番';
COMMENT ON COLUMN "引当明細データ"."引当ID" IS '引当';
COMMENT ON COLUMN "引当明細データ"."在庫ロットID" IS '引き当てたロット';
COMMENT ON COLUMN "引当明細データ"."数量" IS '引き当てた数量';
COMMENT ON COLUMN "引当明細データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "引当明細データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "引当明細データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "引当明細データ"."更新者" IS '最終更新した利用者のログイン ID';

ALTER TABLE "入出庫履歴データ" ADD COLUMN "引当ID" INTEGER REFERENCES "引当データ" ("ID");
COMMENT ON COLUMN "入出庫履歴データ"."引当ID" IS '引当・出庫・引当取消の元の引当。入荷入庫は空';

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('ALLOC', '引当番号', 'ALLOC', 'DAILY', 4, 'system', 'system');
