-- 組織、利用者、顧客、商品分類、消費税率（データモデル 4 章）。

CREATE TABLE "部門マスタ" (
    "部門コード" VARCHAR(6) NOT NULL,
    "開始日" DATE NOT NULL,
    "終了日" DATE,
    "部門名" VARCHAR(100) NOT NULL,
    "組織階層" INTEGER NOT NULL,
    "部門パス" VARCHAR(500) NOT NULL,
    "最下層区分" BOOLEAN DEFAULT FALSE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("部門コード", "開始日")
);
COMMENT ON TABLE "部門マスタ" IS '部門。組織改正は開始日の違う行を追加する';
COMMENT ON COLUMN "部門マスタ"."部門コード" IS '部門コード';
COMMENT ON COLUMN "部門マスタ"."開始日" IS '適用開始日';
COMMENT ON COLUMN "部門マスタ"."終了日" IS '適用終了日';
COMMENT ON COLUMN "部門マスタ"."部門名" IS '部門名';
COMMENT ON COLUMN "部門マスタ"."組織階層" IS '本社を 1 とする階層';
COMMENT ON COLUMN "部門マスタ"."部門パス" IS '上位からの部門コードを ~ で連結';
COMMENT ON COLUMN "部門マスタ"."最下層区分" IS '下位の部門がないか';
COMMENT ON COLUMN "部門マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "部門マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "部門マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "部門マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "社員マスタ" (
    "社員コード" VARCHAR(10) PRIMARY KEY,
    "社員名" VARCHAR(100) NOT NULL,
    "社員名カナ" VARCHAR(100),
    "部門コード" VARCHAR(6) NOT NULL,
    "開始日" DATE NOT NULL,
    "雇用区分" VARCHAR(20),
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    FOREIGN KEY ("部門コード", "開始日") REFERENCES "部門マスタ" ("部門コード", "開始日")
);
COMMENT ON TABLE "社員マスタ" IS '社員';
COMMENT ON COLUMN "社員マスタ"."社員コード" IS '社員コード';
COMMENT ON COLUMN "社員マスタ"."社員名" IS '氏名';
COMMENT ON COLUMN "社員マスタ"."社員名カナ" IS '氏名の読み';
COMMENT ON COLUMN "社員マスタ"."部門コード" IS '所属の部門コード';
COMMENT ON COLUMN "社員マスタ"."開始日" IS '所属の部門の適用開始日';
COMMENT ON COLUMN "社員マスタ"."雇用区分" IS '雇用の区分';
COMMENT ON COLUMN "社員マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "社員マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "社員マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "社員マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者マスタ" (
    "利用者ID" SERIAL PRIMARY KEY,
    "ログインID" VARCHAR(50) NOT NULL UNIQUE,
    "社員コード" VARCHAR(10) NOT NULL UNIQUE REFERENCES "社員マスタ" ("社員コード"),
    "パスワードハッシュ" VARCHAR(200) NOT NULL,
    "利用者状態" "利用者状態" NOT NULL,
    "停止日時" TIMESTAMP,
    "初回設定済" BOOLEAN DEFAULT FALSE NOT NULL,
    "連続失敗回数" INTEGER DEFAULT 0 NOT NULL,
    "ロック日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "利用者マスタ" IS 'ログインするアカウント [no-delete]';
COMMENT ON COLUMN "利用者マスタ"."利用者ID" IS '連番';
COMMENT ON COLUMN "利用者マスタ"."ログインID" IS 'ログインに使う ID';
COMMENT ON COLUMN "利用者マスタ"."社員コード" IS '社員';
COMMENT ON COLUMN "利用者マスタ"."パスワードハッシュ" IS 'パスワードのハッシュ。! は未設定';
COMMENT ON COLUMN "利用者マスタ"."利用者状態" IS '有効か停止か';
COMMENT ON COLUMN "利用者マスタ"."停止日時" IS '停止した日時';
COMMENT ON COLUMN "利用者マスタ"."初回設定済" IS '初回のパスワード設定を終えたか';
COMMENT ON COLUMN "利用者マスタ"."連続失敗回数" IS 'ログインの連続失敗回数';
COMMENT ON COLUMN "利用者マスタ"."ロック日時" IS 'ロックした日時';
COMMENT ON COLUMN "利用者マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "利用者マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "利用者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "利用者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者役割" (
    "利用者ID" INTEGER NOT NULL REFERENCES "利用者マスタ" ("利用者ID"),
    "役割" "役割" NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("利用者ID", "役割")
);
COMMENT ON TABLE "利用者役割" IS '利用者の役割。兼務できる';
COMMENT ON COLUMN "利用者役割"."利用者ID" IS '利用者';
COMMENT ON COLUMN "利用者役割"."役割" IS '役割';
COMMENT ON COLUMN "利用者役割"."作成日時" IS '作成日時';
COMMENT ON COLUMN "利用者役割"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者役割"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "利用者役割"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "取引先グループマスタ" (
    "取引先グループコード" VARCHAR(4) PRIMARY KEY,
    "取引先グループ名" VARCHAR(100) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "取引先グループマスタ" IS '取引先のグループ';
COMMENT ON COLUMN "取引先グループマスタ"."取引先グループコード" IS 'グループコード';
COMMENT ON COLUMN "取引先グループマスタ"."取引先グループ名" IS 'グループ名';
COMMENT ON COLUMN "取引先グループマスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "取引先グループマスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "取引先グループマスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "取引先グループマスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "取引先マスタ" (
    "取引先コード" VARCHAR(10) PRIMARY KEY,
    "取引先名" VARCHAR(100) NOT NULL,
    "取引先名カナ" VARCHAR(100),
    "取引先区分" "取引先区分" NOT NULL,
    "取引先グループコード" VARCHAR(4) REFERENCES "取引先グループマスタ" ("取引先グループコード"),
    "取引禁止フラグ" BOOLEAN DEFAULT FALSE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "取引先マスタ" IS '取引先。最終消費者も 1 行で持つ';
COMMENT ON COLUMN "取引先マスタ"."取引先コード" IS '取引先コード';
COMMENT ON COLUMN "取引先マスタ"."取引先名" IS '名称';
COMMENT ON COLUMN "取引先マスタ"."取引先名カナ" IS '名称の読み';
COMMENT ON COLUMN "取引先マスタ"."取引先区分" IS '顧客か仕入先か';
COMMENT ON COLUMN "取引先マスタ"."取引先グループコード" IS 'グループ';
COMMENT ON COLUMN "取引先マスタ"."取引禁止フラグ" IS '取引を禁止しているか';
COMMENT ON COLUMN "取引先マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "取引先マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "取引先マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "取引先マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "顧客マスタ" (
    "取引先コード" VARCHAR(10) NOT NULL REFERENCES "取引先マスタ" ("取引先コード"),
    "顧客枝番" VARCHAR(2) NOT NULL,
    "顧客区分" "顧客区分" NOT NULL,
    "顧客名" VARCHAR(100) NOT NULL,
    "顧客名カナ" VARCHAR(100),
    "電話番号" VARCHAR(20),
    "会員番号" VARCHAR(20) UNIQUE,
    "メールアドレス" VARCHAR(254),
    "案内可否" BOOLEAN DEFAULT FALSE NOT NULL,
    "自社担当者コード" VARCHAR(10) REFERENCES "社員マスタ" ("社員コード"),
    "バージョン" INTEGER DEFAULT 0 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("取引先コード", "顧客枝番"),
    CHECK ("顧客区分" <> '最終消費者' OR "電話番号" IS NOT NULL OR "会員番号" IS NOT NULL)
);
COMMENT ON TABLE "顧客マスタ" IS '顧客';
COMMENT ON COLUMN "顧客マスタ"."取引先コード" IS '取引先コード';
COMMENT ON COLUMN "顧客マスタ"."顧客枝番" IS '最終消費者は 00';
COMMENT ON COLUMN "顧客マスタ"."顧客区分" IS '最終消費者か事業者か';
COMMENT ON COLUMN "顧客マスタ"."顧客名" IS '氏名または名称';
COMMENT ON COLUMN "顧客マスタ"."顧客名カナ" IS '読み';
COMMENT ON COLUMN "顧客マスタ"."電話番号" IS '電話番号（家族で同じ番号があるため一意にしない）';
COMMENT ON COLUMN "顧客マスタ"."会員番号" IS '会員番号';
COMMENT ON COLUMN "顧客マスタ"."メールアドレス" IS 'メールアドレス';
COMMENT ON COLUMN "顧客マスタ"."案内可否" IS '案内を送ってよいか';
COMMENT ON COLUMN "顧客マスタ"."自社担当者コード" IS '担当の社員';
COMMENT ON COLUMN "顧客マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "顧客マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "顧客マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "顧客マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "顧客マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE INDEX "顧客マスタ_電話番号" ON "顧客マスタ" ("電話番号");

CREATE TABLE "商品分類マスタ" (
    "商品分類コード" VARCHAR(8) PRIMARY KEY,
    "商品分類名" VARCHAR(100) NOT NULL,
    "商品分類階層" INTEGER NOT NULL,
    "商品分類パス" VARCHAR(500) NOT NULL,
    "最下層区分" BOOLEAN DEFAULT FALSE NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL
);
COMMENT ON TABLE "商品分類マスタ" IS '商品分類。階層 0 は商品区分';
COMMENT ON COLUMN "商品分類マスタ"."商品分類コード" IS '分類コード';
COMMENT ON COLUMN "商品分類マスタ"."商品分類名" IS '分類名';
COMMENT ON COLUMN "商品分類マスタ"."商品分類階層" IS '0 が最上位';
COMMENT ON COLUMN "商品分類マスタ"."商品分類パス" IS '上位からの分類コードを ~ で連結';
COMMENT ON COLUMN "商品分類マスタ"."最下層区分" IS '下位の分類がないか';
COMMENT ON COLUMN "商品分類マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "商品分類マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "商品分類マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "商品分類マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "消費税率マスタ" (
    "税率区分" "税率区分" NOT NULL,
    "適用開始日" DATE NOT NULL,
    "適用終了日" DATE,
    "税率" DECIMAL(4,3) NOT NULL,
    "作成日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    PRIMARY KEY ("税率区分", "適用開始日")
);
COMMENT ON TABLE "消費税率マスタ" IS '消費税率';
COMMENT ON COLUMN "消費税率マスタ"."税率区分" IS '税率区分';
COMMENT ON COLUMN "消費税率マスタ"."適用開始日" IS '適用開始日';
COMMENT ON COLUMN "消費税率マスタ"."適用終了日" IS '適用終了日';
COMMENT ON COLUMN "消費税率マスタ"."税率" IS '税率（0.100 は 10%）';
COMMENT ON COLUMN "消費税率マスタ"."作成日時" IS '作成日時';
COMMENT ON COLUMN "消費税率マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "消費税率マスタ"."更新日時" IS '最終更新日時';
COMMENT ON COLUMN "消費税率マスタ"."更新者" IS '最終更新した利用者のログイン ID';
