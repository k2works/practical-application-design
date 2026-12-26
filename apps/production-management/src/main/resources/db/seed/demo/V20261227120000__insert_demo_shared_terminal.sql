-- 現場の共用端末の画面を試すための利用者。パスワードは起動のときに決める。
INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "共用端末", "パスワードハッシュ", "作成者", "更新者") VALUES
    ('press-terminal', '（架空）プレス加工課の端末', '200', TRUE, '!', 'system', 'system'),
    ('inspection-terminal', '（架空）検査場の端末', '400', TRUE, '!', 'system', 'system');
INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
SELECT u."利用者ID", r.role::"役割", 'system', 'system'
FROM "利用者マスタ" u
JOIN (VALUES ('press-terminal', '製造課'), ('inspection-terminal', '品質管理課')) AS r(login, role)
    ON r.login = u."ログインID";
