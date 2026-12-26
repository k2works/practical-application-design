-- 人から渡されたパスワードは、本人が変えるまでの仮のもの。変えるまで、ほかの画面を使わせない。
ALTER TABLE "利用者マスタ" ADD COLUMN "仮パスワード" BOOLEAN DEFAULT TRUE NOT NULL;
COMMENT ON COLUMN "利用者マスタ"."仮パスワード" IS '人から渡されたパスワードのままか。本人が設定すると偽になる';
