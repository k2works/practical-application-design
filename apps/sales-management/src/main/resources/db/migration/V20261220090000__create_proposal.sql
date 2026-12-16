-- 提案の記録（データモデル 6 章）。提案と反応は追記だけで、更新しない。反応は後から追記し、最後の追記が現在の反応。

CREATE TABLE "提案履歴データ" (
    "ID" SERIAL PRIMARY KEY,
    "提案番号" VARCHAR(20) NOT NULL UNIQUE,
    "提案日時" TIMESTAMP NOT NULL,
    "顧客コード" VARCHAR(10) NOT NULL,
    "顧客枝番" VARCHAR(2) NOT NULL,
    "担当者コード" VARCHAR(10) NOT NULL REFERENCES "社員マスタ" ("社員コード"),
    "調理法" VARCHAR(50),
    "店頭販売番号" VARCHAR(20) REFERENCES "店頭販売データ" ("店頭販売番号"),
    "記録要求ID" UUID NOT NULL UNIQUE,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("顧客コード", "顧客枝番") REFERENCES "顧客マスタ" ("取引先コード", "顧客枝番")
);
COMMENT ON TABLE "提案履歴データ" IS '来店客への提案。顧客は必須 [append-only]';
COMMENT ON COLUMN "提案履歴データ"."ID" IS '連番';
COMMENT ON COLUMN "提案履歴データ"."提案番号" IS '採番した番号';
COMMENT ON COLUMN "提案履歴データ"."提案日時" IS '提案を記録した日時';
COMMENT ON COLUMN "提案履歴データ"."顧客コード" IS '提案した顧客';
COMMENT ON COLUMN "提案履歴データ"."顧客枝番" IS '顧客の枝番';
COMMENT ON COLUMN "提案履歴データ"."担当者コード" IS '提案した社員';
COMMENT ON COLUMN "提案履歴データ"."調理法" IS '定型から選んだ、または自由入力した調理法。なければ空';
COMMENT ON COLUMN "提案履歴データ"."店頭販売番号" IS '引き継いだ販売の番号。購入なしの提案は空。他のコンテキストの表は読まないので、ID ではなく番号で持つ';
COMMENT ON COLUMN "提案履歴データ"."記録要求ID" IS '端末が記録の操作ごとに発行する ID。二重送信を同じ提案として返す';
COMMENT ON COLUMN "提案履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "提案履歴データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "提案履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "提案履歴データ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "提案商品明細" (
    "ID" SERIAL PRIMARY KEY,
    "提案ID" INTEGER NOT NULL REFERENCES "提案履歴データ" ("ID"),
    "商品コード" VARCHAR(20) NOT NULL REFERENCES "商品マスタ" ("商品コード"),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("提案ID", "商品コード")
);
COMMENT ON TABLE "提案商品明細" IS '提案した商品 [append-only]';
COMMENT ON COLUMN "提案商品明細"."ID" IS '連番';
COMMENT ON COLUMN "提案商品明細"."提案ID" IS '提案';
COMMENT ON COLUMN "提案商品明細"."商品コード" IS '提案した商品';
COMMENT ON COLUMN "提案商品明細"."作成日時" IS '作成日時';
COMMENT ON COLUMN "提案商品明細"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "提案商品明細"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "提案商品明細"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "提案反応データ" (
    "ID" SERIAL PRIMARY KEY,
    "提案ID" INTEGER NOT NULL REFERENCES "提案履歴データ" ("ID"),
    "反応連番" INTEGER NOT NULL CHECK ("反応連番" >= 1),
    "反応" VARCHAR(10) NOT NULL CHECK ("反応" IN ('喜んだ', 'ふつう', '合わなかった', '未確認')),
    "メモ" VARCHAR(200),
    "反応日時" TIMESTAMP NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    UNIQUE ("提案ID", "反応連番")
);
COMMENT ON TABLE "提案反応データ" IS '提案への反応。追記し、反応連番が最大の行が現在の反応 [append-only]';
COMMENT ON COLUMN "提案反応データ"."ID" IS '連番';
COMMENT ON COLUMN "提案反応データ"."提案ID" IS '提案';
COMMENT ON COLUMN "提案反応データ"."反応連番" IS '提案ごとの追記の順。最初の反応が 1';
COMMENT ON COLUMN "提案反応データ"."反応" IS '喜んだ、ふつう、合わなかった、未確認';
COMMENT ON COLUMN "提案反応データ"."メモ" IS '一言メモ。個人情報は書かない';
COMMENT ON COLUMN "提案反応データ"."反応日時" IS '反応を記録した日時';
COMMENT ON COLUMN "提案反応データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "提案反応データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "提案反応データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "提案反応データ"."更新者" IS '最終更新した利用者のログイン ID';
