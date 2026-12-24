-- 操作「棚卸」（US-33。IT25 Bolt 96-3）。工場・経営（専務）・管理者に許す。店舗スタッフと EC 担当には許さない。
INSERT INTO "役割操作権限" ("役割", "操作", "作成者", "更新者") VALUES
    ('工場', '棚卸', 'system', 'system'),
    ('経営', '棚卸', 'system', 'system'),
    ('管理者', '棚卸', 'system', 'system');