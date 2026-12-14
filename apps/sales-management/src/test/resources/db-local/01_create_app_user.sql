-- 使い捨ての DB 専用。テストと SchemaSpy で、アプリケーション用の利用者を作る。
CREATE ROLE sales_app LOGIN PASSWORD 'sales_app';
GRANT USAGE ON SCHEMA public TO sales_app;
