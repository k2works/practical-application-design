-- 期限の状態の閾値（温度帯別の設定）と、期限の通知の履歴（US-35。IT25 Bolt 98-1）。
-- 状態（期限内・期限間近・期限切れ）は、期限・残数・閾値から導く。列には持たない。

CREATE TABLE "期限閾値マスタ" (
    "温度帯" "温度帯" PRIMARY KEY,
    "閾値日数" INTEGER NOT NULL CHECK ("閾値日数" >= 0),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "期限閾値マスタ" IS '期限間近とする残日数の閾値（温度帯別）。残日数がこの日数以下なら期限間近';
COMMENT ON COLUMN "期限閾値マスタ"."温度帯" IS '温度帯';
COMMENT ON COLUMN "期限閾値マスタ"."閾値日数" IS '残日数がこの日数以下で期限間近（0 以上）';
COMMENT ON COLUMN "期限閾値マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "期限閾値マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "期限閾値マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "期限閾値マスタ"."更新者" IS '最終更新した利用者のログイン ID';

INSERT INTO "期限閾値マスタ" ("温度帯", "閾値日数", "作成者", "更新者") VALUES
    (CAST('冷蔵' AS "温度帯"), 2, 'system', 'system'),
    (CAST('冷凍' AS "温度帯"), 30, 'system', 'system'),
    (CAST('常温' AS "温度帯"), 7, 'system', 'system');

CREATE TABLE "期限通知データ" (
    "ID" SERIAL PRIMARY KEY,
    "在庫ロットID" INTEGER NOT NULL REFERENCES "在庫ロット" ("ID"),
    "状態" VARCHAR(10) NOT NULL CHECK ("状態" IN ('期限間近', '期限切れ')),
    "通知日" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "期限通知データ_ロットと状態の一意" UNIQUE ("在庫ロットID", "状態")
);
COMMENT ON TABLE "期限通知データ" IS '期限の通知の履歴。同じロットで同じ状態の通知は 1 回だけ（二重の通知を一意制約で止める） [append-only]';
COMMENT ON COLUMN "期限通知データ"."ID" IS '連番';
COMMENT ON COLUMN "期限通知データ"."在庫ロットID" IS '通知したロット';
COMMENT ON COLUMN "期限通知データ"."状態" IS '通知した状態（期限間近、期限切れ）';
COMMENT ON COLUMN "期限通知データ"."通知日" IS '通知した日（ジョブが状態の変化を見つけた日）';
COMMENT ON COLUMN "期限通知データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "期限通知データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "期限通知データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "期限通知データ"."更新者" IS '最終更新した利用者のログイン ID';
