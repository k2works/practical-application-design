-- 仕訳と月次の残高（データモデル 5 章）。取込の列は、取込データの表と一緒に US-13 で足す。
-- 確定した仕訳の変更を拒否するトリガーは、Bolt 6-2 で足す。

CREATE TABLE "仕訳" (
    "ID" SERIAL PRIMARY KEY,
    "仕訳番号" VARCHAR(15) UNIQUE,
    "起票日" DATE NOT NULL,
    "入力日" DATE NOT NULL,
    "決算期" INTEGER NOT NULL,
    "月度" SMALLINT NOT NULL,
    "仕訳区分" "仕訳区分" NOT NULL,
    "仕訳状態" "仕訳状態" NOT NULL,
    "摘要" VARCHAR(200) NOT NULL,
    "赤伝フラグ" SMALLINT DEFAULT 0 NOT NULL CHECK ("赤伝フラグ" IN (0, 1)),
    "決算仕訳フラグ" SMALLINT NOT NULL CHECK ("決算仕訳フラグ" IN (0, 1)),
    "保存要求ID" VARCHAR(36) UNIQUE,
    "確定要求ID" VARCHAR(36) UNIQUE,
    "確定要求ハッシュ" CHAR(64),
    "入力者ID" INTEGER NOT NULL REFERENCES "利用者マスタ" ("利用者ID"),
    "確定者ID" INTEGER REFERENCES "利用者マスタ" ("利用者ID"),
    "確定日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("決算期", "月度") REFERENCES "会計期間マスタ" ("決算期", "月度"),
    CHECK (("仕訳状態" = '下書き' AND "仕訳番号" IS NULL AND "確定者ID" IS NULL AND "確定日時" IS NULL)
        OR ("仕訳状態" = '確定' AND "仕訳番号" IS NOT NULL AND "確定者ID" IS NOT NULL AND "確定日時" IS NOT NULL)),
    CHECK ("確定要求ID" IS NULL OR "確定要求ハッシュ" IS NOT NULL),
    CHECK (("仕訳区分" IN ('通常', '取込', '償却', '期首残高') AND "決算仕訳フラグ" = 0)
        OR ("仕訳区分" IN ('決算整理', '年次') AND "決算仕訳フラグ" = 1)
        OR "仕訳区分" = '訂正')
);
CREATE INDEX "仕訳_起票日" ON "仕訳" ("起票日");
CREATE INDEX "仕訳_会計期間" ON "仕訳" ("決算期", "月度", "仕訳状態");
CREATE INDEX "仕訳_仕訳区分" ON "仕訳" ("仕訳区分");
COMMENT ON TABLE "仕訳" IS '仕訳の頭。確定した行は変更しない';
COMMENT ON COLUMN "仕訳"."ID" IS '連番';
COMMENT ON COLUMN "仕訳"."仕訳番号" IS '確定時に付ける年度ごとの連番';
COMMENT ON COLUMN "仕訳"."起票日" IS '会計上の取引日';
COMMENT ON COLUMN "仕訳"."入力日" IS '入力した日';
COMMENT ON COLUMN "仕訳"."決算期" IS '起票日の会計期間の決算期';
COMMENT ON COLUMN "仕訳"."月度" IS '起票日の会計期間の月度';
COMMENT ON COLUMN "仕訳"."仕訳区分" IS '仕訳の区分';
COMMENT ON COLUMN "仕訳"."仕訳状態" IS '下書き、確定';
COMMENT ON COLUMN "仕訳"."摘要" IS '取引の内容';
COMMENT ON COLUMN "仕訳"."赤伝フラグ" IS '1 は貸借を逆にした打ち消し';
COMMENT ON COLUMN "仕訳"."決算仕訳フラグ" IS '1 は決算の仕訳。訂正は元の仕訳の値を引き継ぐ';
COMMENT ON COLUMN "仕訳"."保存要求ID" IS '下書きの保存の要求。同じ値の再送は作成済みの下書きを返す';
COMMENT ON COLUMN "仕訳"."確定要求ID" IS '確定の要求。同じ値の再送は記録済みの結果を返す';
COMMENT ON COLUMN "仕訳"."確定要求ハッシュ" IS '確定の要求の内容の SHA-256';
COMMENT ON COLUMN "仕訳"."入力者ID" IS '入力した利用者';
COMMENT ON COLUMN "仕訳"."確定者ID" IS '確定した利用者';
COMMENT ON COLUMN "仕訳"."確定日時" IS '確定した日時';
COMMENT ON COLUMN "仕訳"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "仕訳"."作成日時" IS '作成日時';
COMMENT ON COLUMN "仕訳"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "仕訳"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "仕訳"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "仕訳明細" (
    "仕訳ID" INTEGER NOT NULL REFERENCES "仕訳" ("ID") ON DELETE CASCADE,
    "仕訳行番号" SMALLINT NOT NULL CHECK ("仕訳行番号" >= 1),
    "行摘要" VARCHAR(200),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("仕訳ID", "仕訳行番号")
);
COMMENT ON TABLE "仕訳明細" IS '仕訳の行';
COMMENT ON COLUMN "仕訳明細"."仕訳ID" IS '仕訳';
COMMENT ON COLUMN "仕訳明細"."仕訳行番号" IS '1 からの連番';
COMMENT ON COLUMN "仕訳明細"."行摘要" IS '行の内容';
COMMENT ON COLUMN "仕訳明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "仕訳明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "仕訳明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "仕訳明細"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "仕訳貸借明細" (
    "仕訳ID" INTEGER NOT NULL,
    "仕訳行番号" SMALLINT NOT NULL,
    "仕訳行貸借区分" "仕訳行貸借区分" NOT NULL,
    "勘定科目コード" VARCHAR(5) NOT NULL REFERENCES "勘定科目マスタ" ("勘定科目コード"),
    "取引先コード" VARCHAR(10) REFERENCES "取引先マスタ" ("取引先コード"),
    "製品コード" VARCHAR(10) REFERENCES "製品マスタ" ("製品コード"),
    "仕訳金額" DECIMAL(14,0) NOT NULL CHECK ("仕訳金額" > 0),
    "課税取引コード" VARCHAR(2) NOT NULL REFERENCES "課税取引マスタ" ("課税取引コード"),
    "消費税率" SMALLINT NOT NULL,
    "控除割合" SMALLINT,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("仕訳ID", "仕訳行番号", "仕訳行貸借区分"),
    FOREIGN KEY ("仕訳ID", "仕訳行番号") REFERENCES "仕訳明細" ("仕訳ID", "仕訳行番号") ON DELETE CASCADE
);
CREATE INDEX "仕訳貸借明細_勘定科目" ON "仕訳貸借明細" ("勘定科目コード");
CREATE INDEX "仕訳貸借明細_製品" ON "仕訳貸借明細" ("製品コード");
CREATE INDEX "仕訳貸借明細_取引先" ON "仕訳貸借明細" ("取引先コード");
COMMENT ON TABLE "仕訳貸借明細" IS '仕訳の行の借方または貸方';
COMMENT ON COLUMN "仕訳貸借明細"."仕訳ID" IS '仕訳';
COMMENT ON COLUMN "仕訳貸借明細"."仕訳行番号" IS '仕訳の行';
COMMENT ON COLUMN "仕訳貸借明細"."仕訳行貸借区分" IS '借方、貸方';
COMMENT ON COLUMN "仕訳貸借明細"."勘定科目コード" IS '勘定科目';
COMMENT ON COLUMN "仕訳貸借明細"."取引先コード" IS '取引先';
COMMENT ON COLUMN "仕訳貸借明細"."製品コード" IS '製品';
COMMENT ON COLUMN "仕訳貸借明細"."仕訳金額" IS '円。1 以上';
COMMENT ON COLUMN "仕訳貸借明細"."課税取引コード" IS '税区分';
COMMENT ON COLUMN "仕訳貸借明細"."消費税率" IS '記帳した時点の税率（%）';
COMMENT ON COLUMN "仕訳貸借明細"."控除割合" IS '記帳した時点の控除の割合（%）';
COMMENT ON COLUMN "仕訳貸借明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "仕訳貸借明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "仕訳貸借明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "仕訳貸借明細"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "月次勘定科目残高" (
    "決算期" INTEGER NOT NULL,
    "月度" SMALLINT NOT NULL,
    "勘定科目コード" VARCHAR(5) NOT NULL REFERENCES "勘定科目マスタ" ("勘定科目コード"),
    "取引先コード" VARCHAR(10) DEFAULT '' NOT NULL,
    "製品コード" VARCHAR(10) DEFAULT '' NOT NULL,
    "決算仕訳フラグ" SMALLINT NOT NULL CHECK ("決算仕訳フラグ" IN (0, 1)),
    "月初残高" DECIMAL(15,0),
    "借方金額" DECIMAL(15,0) DEFAULT 0 NOT NULL,
    "貸方金額" DECIMAL(15,0) DEFAULT 0 NOT NULL,
    "月末残高" DECIMAL(15,0),
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("決算期", "月度", "勘定科目コード", "取引先コード", "製品コード", "決算仕訳フラグ"),
    FOREIGN KEY ("決算期", "月度") REFERENCES "会計期間マスタ" ("決算期", "月度")
);
CREATE INDEX "月次勘定科目残高_勘定科目" ON "月次勘定科目残高" ("勘定科目コード");
COMMENT ON TABLE "月次勘定科目残高" IS '確定した仕訳から導ける月ごとの残高 [no-delete]';
COMMENT ON COLUMN "月次勘定科目残高"."決算期" IS '会計期間の決算期';
COMMENT ON COLUMN "月次勘定科目残高"."月度" IS '会計期間の月度';
COMMENT ON COLUMN "月次勘定科目残高"."勘定科目コード" IS '勘定科目';
COMMENT ON COLUMN "月次勘定科目残高"."取引先コード" IS '取引先。なければ空文字';
COMMENT ON COLUMN "月次勘定科目残高"."製品コード" IS '製品。なければ空文字';
COMMENT ON COLUMN "月次勘定科目残高"."決算仕訳フラグ" IS '仕訳の決算仕訳フラグ';
COMMENT ON COLUMN "月次勘定科目残高"."月初残高" IS '締めた期間の月初残高。未締めは NULL';
COMMENT ON COLUMN "月次勘定科目残高"."借方金額" IS '借方の合計';
COMMENT ON COLUMN "月次勘定科目残高"."貸方金額" IS '貸方の合計';
COMMENT ON COLUMN "月次勘定科目残高"."月末残高" IS '締めた期間の月末残高。未締めは NULL';
COMMENT ON COLUMN "月次勘定科目残高"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "月次勘定科目残高"."作成日時" IS '作成日時';
COMMENT ON COLUMN "月次勘定科目残高"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "月次勘定科目残高"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "月次勘定科目残高"."更新者" IS '最終更新した利用者のログイン ID';
