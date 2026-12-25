-- 利用者、勘定科目と税区分、会計年度と会計期間、製品と取引先、採番（データモデル 4 章、7.1）。
-- 製品と取引先は、仕訳貸借明細の外部キーのために先に作る（登録は IT3）。

CREATE TABLE "利用者マスタ" (
    "利用者ID" SERIAL PRIMARY KEY,
    "ログインID" VARCHAR(50) NOT NULL UNIQUE,
    "利用者名" VARCHAR(100) NOT NULL,
    "連絡先" VARCHAR(255),
    "役割" "役割" NOT NULL,
    "パスワードハッシュ" VARCHAR(200) NOT NULL,
    "利用者状態" "利用者状態" NOT NULL,
    "停止日時" TIMESTAMP,
    "初回設定済" BOOLEAN DEFAULT FALSE NOT NULL,
    "連続失敗回数" INTEGER DEFAULT 0 NOT NULL,
    "ロック日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "利用者マスタ" IS 'ログインするアカウント [no-delete]';
COMMENT ON COLUMN "利用者マスタ"."利用者ID" IS '連番';
COMMENT ON COLUMN "利用者マスタ"."ログインID" IS 'ログインに使う ID';
COMMENT ON COLUMN "利用者マスタ"."利用者名" IS '氏名';
COMMENT ON COLUMN "利用者マスタ"."連絡先" IS 'メールアドレスなどの連絡先';
COMMENT ON COLUMN "利用者マスタ"."役割" IS '1 人に 1 つの役割';
COMMENT ON COLUMN "利用者マスタ"."パスワードハッシュ" IS 'パスワードのハッシュ。! は未設定';
COMMENT ON COLUMN "利用者マスタ"."利用者状態" IS '有効、停止';
COMMENT ON COLUMN "利用者マスタ"."停止日時" IS '停止した日時';
COMMENT ON COLUMN "利用者マスタ"."初回設定済" IS '本人がパスワードを設定したか';
COMMENT ON COLUMN "利用者マスタ"."連続失敗回数" IS 'ログインに続けて失敗した回数';
COMMENT ON COLUMN "利用者マスタ"."ロック日時" IS 'ロックした日時';
COMMENT ON COLUMN "利用者マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "利用者マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "利用者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "利用者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "課税取引マスタ" (
    "課税取引コード" VARCHAR(2) PRIMARY KEY,
    "課税取引名" VARCHAR(100) NOT NULL,
    "消費税区分" "消費税区分" NOT NULL,
    "取引種別" "取引種別" NOT NULL,
    "税率" SMALLINT NOT NULL CHECK ("税率" >= 0),
    "控除割合" SMALLINT CHECK ("控除割合" BETWEEN 0 AND 100),
    "表示順" INTEGER NOT NULL,
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK (("消費税区分" = '課税' AND "控除割合" IS NOT NULL) OR ("消費税区分" <> '課税' AND "控除割合" IS NULL))
);
COMMENT ON TABLE "課税取引マスタ" IS '税区分の唯一の一覧 [no-delete]';
COMMENT ON COLUMN "課税取引マスタ"."課税取引コード" IS '税区分のコード';
COMMENT ON COLUMN "課税取引マスタ"."課税取引名" IS '税区分の名称';
COMMENT ON COLUMN "課税取引マスタ"."消費税区分" IS '課税、非課税、免税、不課税、対象外';
COMMENT ON COLUMN "課税取引マスタ"."取引種別" IS '売上、仕入、対象外';
COMMENT ON COLUMN "課税取引マスタ"."税率" IS '税率（%）';
COMMENT ON COLUMN "課税取引マスタ"."控除割合" IS '仕入税額控除の割合（%）';
COMMENT ON COLUMN "課税取引マスタ"."表示順" IS '一覧の並び';
COMMENT ON COLUMN "課税取引マスタ"."有効" IS '使えるか。無効にしても過去の記録は残る';
COMMENT ON COLUMN "課税取引マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "課税取引マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "課税取引マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "課税取引マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "勘定科目マスタ" (
    "勘定科目コード" VARCHAR(5) PRIMARY KEY,
    "勘定科目名" VARCHAR(100) NOT NULL,
    "勘定科目略名" VARCHAR(50) NOT NULL,
    "勘定科目カナ" VARCHAR(100),
    "BSPL区分" "BSPL区分" NOT NULL,
    "貸借区分" "貸借区分" NOT NULL,
    "取引要素区分" "取引要素区分" NOT NULL,
    "集計区分" "集計区分" NOT NULL,
    "費用区分" "費用区分",
    "取引先必須" BOOLEAN DEFAULT FALSE NOT NULL,
    "課税取引コード" VARCHAR(2) REFERENCES "課税取引マスタ" ("課税取引コード"),
    "表示順" INTEGER NOT NULL,
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK (("取引要素区分" = '費用' AND "費用区分" IS NOT NULL) OR ("取引要素区分" <> '費用' AND "費用区分" IS NULL)),
    CHECK (("BSPL区分" = 'BS' AND "取引要素区分" IN ('資産', '負債', '資本'))
        OR ("BSPL区分" = 'PL' AND "取引要素区分" IN ('収益', '費用'))),
    CHECK (("貸借区分" = '借方' AND "取引要素区分" IN ('資産', '費用'))
        OR ("貸借区分" = '貸方' AND "取引要素区分" IN ('負債', '資本', '収益')))
);
CREATE INDEX "勘定科目マスタ_区分" ON "勘定科目マスタ" ("BSPL区分", "取引要素区分", "集計区分");
COMMENT ON TABLE "勘定科目マスタ" IS '勘定科目 [no-delete]';
COMMENT ON COLUMN "勘定科目マスタ"."勘定科目コード" IS '5 桁の数字。先頭が大分類';
COMMENT ON COLUMN "勘定科目マスタ"."勘定科目名" IS '名称';
COMMENT ON COLUMN "勘定科目マスタ"."勘定科目略名" IS '略名';
COMMENT ON COLUMN "勘定科目マスタ"."勘定科目カナ" IS '読み';
COMMENT ON COLUMN "勘定科目マスタ"."BSPL区分" IS '貸借対照表と損益計算書のどちらの科目か';
COMMENT ON COLUMN "勘定科目マスタ"."貸借区分" IS '通常の残高の側';
COMMENT ON COLUMN "勘定科目マスタ"."取引要素区分" IS '資産、負債、資本（純資産）、収益、費用';
COMMENT ON COLUMN "勘定科目マスタ"."集計区分" IS '仕訳に使えるのは計上科目だけ';
COMMENT ON COLUMN "勘定科目マスタ"."費用区分" IS '変動費、固定費、対象外。費用の科目だけが持つ';
COMMENT ON COLUMN "勘定科目マスタ"."取引先必須" IS '仕訳に取引先が必ず要るか';
COMMENT ON COLUMN "勘定科目マスタ"."課税取引コード" IS '税区分の初期値';
COMMENT ON COLUMN "勘定科目マスタ"."表示順" IS '財務諸表の並び';
COMMENT ON COLUMN "勘定科目マスタ"."有効" IS '使えるか。無効にしても過去の記録は残る';
COMMENT ON COLUMN "勘定科目マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "勘定科目マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "勘定科目マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "勘定科目マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "勘定科目マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "勘定科目構成マスタ" (
    "勘定科目コード" VARCHAR(5) PRIMARY KEY REFERENCES "勘定科目マスタ" ("勘定科目コード"),
    "勘定科目パス" VARCHAR(200) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
CREATE INDEX "勘定科目構成マスタ_パス" ON "勘定科目構成マスタ" ("勘定科目パス");
COMMENT ON TABLE "勘定科目構成マスタ" IS '勘定科目の階層 [no-delete]';
COMMENT ON COLUMN "勘定科目構成マスタ"."勘定科目コード" IS '勘定科目';
COMMENT ON COLUMN "勘定科目構成マスタ"."勘定科目パス" IS '上位からの科目コードを ~ で連結';
COMMENT ON COLUMN "勘定科目構成マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "勘定科目構成マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "勘定科目構成マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "勘定科目構成マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "会計年度マスタ" (
    "決算期" INTEGER PRIMARY KEY,
    "開始日" DATE NOT NULL UNIQUE,
    "終了日" DATE NOT NULL,
    "会計年度状態" "会計年度状態" NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK ("終了日" > "開始日")
);
COMMENT ON TABLE "会計年度マスタ" IS '会計年度 [no-delete]';
COMMENT ON COLUMN "会計年度マスタ"."決算期" IS '開始日の西暦年';
COMMENT ON COLUMN "会計年度マスタ"."開始日" IS '年度の開始日';
COMMENT ON COLUMN "会計年度マスタ"."終了日" IS '年度の終了日';
COMMENT ON COLUMN "会計年度マスタ"."会計年度状態" IS '稼働中、年次確定';
COMMENT ON COLUMN "会計年度マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "会計年度マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "会計年度マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "会計年度マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "会計年度マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "会計期間マスタ" (
    "決算期" INTEGER NOT NULL REFERENCES "会計年度マスタ" ("決算期"),
    "月度" SMALLINT NOT NULL CHECK ("月度" BETWEEN 1 AND 12),
    "開始日" DATE NOT NULL,
    "終了日" DATE NOT NULL,
    "会計期間状態" "会計期間状態" NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("決算期", "月度"),
    CHECK ("終了日" > "開始日")
);
COMMENT ON TABLE "会計期間マスタ" IS '月次の会計期間 [no-delete]';
COMMENT ON COLUMN "会計期間マスタ"."決算期" IS '会計年度';
COMMENT ON COLUMN "会計期間マスタ"."月度" IS '年度の何か月目か。開始月が 1';
COMMENT ON COLUMN "会計期間マスタ"."開始日" IS '期間の開始日';
COMMENT ON COLUMN "会計期間マスタ"."終了日" IS '期間の終了日';
COMMENT ON COLUMN "会計期間マスタ"."会計期間状態" IS '記帳可、締め申請中、締め済、年次確定';
COMMENT ON COLUMN "会計期間マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "会計期間マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "会計期間マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "会計期間マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "会計期間マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "製品系列マスタ" (
    "製品系列コード" VARCHAR(10) PRIMARY KEY,
    "製品系列名" VARCHAR(100) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "製品系列マスタ" IS '製品の系列 [no-delete]';
COMMENT ON COLUMN "製品系列マスタ"."製品系列コード" IS '製品系列コード';
COMMENT ON COLUMN "製品系列マスタ"."製品系列名" IS '名称';
COMMENT ON COLUMN "製品系列マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "製品系列マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "製品系列マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "製品系列マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "製品マスタ" (
    "製品コード" VARCHAR(10) PRIMARY KEY,
    "製品名" VARCHAR(100) NOT NULL,
    "製品系列コード" VARCHAR(10) NOT NULL REFERENCES "製品系列マスタ" ("製品系列コード"),
    "既定の課税取引コード" VARCHAR(2) REFERENCES "課税取引マスタ" ("課税取引コード"),
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "製品マスタ" IS '製品 [no-delete]';
COMMENT ON COLUMN "製品マスタ"."製品コード" IS '製品コード';
COMMENT ON COLUMN "製品マスタ"."製品名" IS '名称';
COMMENT ON COLUMN "製品マスタ"."製品系列コード" IS '製品系列';
COMMENT ON COLUMN "製品マスタ"."既定の課税取引コード" IS '売上の税区分の初期値';
COMMENT ON COLUMN "製品マスタ"."有効" IS '使えるか。無効にしても過去の記録は残る';
COMMENT ON COLUMN "製品マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "製品マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "製品マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "製品マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "製品マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "取引先マスタ" (
    "取引先コード" VARCHAR(10) PRIMARY KEY,
    "取引先名" VARCHAR(100) NOT NULL,
    "取引先名カナ" VARCHAR(100),
    "取引先区分" "取引先区分" NOT NULL,
    "適格請求書発行事業者登録番号" VARCHAR(14),
    "有効" BOOLEAN DEFAULT TRUE NOT NULL,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CHECK (CHAR_LENGTH("適格請求書発行事業者登録番号") = 14 AND "適格請求書発行事業者登録番号" LIKE 'T%'
        AND CHAR_LENGTH(TRANSLATE("適格請求書発行事業者登録番号", '0123456789', '')) = 1)
);
COMMENT ON TABLE "取引先マスタ" IS '取引先 [no-delete]';
COMMENT ON COLUMN "取引先マスタ"."取引先コード" IS '取引先コード';
COMMENT ON COLUMN "取引先マスタ"."取引先名" IS '名称';
COMMENT ON COLUMN "取引先マスタ"."取引先名カナ" IS '読み';
COMMENT ON COLUMN "取引先マスタ"."取引先区分" IS '取り扱い店、OEM 委託先、仕入先、その他';
COMMENT ON COLUMN "取引先マスタ"."適格請求書発行事業者登録番号" IS 'T と 13 桁の数字';
COMMENT ON COLUMN "取引先マスタ"."有効" IS '使えるか。無効にしても過去の記録は残る';
COMMENT ON COLUMN "取引先マスタ"."バージョン" IS '楽観ロックの版';
COMMENT ON COLUMN "取引先マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "取引先マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "取引先マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "取引先マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "採番マスタ" (
    "採番コード" VARCHAR(20) PRIMARY KEY,
    "採番名" VARCHAR(100) NOT NULL,
    "プレフィックス" VARCHAR(10) NOT NULL,
    "採番形式" VARCHAR(20) NOT NULL CHECK ("採番形式" IN ('SEQUENTIAL', 'YEARLY', 'MONTHLY')),
    "桁数" INTEGER NOT NULL CHECK ("桁数" > 0),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "採番マスタ" IS '番号の採番の定義 [no-delete]';
COMMENT ON COLUMN "採番マスタ"."採番コード" IS '採番の種類';
COMMENT ON COLUMN "採番マスタ"."採番名" IS '名称';
COMMENT ON COLUMN "採番マスタ"."プレフィックス" IS '番号の先頭の文字';
COMMENT ON COLUMN "採番マスタ"."採番形式" IS '連番を区切る単位';
COMMENT ON COLUMN "採番マスタ"."桁数" IS '連番の桁数';
COMMENT ON COLUMN "採番マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "採番マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "採番マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "採番マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "採番履歴データ" (
    "採番コード" VARCHAR(20) NOT NULL REFERENCES "採番マスタ" ("採番コード"),
    "採番キー" VARCHAR(10) NOT NULL,
    "最終番号" INTEGER NOT NULL CHECK ("最終番号" >= 0),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("採番コード", "採番キー")
);
COMMENT ON TABLE "採番履歴データ" IS '区切りごとの採番の最終番号 [no-delete]';
COMMENT ON COLUMN "採番履歴データ"."採番コード" IS '採番の種類';
COMMENT ON COLUMN "採番履歴データ"."採番キー" IS 'YEARLY は決算期、MONTHLY は年月';
COMMENT ON COLUMN "採番履歴データ"."最終番号" IS '最後に払い出した番号';
COMMENT ON COLUMN "採番履歴データ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "採番履歴データ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "採番履歴データ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "採番履歴データ"."更新者" IS '最終更新した利用者のログイン ID';
