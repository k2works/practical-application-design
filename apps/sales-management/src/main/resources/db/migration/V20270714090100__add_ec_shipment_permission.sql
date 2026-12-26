-- 操作「EC出荷」（US-38。IT28 Bolt 110-4）。EC 注文の引当と出荷指示。在庫と売上を動かす操作なので、EC 担当と管理者だけ（経営は見られない）。
INSERT INTO "役割操作権限" ("役割", "操作", "作成者", "更新者") VALUES
    ('EC 担当', 'EC出荷', 'system', 'system'),
    ('管理者', 'EC出荷', 'system', 'system');
