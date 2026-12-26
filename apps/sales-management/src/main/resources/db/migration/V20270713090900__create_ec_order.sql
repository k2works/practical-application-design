-- EC 注文の取込（US-36。IT27 Bolt 106-2）。すべて追記だけ。状態は、状態履歴の最後の行から導く（列には持たない）。
-- 商品は、product の表を結ばず、商品コードの値で指す（コンテキストの境界）。EC 顧客は個人情報を持つ。
CREATE TABLE "EC注文データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文番号" VARCHAR(64) NOT NULL UNIQUE,
    "注文日時" TIMESTAMP NOT NULL,
    "配送先" VARCHAR(300) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "EC注文データ" IS 'EC から取り込んだ注文。同じ EC 注文番号は 1 件だけ（冪等の鍵）。状態は、EC 注文状態履歴データから導く [append-only]';
COMMENT ON COLUMN "EC注文データ"."ID" IS '連番';
COMMENT ON COLUMN "EC注文データ"."EC注文番号" IS 'EC が付けた注文番号';
COMMENT ON COLUMN "EC注文データ"."注文日時" IS 'EC での注文日時';
COMMENT ON COLUMN "EC注文データ"."配送先" IS '配送先（個人情報。ログ・監査・備考に出さない）';
COMMENT ON COLUMN "EC注文データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC注文データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC注文データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC注文データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "EC注文明細データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "行番号" INTEGER NOT NULL CHECK ("行番号" >= 1),
    "EC商品コード" VARCHAR(64) NOT NULL,
    "数量" INTEGER NOT NULL CHECK ("数量" >= 1),
    "金額" BIGINT NOT NULL CHECK ("金額" >= 0),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("EC注文ID", "行番号")
);
COMMENT ON TABLE "EC注文明細データ" IS 'EC 注文の明細 1 行 [append-only]';
COMMENT ON COLUMN "EC注文明細データ"."ID" IS '連番';
COMMENT ON COLUMN "EC注文明細データ"."EC注文ID" IS '明細の注文';
COMMENT ON COLUMN "EC注文明細データ"."行番号" IS '注文の中の行番号（1 から）';
COMMENT ON COLUMN "EC注文明細データ"."EC商品コード" IS 'EC 側の商品コード';
COMMENT ON COLUMN "EC注文明細データ"."数量" IS '数量';
COMMENT ON COLUMN "EC注文明細データ"."金額" IS 'この行の金額（円）';
COMMENT ON COLUMN "EC注文明細データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC注文明細データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC注文明細データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC注文明細データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "EC顧客データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL UNIQUE REFERENCES "EC注文データ" ("ID"),
    "氏名" VARCHAR(100) NOT NULL,
    "メール" VARCHAR(254) NOT NULL,
    "電話" VARCHAR(11),
    "案内の同意" BOOLEAN NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "EC顧客データ_メール" ON "EC顧客データ" ("メール");
COMMENT ON TABLE "EC顧客データ" IS '注文に付いてきた EC の顧客（個人情報）。注文ごとに 1 行 [append-only]';
COMMENT ON COLUMN "EC顧客データ"."ID" IS '連番';
COMMENT ON COLUMN "EC顧客データ"."EC注文ID" IS '顧客の注文';
COMMENT ON COLUMN "EC顧客データ"."氏名" IS '氏名（個人情報。ログ・監査・備考に出さない）';
COMMENT ON COLUMN "EC顧客データ"."メール" IS 'メールアドレス（個人情報）';
COMMENT ON COLUMN "EC顧客データ"."電話" IS '電話番号（個人情報。無いことがある）';
COMMENT ON COLUMN "EC顧客データ"."案内の同意" IS 'EC での案内の同意';
COMMENT ON COLUMN "EC顧客データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC顧客データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC顧客データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC顧客データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "EC注文状態履歴データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC注文ID" INTEGER NOT NULL REFERENCES "EC注文データ" ("ID"),
    "状態" VARCHAR(10) NOT NULL CHECK ("状態" IN ('保留', '取込済', '顧客確定', 'キャンセル')),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "EC注文状態履歴データ_注文" ON "EC注文状態履歴データ" ("EC注文ID", "ID");
COMMENT ON TABLE "EC注文状態履歴データ" IS 'EC 注文の状態の履歴。最後の行が現在の状態。顧客確定と取込済は、統合の解除で行き来する [append-only]';
COMMENT ON COLUMN "EC注文状態履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "EC注文状態履歴データ"."EC注文ID" IS '状態の注文';
COMMENT ON COLUMN "EC注文状態履歴データ"."状態" IS '保留、取込済、顧客確定、キャンセル';
COMMENT ON COLUMN "EC注文状態履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC注文状態履歴データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC注文状態履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC注文状態履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "EC商品対応データ" (
    "ID" SERIAL PRIMARY KEY,
    "EC商品コード" VARCHAR(64) NOT NULL,
    "商品コード" VARCHAR(20) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "EC商品対応データ_EC商品コード" ON "EC商品対応データ" ("EC商品コード", "ID");
COMMENT ON TABLE "EC商品対応データ" IS 'EC の商品コードから、本システムの商品コードへの対応。EC 商品コードごとに、いちばん新しい行が現在の対応 [append-only]';
COMMENT ON COLUMN "EC商品対応データ"."ID" IS '連番';
COMMENT ON COLUMN "EC商品対応データ"."EC商品コード" IS 'EC 側の商品コード';
COMMENT ON COLUMN "EC商品対応データ"."商品コード" IS '本システムの商品コード（product の表は結ばない）';
COMMENT ON COLUMN "EC商品対応データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "EC商品対応データ"."作成者" IS '作成した利用者のログイン ID（受信は、受信口の利用者）';
COMMENT ON COLUMN "EC商品対応データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "EC商品対応データ"."更新者" IS '最終更新した利用者のログイン ID';
