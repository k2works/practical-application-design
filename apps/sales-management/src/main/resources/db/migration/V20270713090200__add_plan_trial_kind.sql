-- 試作の種別（試作・店舗評価）。査読の指摘（IT26 Bolt 101-4）。追記だけの表への列の追加。
ALTER TABLE "企画試作データ" ADD COLUMN "種別" VARCHAR(10) DEFAULT '試作' NOT NULL CHECK ("種別" IN ('試作', '店舗評価'));
COMMENT ON COLUMN "企画試作データ"."種別" IS '試作（職人）か、店舗評価（専務が店舗の様子を聞いて残す）か';