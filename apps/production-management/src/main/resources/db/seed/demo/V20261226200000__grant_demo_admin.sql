-- 手元とデモ環境では、画面に入力してある管理者 1 人で、受注から納品まで試せるようにする。
INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
    SELECT "利用者ID", 役割, 'system', 'system'
    FROM "利用者マスタ" CROSS JOIN unnest(enum_range(NULL::"役割")) AS 役割
    WHERE "ログインID" = 'admin' AND 役割 <> '管理者';
