-- EC 注文の引当（US-38。IT28 Bolt 110-3）。
-- 1. 状態の履歴に、引当待ち・引当済・出荷指示済・出荷済を許す。状態の列の制約は名前が無いので、表を作り直して移す。
--    昔の「顧客確定」の行は、状態としては読み飛ばす（顧客の結びは名寄せの行が正）ので、値としては残す。
CREATE TABLE "EC注文状態履歴データ新" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "状態" VARCHAR(10) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "EC注文状態履歴データ_状態の値" CHECK (
        "状態" IN ('保留', '取込済', '顧客確定', '引当待ち', '引当済', '出荷指示済', '出荷済', 'キャンセル'))
);
INSERT INTO "EC注文状態履歴データ新" ("EC注文ID", "状態", "作成日時", "作成者", "更新日時", "更新者")
SELECT "EC注文ID", "状態", "作成日時", "作成者", "更新日時", "更新者" FROM "EC注文状態履歴データ" ORDER BY "ID";
DROP TABLE "EC注文状態履歴データ";
ALTER TABLE "EC注文状態履歴データ新" RENAME TO "EC注文状態履歴データ";
CREATE INDEX "EC注文状態履歴データ_注文" ON "EC注文状態履歴データ" ("EC注文ID", "ID");
COMMENT ON TABLE "EC注文状態履歴データ" IS 'EC 注文の状態（引当・出荷の軸）の履歴。最後の行が現在の状態。顧客の結びは含めない（名寄せの行が正。昔の顧客確定の行は読み飛ばす） [append-only]';
COMMENT ON COLUMN "EC注文状態履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "EC注文状態履歴データ"."EC注文ID" IS '状態の注文';
COMMENT ON COLUMN "EC注文状態履歴データ"."状態" IS '保留、取込済、引当待ち、引当済、出荷指示済、出荷済、キャンセル（顧客確定は昔の値）';
COMMENT ON COLUMN "EC注文状態履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC注文状態履歴データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC注文状態履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC注文状態履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

-- 2. 引当の記録。EC 注文がどの引当（stock の引当番号）を持っているかを、追記だけで残す。
--    いま持っている引当は、引当番号ごとの最後の行が「引当」のもの。引当そのものは stock が持つので、引当番号の値で指す。
CREATE TABLE "EC注文引当データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "引当番号" VARCHAR(30) NOT NULL,
    "種類" VARCHAR(10) NOT NULL CHECK ("種類" IN ('引当', '取消')),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("EC注文ID", "引当番号", "種類")
);
CREATE INDEX "EC注文引当データ_注文" ON "EC注文引当データ" ("EC注文ID", "ID");
COMMENT ON TABLE "EC注文引当データ" IS 'EC 注文が持つ在庫の引当。引当と取消を行で足す。引当番号ごとの最後の行が「引当」なら、いま持っている [append-only]';
COMMENT ON COLUMN "EC注文引当データ"."ID" IS '連番';
COMMENT ON COLUMN "EC注文引当データ"."EC注文ID" IS '引当の注文';
COMMENT ON COLUMN "EC注文引当データ"."引当番号" IS '在庫の引当番号（stock の引当を、値で指す）';
COMMENT ON COLUMN "EC注文引当データ"."種類" IS '引当、取消（キャンセルで戻した）';
COMMENT ON COLUMN "EC注文引当データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC注文引当データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "EC注文引当データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC注文引当データ"."更新者" IS '最終更新した利用者のログイン ID';
