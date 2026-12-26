-- 検査、在庫、引当。検査と受払と引当は、書き換えも削除もせず、追記だけにする。
CREATE TYPE "検査判定" AS ENUM ('合格', '不合格');
CREATE TYPE "受払区分" AS ENUM ('検査入庫', '引当', '引当解除', '出荷', '棚卸調整');
CREATE TYPE "引当契機" AS ENUM ('手動', '検査時自動');

CREATE TABLE "工程検査データ" (
    "ID" SERIAL PRIMARY KEY,
    "工程検査番号" VARCHAR(20) NOT NULL,
    "作業指示番号" VARCHAR(20) NOT NULL,
    "検査回" INTEGER NOT NULL,
    "工程コード" VARCHAR(20) NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "検査日" DATE NOT NULL,
    "検査担当者コード" VARCHAR(20) NOT NULL,
    "検査数量" DECIMAL(15,2) NOT NULL,
    "合格数" DECIMAL(15,2) NOT NULL,
    "不合格数" DECIMAL(15,2) NOT NULL,
    "判定" "検査判定" NOT NULL,
    "確定要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_工程検査_工程検査番号" UNIQUE ("工程検査番号"),
    CONSTRAINT "UK_工程検査_作業指示番号_検査回" UNIQUE ("作業指示番号", "検査回"),
    CONSTRAINT "UK_工程検査_確定要求ID" UNIQUE ("確定要求ID"),
    CONSTRAINT "FK_工程検査_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号"),
    CONSTRAINT "FK_工程検査_工程" FOREIGN KEY ("工程コード") REFERENCES "工程マスタ" ("工程コード"),
    CONSTRAINT "FK_工程検査_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_工程検査_担当者" FOREIGN KEY ("検査担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "CK_工程検査_検査回" CHECK ("検査回" >= 1),
    CONSTRAINT "CK_工程検査_検査数量" CHECK ("検査数量" > 0),
    CONSTRAINT "CK_工程検査_数量の合計" CHECK (
        "合格数" >= 0 AND "不合格数" >= 0 AND "合格数" + "不合格数" = "検査数量"),
    CONSTRAINT "CK_工程検査_判定" CHECK (("不合格数" = 0) = ("判定" = '合格'))
);
COMMENT ON TABLE "工程検査データ" IS '仕上が済んだロットの検査の記録 [append-only]';
COMMENT ON COLUMN "工程検査データ"."ID" IS '連番';
COMMENT ON COLUMN "工程検査データ"."工程検査番号" IS 'IN- と年月と 4 桁の連番';
COMMENT ON COLUMN "工程検査データ"."作業指示番号" IS '検査したロット';
COMMENT ON COLUMN "工程検査データ"."検査回" IS '同じロットの何回目の検査か';
COMMENT ON COLUMN "工程検査データ"."工程コード" IS '検査の前に済ませた最後の工程';
COMMENT ON COLUMN "工程検査データ"."品目コード" IS '検査した製品';
COMMENT ON COLUMN "工程検査データ"."検査日" IS '検査した日';
COMMENT ON COLUMN "工程検査データ"."検査担当者コード" IS '検査した担当者';
COMMENT ON COLUMN "工程検査データ"."検査数量" IS '検査した数。合格数と不合格数の合計';
COMMENT ON COLUMN "工程検査データ"."合格数" IS '合格した数。在庫に計上する';
COMMENT ON COLUMN "工程検査データ"."不合格数" IS '不合格だった数。在庫に計上しない';
COMMENT ON COLUMN "工程検査データ"."判定" IS '不合格数がなければ合格';
COMMENT ON COLUMN "工程検査データ"."確定要求ID" IS '同じ登録を 2 度受け付けないための番号';
COMMENT ON COLUMN "工程検査データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "工程検査データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "工程検査データ"."更新日時" IS '最終更新日時（日本時間）。追記だけなので、作成日時と同じ';
COMMENT ON COLUMN "工程検査データ"."更新者" IS '最終更新した利用者のログイン ID';

-- 数は持たず、受払の合計から導く。受払を足すときに行を押さえるので、更新の権限を残す。
CREATE TABLE "在庫情報" (
    "ID" SERIAL PRIMARY KEY,
    "場所コード" VARCHAR(20) NOT NULL,
    "品目コード" VARCHAR(20) NOT NULL,
    "作業指示番号" VARCHAR(20),
    "在庫開始日" DATE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_在庫_場所_品目_作業指示" UNIQUE NULLS NOT DISTINCT ("場所コード", "品目コード", "作業指示番号"),
    CONSTRAINT "FK_在庫_場所" FOREIGN KEY ("場所コード") REFERENCES "場所マスタ" ("場所コード"),
    CONSTRAINT "FK_在庫_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "FK_在庫_作業指示" FOREIGN KEY ("作業指示番号") REFERENCES "作業指示データ" ("作業指示番号")
);
COMMENT ON TABLE "在庫情報" IS '在庫を数える単位。場所と製品とロットの組 [no-delete]';
COMMENT ON COLUMN "在庫情報"."ID" IS '連番';
COMMENT ON COLUMN "在庫情報"."場所コード" IS '在庫を置く場所';
COMMENT ON COLUMN "在庫情報"."品目コード" IS '在庫の製品';
COMMENT ON COLUMN "在庫情報"."作業指示番号" IS '在庫のロット。ロットを持たない製品では空';
COMMENT ON COLUMN "在庫情報"."在庫開始日" IS '最初に入庫した日';
COMMENT ON COLUMN "在庫情報"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "在庫情報"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "在庫情報"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "在庫情報"."更新者" IS '最終更新した利用者のログイン ID';
CREATE TRIGGER "TR_在庫_変更履歴" AFTER UPDATE ON "在庫情報"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('ID');

CREATE TABLE "受注引当データ" (
    "ID" SERIAL PRIMARY KEY,
    "受注明細ID" INTEGER NOT NULL,
    "在庫ID" INTEGER NOT NULL,
    "引当数量" DECIMAL(15,2) NOT NULL,
    "引当契機" "引当契機" NOT NULL,
    "引当要求ID" UUID NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_受注引当_引当要求ID" UNIQUE ("引当要求ID"),
    CONSTRAINT "FK_受注引当_受注明細" FOREIGN KEY ("受注明細ID") REFERENCES "受注明細データ" ("ID"),
    CONSTRAINT "FK_受注引当_在庫" FOREIGN KEY ("在庫ID") REFERENCES "在庫情報" ("ID"),
    CONSTRAINT "CK_受注引当_引当数量" CHECK ("引当数量" > 0)
);
CREATE INDEX "IDX_受注引当_受注明細ID" ON "受注引当データ" ("受注明細ID");
COMMENT ON TABLE "受注引当データ" IS '在庫を受注明細に割り当てた記録。残りの数は受払から導く [append-only]';
COMMENT ON COLUMN "受注引当データ"."ID" IS '連番';
COMMENT ON COLUMN "受注引当データ"."受注明細ID" IS '割り当てた先の受注明細';
COMMENT ON COLUMN "受注引当データ"."在庫ID" IS '割り当てた在庫';
COMMENT ON COLUMN "受注引当データ"."引当数量" IS '割り当てた数';
COMMENT ON COLUMN "受注引当データ"."引当契機" IS '人が割り当てたか、検査の登録で割り当てたか';
COMMENT ON COLUMN "受注引当データ"."引当要求ID" IS '同じ引当を 2 度受け付けないための番号';
COMMENT ON COLUMN "受注引当データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "受注引当データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "受注引当データ"."更新日時" IS '最終更新日時（日本時間）。追記だけなので、作成日時と同じ';
COMMENT ON COLUMN "受注引当データ"."更新者" IS '最終更新した利用者のログイン ID';

-- 出荷明細への参照は 1-6-1、在庫調整への参照は 28 で足す。
CREATE TABLE "在庫受払データ" (
    "ID" SERIAL PRIMARY KEY,
    "在庫ID" INTEGER NOT NULL,
    "受払連番" INTEGER NOT NULL,
    "受払区分" "受払区分" NOT NULL,
    "在庫増減数" DECIMAL(15,2) NOT NULL,
    "引当増減数" DECIMAL(15,2) NOT NULL,
    "受払日時" TIMESTAMP NOT NULL,
    "受注引当ID" INTEGER,
    "工程検査番号" VARCHAR(20),
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "UK_在庫受払_在庫ID_受払連番" UNIQUE ("在庫ID", "受払連番"),
    CONSTRAINT "UK_在庫受払_工程検査番号" UNIQUE ("工程検査番号"),
    CONSTRAINT "FK_在庫受払_在庫" FOREIGN KEY ("在庫ID") REFERENCES "在庫情報" ("ID"),
    CONSTRAINT "FK_在庫受払_受注引当" FOREIGN KEY ("受注引当ID") REFERENCES "受注引当データ" ("ID"),
    CONSTRAINT "FK_在庫受払_工程検査" FOREIGN KEY ("工程検査番号") REFERENCES "工程検査データ" ("工程検査番号"),
    CONSTRAINT "CK_在庫受払_受払連番" CHECK ("受払連番" >= 1),
    CONSTRAINT "CK_在庫受払_増減" CHECK (CASE "受払区分"
        WHEN '検査入庫' THEN "在庫増減数" > 0 AND "引当増減数" = 0
        WHEN '引当' THEN "在庫増減数" = 0 AND "引当増減数" > 0
        WHEN '引当解除' THEN "在庫増減数" = 0 AND "引当増減数" < 0
        WHEN '出荷' THEN "在庫増減数" < 0 AND "引当増減数" = "在庫増減数"
        WHEN '棚卸調整' THEN "在庫増減数" <> 0 AND "引当増減数" = 0
    END),
    CONSTRAINT "CK_在庫受払_参照" CHECK (
        ("受払区分" = '検査入庫') = ("工程検査番号" IS NOT NULL)
        AND ("受払区分" IN ('引当', '引当解除', '出荷')) = ("受注引当ID" IS NOT NULL))
);
CREATE INDEX "IDX_在庫受払_受払日時" ON "在庫受払データ" ("受払日時");
CREATE INDEX "IDX_在庫受払_受注引当ID" ON "在庫受払データ" ("受注引当ID");
COMMENT ON TABLE "在庫受払データ" IS '在庫と引当の増減の記録 [append-only]';
COMMENT ON COLUMN "在庫受払データ"."ID" IS '連番';
COMMENT ON COLUMN "在庫受払データ"."在庫ID" IS '増減した在庫';
COMMENT ON COLUMN "在庫受払データ"."受払連番" IS '同じ在庫の中の連番';
COMMENT ON COLUMN "在庫受払データ"."受払区分" IS '増減の理由';
COMMENT ON COLUMN "在庫受払データ"."在庫増減数" IS '在庫の数の増減。引当と引当解除では 0';
COMMENT ON COLUMN "在庫受払データ"."引当増減数" IS '引当済の数の増減。検査入庫と棚卸調整では 0';
COMMENT ON COLUMN "在庫受払データ"."受払日時" IS '増減した日時（日本時間）';
COMMENT ON COLUMN "在庫受払データ"."受注引当ID" IS '引当、引当解除、出荷のもとになった引当';
COMMENT ON COLUMN "在庫受払データ"."工程検査番号" IS '入庫のもとになった検査';
COMMENT ON COLUMN "在庫受払データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "在庫受払データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "在庫受払データ"."更新日時" IS '最終更新日時（日本時間）。追記だけなので、作成日時と同じ';
COMMENT ON COLUMN "在庫受払データ"."更新者" IS '最終更新した利用者のログイン ID';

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

INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('INSPECTION', '工程検査番号', 'IN', 'MONTHLY', 4, 'system', 'system');
