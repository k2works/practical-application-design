-- DB を作った直後に 1 回だけ、RDS のマスター利用者で実行する（インフラ設計 8.2）。
-- パスワードは psql の変数で渡し、このファイルには書かない。何度実行してもよい。
SELECT format('CREATE ROLE %I LOGIN', name) FROM (VALUES ('accounting_owner'), ('accounting_app')) r(name)
WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = name) \gexec

ALTER ROLE accounting_owner PASSWORD :'owner_password';
ALTER ROLE accounting_app PASSWORD :'app_password';

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE, CREATE ON SCHEMA public TO accounting_owner;
GRANT USAGE ON SCHEMA public TO accounting_app;
