-- 部門、担当者、利用者、監査ログ。

CREATE TYPE "役割" AS ENUM ('営業', '生産管理課', '製造課', '品質管理課', '社長', '管理者');
CREATE TYPE "利用者状態" AS ENUM ('有効', '停止');
CREATE TYPE "監査操作" AS ENUM
    ('ログイン成功', 'ログイン失敗', '拒否', '登録', '更新', '確定', '訂正', '取消', '権限変更');

CREATE TABLE "部門マスタ" (
    "部門コード" VARCHAR(20) PRIMARY KEY,
    "部門名" VARCHAR(100) NOT NULL,
    "部門パス" VARCHAR(500) NOT NULL,
    "最下層区分" BOOLEAN DEFAULT TRUE NOT NULL,
    "有効開始日" DATE NOT NULL,
    "有効終了日" DATE,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "CK_部門_有効期間" CHECK ("有効終了日" IS NULL OR "有効終了日" >= "有効開始日")
);
COMMENT ON TABLE "部門マスタ" IS '部門';
COMMENT ON COLUMN "部門マスタ"."部門コード" IS '3 桁の数字';
COMMENT ON COLUMN "部門マスタ"."部門名" IS '部門名';
COMMENT ON COLUMN "部門マスタ"."部門パス" IS '上位からの部門コード。階層がない部門は、部門コードだけ';
COMMENT ON COLUMN "部門マスタ"."最下層区分" IS '下位の部門がないか';
COMMENT ON COLUMN "部門マスタ"."有効開始日" IS '有効になる日';
COMMENT ON COLUMN "部門マスタ"."有効終了日" IS '無効になる日。期限がなければ NULL';
COMMENT ON COLUMN "部門マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "部門マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "部門マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "部門マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "担当者マスタ" (
    "担当者コード" VARCHAR(20) PRIMARY KEY,
    "担当者名" VARCHAR(100) NOT NULL,
    "部門コード" VARCHAR(20) NOT NULL,
    "メールアドレス" VARCHAR(200),
    "電話番号" VARCHAR(20),
    "適用停止日" DATE,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_担当者_部門" FOREIGN KEY ("部門コード") REFERENCES "部門マスタ" ("部門コード")
);
CREATE INDEX "IDX_担当者_部門コード" ON "担当者マスタ" ("部門コード");
COMMENT ON TABLE "担当者マスタ" IS '実績の担当者 [no-delete]';
COMMENT ON COLUMN "担当者マスタ"."担当者コード" IS 'WK- と 3 桁の連番';
COMMENT ON COLUMN "担当者マスタ"."担当者名" IS '氏名';
COMMENT ON COLUMN "担当者マスタ"."部門コード" IS '所属の部門';
COMMENT ON COLUMN "担当者マスタ"."メールアドレス" IS '連絡先';
COMMENT ON COLUMN "担当者マスタ"."電話番号" IS '連絡先';
COMMENT ON COLUMN "担当者マスタ"."適用停止日" IS '退職や異動で選べなくなる日';
COMMENT ON COLUMN "担当者マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "担当者マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "担当者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "担当者マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "担当者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者マスタ" (
    "利用者ID" SERIAL PRIMARY KEY,
    "ログインID" VARCHAR(50) NOT NULL,
    "利用者名" VARCHAR(100) NOT NULL,
    "部門コード" VARCHAR(20) NOT NULL,
    "担当者コード" VARCHAR(20),
    "パスワードハッシュ" VARCHAR(200) NOT NULL,
    "共用端末" BOOLEAN DEFAULT FALSE NOT NULL,
    "利用者状態" "利用者状態" DEFAULT '有効' NOT NULL,
    "停止日時" TIMESTAMP,
    "連続失敗回数" INTEGER DEFAULT 0 NOT NULL,
    "ロック日時" TIMESTAMP,
    "バージョン" INTEGER DEFAULT 1 NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_利用者_部門" FOREIGN KEY ("部門コード") REFERENCES "部門マスタ" ("部門コード"),
    CONSTRAINT "FK_利用者_担当者" FOREIGN KEY ("担当者コード") REFERENCES "担当者マスタ" ("担当者コード"),
    CONSTRAINT "UK_利用者_ログインID" UNIQUE ("ログインID"),
    CONSTRAINT "CK_利用者_ログインID" CHECK ("ログインID" ~ '^[a-z0-9._-]+$'),
    CONSTRAINT "CK_利用者_停止日時" CHECK (("利用者状態" = '停止') = ("停止日時" IS NOT NULL)),
    CONSTRAINT "CK_利用者_連続失敗回数" CHECK ("連続失敗回数" >= 0)
);
COMMENT ON TABLE "利用者マスタ" IS 'ログインする利用者 [no-delete]';
COMMENT ON COLUMN "利用者マスタ"."利用者ID" IS '連番';
COMMENT ON COLUMN "利用者マスタ"."ログインID" IS 'ログインに使う ID。英小文字、数字、記号（. _ -）';
COMMENT ON COLUMN "利用者マスタ"."利用者名" IS '氏名。共用利用者は「製造課共用」など';
COMMENT ON COLUMN "利用者マスタ"."部門コード" IS '所属の部門';
COMMENT ON COLUMN "利用者マスタ"."担当者コード" IS '担当者。結ばない利用者は NULL';
COMMENT ON COLUMN "利用者マスタ"."パスワードハッシュ" IS 'パスワードのハッシュ。! は未設定で、ログインできない';
COMMENT ON COLUMN "利用者マスタ"."共用端末" IS '現場の共用端末で使う利用者か';
COMMENT ON COLUMN "利用者マスタ"."利用者状態" IS '有効か停止か';
COMMENT ON COLUMN "利用者マスタ"."停止日時" IS '停止した日時';
COMMENT ON COLUMN "利用者マスタ"."連続失敗回数" IS 'ログインに続けて失敗した回数';
COMMENT ON COLUMN "利用者マスタ"."ロック日時" IS 'ロックした日時';
COMMENT ON COLUMN "利用者マスタ"."バージョン" IS '楽観ロック';
COMMENT ON COLUMN "利用者マスタ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "利用者マスタ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者マスタ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "利用者マスタ"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "利用者役割" (
    "利用者ID" INTEGER NOT NULL,
    "役割" "役割" NOT NULL,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "PK_利用者役割" PRIMARY KEY ("利用者ID", "役割"),
    CONSTRAINT "FK_利用者役割_利用者" FOREIGN KEY ("利用者ID") REFERENCES "利用者マスタ" ("利用者ID")
);
COMMENT ON TABLE "利用者役割" IS '利用者に割り当てた役割';
COMMENT ON COLUMN "利用者役割"."利用者ID" IS '利用者';
COMMENT ON COLUMN "利用者役割"."役割" IS '役割';
COMMENT ON COLUMN "利用者役割"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "利用者役割"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "利用者役割"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "利用者役割"."更新者" IS '最終更新した利用者のログイン ID';

CREATE TABLE "監査ログデータ" (
    "ID" SERIAL PRIMARY KEY,
    "利用者ID" INTEGER,
    "ログインID" VARCHAR(50) NOT NULL,
    "操作" "監査操作" NOT NULL,
    "結果" VARCHAR(10) NOT NULL,
    "テーブル名" VARCHAR(100) NOT NULL,
    "レコードID" VARCHAR(100) NOT NULL,
    "操作日時" TIMESTAMP NOT NULL,
    "備考" TEXT,
    "作成日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "作成者" VARCHAR(50) NOT NULL,
    "更新日時" TIMESTAMP DEFAULT (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') NOT NULL,
    "更新者" VARCHAR(50) NOT NULL,
    CONSTRAINT "FK_監査ログ_利用者" FOREIGN KEY ("利用者ID") REFERENCES "利用者マスタ" ("利用者ID"),
    CONSTRAINT "CK_監査ログ_結果" CHECK ("結果" IN ('成功', '失敗'))
);
CREATE INDEX "IDX_監査ログ_操作日時" ON "監査ログデータ" ("操作日時" DESC);
CREATE INDEX "IDX_監査ログ_対象" ON "監査ログデータ" ("テーブル名", "レコードID");
COMMENT ON TABLE "監査ログデータ" IS '認証と、記録すべき操作の記録 [append-only]';
COMMENT ON COLUMN "監査ログデータ"."ID" IS '連番';
COMMENT ON COLUMN "監査ログデータ"."利用者ID" IS '利用者。存在しないログイン ID での失敗は NULL';
COMMENT ON COLUMN "監査ログデータ"."ログインID" IS '操作した、しようとしたログイン ID';
COMMENT ON COLUMN "監査ログデータ"."操作" IS '操作の種類';
COMMENT ON COLUMN "監査ログデータ"."結果" IS '成功か失敗か';
COMMENT ON COLUMN "監査ログデータ"."テーブル名" IS '対象の表';
COMMENT ON COLUMN "監査ログデータ"."レコードID" IS '対象の行';
COMMENT ON COLUMN "監査ログデータ"."操作日時" IS '操作した日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."備考" IS '失敗の理由、件数など';
COMMENT ON COLUMN "監査ログデータ"."作成日時" IS '作成日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."作成者" IS '作成した利用者のログイン ID';
COMMENT ON COLUMN "監査ログデータ"."更新日時" IS '最終更新日時（日本時間）';
COMMENT ON COLUMN "監査ログデータ"."更新者" IS '最終更新した利用者のログイン ID';
