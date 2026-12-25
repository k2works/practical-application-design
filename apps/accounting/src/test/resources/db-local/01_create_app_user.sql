-- 使い捨ての DB 専用。テストと SchemaSpy で、アプリケーション用の利用者を作る。
CREATE ROLE accounting_app LOGIN PASSWORD 'accounting_app';
GRANT USAGE ON SCHEMA public TO accounting_app;
