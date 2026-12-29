-- 手元とデモ環境だけに入れる、資材課の利用者。パスワードは起動のときに決める。
INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "作成者", "更新者") VALUES
    ('material', '（架空）資材課', '110', '!', 'system', 'system');
INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '資材課', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'material';

INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", '資材課', 'system', 'system' FROM "利用者マスタ" WHERE "ログインID" = 'admin';
