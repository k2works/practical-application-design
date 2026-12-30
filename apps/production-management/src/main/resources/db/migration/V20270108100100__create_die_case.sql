-- 金型製作案件（US-46〜49）。
INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('DIE_CASE', '金型製作の案件番号', 'DC', 'MONTHLY', 4, 'system', 'system');
INSERT INTO "採番マスタ" ("採番コード", "採番名", "プレフィックス", "採番形式", "桁数", "作成者", "更新者") VALUES
    ('DIE', '金型コード', 'DIE', 'SEQUENTIAL', 4, 'system', 'system')
ON CONFLICT ("採番コード") DO NOTHING;

CREATE TABLE "金型製作案件データ" (
    "案件番号" VARCHAR(20) PRIMARY KEY,
    "取引先コード" VARCHAR(20) NOT NULL,
    "製品名" VARCHAR(100) NOT NULL,
    "デザイン図" VARCHAR(100) NOT NULL,
    "受領日" DATE NOT NULL,
    "希望納期" DATE NOT NULL,
    "状態" VARCHAR(10) DEFAULT '受付' NOT NULL,
    "品質確認日" DATE,
    "金型コード" VARCHAR(20),
    "品目コード" VARCHAR(20),
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_金型案件_取引先" FOREIGN KEY ("取引先コード") REFERENCES "取引先マスタ" ("取引先コード"),
    CONSTRAINT "FK_金型案件_金型" FOREIGN KEY ("金型コード") REFERENCES "金型マスタ" ("金型コード"),
    CONSTRAINT "FK_金型案件_品目" FOREIGN KEY ("品目コード") REFERENCES "品目マスタ" ("品目コード"),
    CONSTRAINT "CK_金型案件_状態" CHECK ("状態" IN ('受付', '仕様確認中', '設計中', '製作中', '試作確認中', '完了', '中止')),
    CONSTRAINT "CK_金型案件_納期" CHECK ("希望納期" >= "受領日")
);
COMMENT ON TABLE "金型製作案件データ" IS '金型製作の案件 [no-delete]';
COMMENT ON COLUMN "金型製作案件データ"."案件番号" IS 'DC- と年月と連番';
COMMENT ON COLUMN "金型製作案件データ"."取引先コード" IS '発注元';
COMMENT ON COLUMN "金型製作案件データ"."製品名" IS '対象の製品の名前。新しい製品は仮の名前';
COMMENT ON COLUMN "金型製作案件データ"."デザイン図" IS '図面の番号やファイル名';
COMMENT ON COLUMN "金型製作案件データ"."受領日" IS 'デザイン図を受けた日';
COMMENT ON COLUMN "金型製作案件データ"."希望納期" IS '発注元の希望';
COMMENT ON COLUMN "金型製作案件データ"."状態" IS '受付から完了・中止まで';
COMMENT ON COLUMN "金型製作案件データ"."品質確認日" IS '試作を承認した日';
COMMENT ON COLUMN "金型製作案件データ"."金型コード" IS '台帳に登録した金型';
COMMENT ON COLUMN "金型製作案件データ"."品目コード" IS '量産する製品';
COMMENT ON COLUMN "金型製作案件データ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "金型製作案件データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "金型製作案件データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "金型製作案件データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "金型製作案件データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_金型案件_変更履歴" AFTER UPDATE ON "金型製作案件データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('案件番号');

CREATE TABLE "案件工程データ" (
    "案件番号" VARCHAR(20) NOT NULL,
    "工程" VARCHAR(10) NOT NULL,
    "予定日" DATE,
    "担当者コード" VARCHAR(20),
    "実績日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_案件工程" PRIMARY KEY ("案件番号", "工程"),
    CONSTRAINT "FK_案件工程_案件" FOREIGN KEY ("案件番号") REFERENCES "金型製作案件データ" ("案件番号"),
    CONSTRAINT "FK_案件工程_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "CK_案件工程_工程" CHECK ("工程" IN ('設計', '部品加工', '組立', '仕上', '試作'))
);
COMMENT ON TABLE "案件工程データ" IS '案件の工程ごとの予定と実績 [no-delete]';
COMMENT ON COLUMN "案件工程データ"."案件番号" IS '案件';
COMMENT ON COLUMN "案件工程データ"."工程" IS '設計、部品加工、組立、仕上、試作';
COMMENT ON COLUMN "案件工程データ"."予定日" IS '終える予定の日';
COMMENT ON COLUMN "案件工程データ"."担当者コード" IS '担当する人';
COMMENT ON COLUMN "案件工程データ"."実績日" IS '終えた日';
COMMENT ON COLUMN "案件工程データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "案件工程データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "案件工程データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "案件工程データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TRIGGER "TR_案件工程_変更履歴" AFTER UPDATE ON "案件工程データ"
    FOR EACH ROW EXECUTE FUNCTION "変更履歴を残す"('案件番号', '工程');

CREATE TABLE "案件記録データ" (
    "ID" SERIAL PRIMARY KEY,
    "案件番号" VARCHAR(20) NOT NULL,
    "区分" VARCHAR(10) NOT NULL,
    "日付" DATE NOT NULL,
    "内容" VARCHAR(500) NOT NULL,
    "発生元" VARCHAR(10),
    "工程" VARCHAR(10),
    "追加日数" INTEGER,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_案件記録_案件" FOREIGN KEY ("案件番号") REFERENCES "金型製作案件データ" ("案件番号"),
    CONSTRAINT "CK_案件記録_区分" CHECK ("区分" IN ('仕様確定', '設計変更', '試作承認', '試作不承認')),
    CONSTRAINT "CK_案件記録_追加日数" CHECK ("追加日数" BETWEEN 0 AND 999)
);
CREATE INDEX "IDX_案件記録_案件番号" ON "案件記録データ" ("案件番号");
COMMENT ON TABLE "案件記録データ" IS '仕様の確定、設計変更、試作確認の記録 [append-only]';
COMMENT ON COLUMN "案件記録データ"."ID" IS '連番';
COMMENT ON COLUMN "案件記録データ"."案件番号" IS '案件';
COMMENT ON COLUMN "案件記録データ"."区分" IS '仕様確定、設計変更、試作承認、試作不承認';
COMMENT ON COLUMN "案件記録データ"."日付" IS '確定した日、変更した日、確認した日';
COMMENT ON COLUMN "案件記録データ"."内容" IS '決まったこと、変えたこと、指摘';
COMMENT ON COLUMN "案件記録データ"."発生元" IS '設計変更の発生元';
COMMENT ON COLUMN "案件記録データ"."工程" IS '影響する工程';
COMMENT ON COLUMN "案件記録データ"."追加日数" IS '追加でかかる日数';
COMMENT ON COLUMN "案件記録データ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "案件記録データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "案件記録データ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "案件記録データ"."更新者" IS '最終更新した利用者のログイン ID';
