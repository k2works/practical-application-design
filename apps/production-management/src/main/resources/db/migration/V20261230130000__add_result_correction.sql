-- 実績の訂正。元の行は変えずに、訂正元を指す新しい行を足す。
ALTER TABLE "工程実績データ" ADD COLUMN "訂正元実績ID" INTEGER;
ALTER TABLE "工程実績データ" ADD COLUMN "訂正理由" VARCHAR(200);
ALTER TABLE "工程実績データ" ADD CONSTRAINT "UK_工程実績_訂正元実績ID" UNIQUE ("訂正元実績ID");
ALTER TABLE "工程実績データ" ADD CONSTRAINT "FK_工程実績_訂正元" FOREIGN KEY ("訂正元実績ID")
    REFERENCES "工程実績データ" ("ID");
ALTER TABLE "工程実績データ" ADD CONSTRAINT "CK_工程実績_訂正理由"
    CHECK (("訂正元実績ID" IS NULL) = ("訂正理由" IS NULL));
COMMENT ON COLUMN "工程実績データ"."訂正元実績ID" IS '訂正の行が直した、元の行';
COMMENT ON COLUMN "工程実績データ"."訂正理由" IS '訂正の行の理由';

CREATE VIEW "現行工程実績" AS
    SELECT r.* FROM "工程実績データ" r
    WHERE NOT EXISTS (SELECT 1 FROM "工程実績データ" c WHERE c."訂正元実績ID" = r."ID");
COMMENT ON VIEW "現行工程実績" IS '訂正されていない工程実績';
