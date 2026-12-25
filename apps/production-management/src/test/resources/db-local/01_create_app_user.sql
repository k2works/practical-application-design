-- 使い捨ての DB 専用。テストと SchemaSpy で、アプリケーション用の利用者を作る。
CREATE ROLE prodmgmt_app LOGIN PASSWORD 'prodmgmt_app';
GRANT USAGE ON SCHEMA public TO prodmgmt_app;
