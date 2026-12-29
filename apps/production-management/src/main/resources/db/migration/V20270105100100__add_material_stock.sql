-- 資材の入荷、払出、棚卸（US-45）。資材の在庫も、製品と同じ在庫情報と在庫受払データに持つ。
INSERT INTO "場所マスタ" ("場所コード", "場所名", "場所区分", "作成者", "更新者") VALUES
    ('WH-MATERIAL', '資材倉庫', '倉庫', 'system', 'system');

-- 資材は小数の量を扱うので、在庫の増減数を小数 4 桁にする。列の型を変える間は、ビューを作り直す。
DROP VIEW "在庫残高";
ALTER TABLE "在庫受払データ" ALTER COLUMN "在庫増減数" TYPE DECIMAL(15,4);
CREATE VIEW "在庫残高" AS
SELECT z."ID" AS "在庫ID", z."場所コード", z."品目コード", z."作業指示番号",
       COALESCE(SUM(u."在庫増減数"), 0) AS "在庫数量",
       COALESCE(SUM(u."引当増減数"), 0) AS "引当済数",
       COALESCE(SUM(u."在庫増減数" - u."引当増減数"), 0) AS "未引当数",
       CAST(MAX(u."受払日時") FILTER (WHERE u."在庫増減数" <> 0) AS DATE) AS "最終入出庫日"
FROM "在庫情報" z
LEFT JOIN "在庫受払データ" u ON u."在庫ID" = z."ID"
GROUP BY z."ID";
COMMENT ON VIEW "在庫残高" IS '在庫の単位ごとの、受払の合計';
COMMENT ON COLUMN "在庫残高"."在庫ID" IS '在庫の連番';
COMMENT ON COLUMN "在庫残高"."場所コード" IS '在庫を置く場所';
COMMENT ON COLUMN "在庫残高"."品目コード" IS '在庫の製品';
COMMENT ON COLUMN "在庫残高"."作業指示番号" IS '在庫のロット。ロットを持たない製品では空';
COMMENT ON COLUMN "在庫残高"."在庫数量" IS '検査に合格して、まだ出荷していない数';
COMMENT ON COLUMN "在庫残高"."引当済数" IS '在庫数量のうち、受注明細に割り当てた数';
COMMENT ON COLUMN "在庫残高"."未引当数" IS '在庫数量から引当済数を引いた数';
COMMENT ON COLUMN "在庫残高"."最終入出庫日" IS '在庫の数が最後に増減した日。引当は含めない';

CREATE TABLE "資材調整データ" (
    "ID" SERIAL PRIMARY KEY,
    "品目コード" VARCHAR(20) NOT NULL,
    "調整日時" TIMESTAMP NOT NULL,
    "帳簿数量" DECIMAL(15,4) NOT NULL,
    "実棚数量" DECIMAL(15,4) NOT NULL,
    "理由" VARCHAR(200) NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_資材調整_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_資材調整_資材" FOREIGN KEY ("品目コード") REFERENCES "資材マスタ" ("品目コード"),
    CONSTRAINT "CK_資材調整_数量" CHECK ("実棚数量" >= 0 AND "実棚数量" <> "帳簿数量"),
    CONSTRAINT "CK_資材調整_理由" CHECK (btrim("理由") <> '')
);
COMMENT ON TABLE "資材調整データ" IS '資材の棚卸の差異の記録 [append-only]';
COMMENT ON COLUMN "資材調整データ"."ID" IS '連番';
COMMENT ON COLUMN "資材調整データ"."品目コード" IS '数えた資材';
COMMENT ON COLUMN "資材調整データ"."調整日時" IS '確定した日時';
COMMENT ON COLUMN "資材調整データ"."帳簿数量" IS '確定する前の在庫の数';
COMMENT ON COLUMN "資材調整データ"."実棚数量" IS '数えた数';
COMMENT ON COLUMN "資材調整データ"."理由" IS '差の理由';
COMMENT ON COLUMN "資材調整データ"."確定要求ID" IS '同じ画面からの 2 度の登録を防ぐ番号';
COMMENT ON COLUMN "資材調整データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "資材調整データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "資材調整データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "資材調整データ"."更新者" IS '最終更新した利用者のログイン ID';

ALTER TABLE "在庫受払データ"
    ADD COLUMN "資材発注ID" INTEGER,
    ADD COLUMN "工程実績ID" INTEGER,
    ADD COLUMN "資材調整ID" INTEGER;
ALTER TABLE "在庫受払データ"
    ADD CONSTRAINT "FK_在庫受払_資材発注" FOREIGN KEY ("資材発注ID") REFERENCES "資材発注データ" ("ID"),
    ADD CONSTRAINT "FK_在庫受払_工程実績" FOREIGN KEY ("工程実績ID") REFERENCES "工程実績データ" ("ID"),
    ADD CONSTRAINT "FK_在庫受払_資材調整" FOREIGN KEY ("資材調整ID") REFERENCES "資材調整データ" ("ID"),
    ADD CONSTRAINT "CK_在庫受払_資材の参照" CHECK (
        ("受払区分" = '入荷') = ("資材発注ID" IS NOT NULL)
        AND ("受払区分" = '払出') = ("工程実績ID" IS NOT NULL)
        AND ("受払区分" = '資材調整') = ("資材調整ID" IS NOT NULL));
CREATE INDEX "IDX_在庫受払_資材発注ID" ON "在庫受払データ" ("資材発注ID");
CREATE INDEX "IDX_在庫受払_工程実績ID" ON "在庫受払データ" ("工程実績ID");
COMMENT ON COLUMN "在庫受払データ"."資材発注ID" IS '入荷のもとになった発注';
COMMENT ON COLUMN "在庫受払データ"."工程実績ID" IS '払出のもとになった工程実績';
COMMENT ON COLUMN "在庫受払データ"."資材調整ID" IS '資材の棚卸の差異';

ALTER TABLE "在庫受払データ" DROP CONSTRAINT "CK_在庫受払_増減";
ALTER TABLE "在庫受払データ" ADD CONSTRAINT "CK_在庫受払_増減" CHECK (CASE "受払区分"
        WHEN '検査入庫' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        WHEN '引当' THEN "在庫増減数" = 0 AND "引当増減数" > 0
        WHEN '引当解除' THEN "在庫増減数" = 0 AND "引当増減数" < 0
        WHEN '出荷' THEN "在庫増減数" < 0 AND "引当増減数" = "在庫増減数"
        WHEN '棚卸調整' THEN "在庫増減数" <> 0 AND "引当増減数" = 0
        WHEN '移行' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        WHEN '入荷' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        WHEN '払出' THEN "在庫増減数" <> 0 AND "引当増減数" = 0
        WHEN '資材調整' THEN "在庫増減数" <> 0 AND "引当増減数" = 0
        END);
