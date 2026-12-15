-- 拒否した要求を、監査ログに記録する対象に加える。
INSERT INTO "監査対象設定" ("操作", "記録する", "作成者", "更新者") VALUES
    ('拒否', TRUE, 'system', 'system');
