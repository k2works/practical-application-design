-- 移行のたびに、アプリケーション用の利用者の権限を付け直す。
-- 表の説明の末尾の印を見るので、表を名指ししない。TRUNCATE と表の作成は付けない。
DO $$
DECLARE
    target RECORD;
    app_user CONSTANT TEXT := '${appUser}';
BEGIN
    EXECUTE format('REVOKE ALL ON ALL TABLES IN SCHEMA public FROM %I', app_user);
    EXECUTE format('GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO %I', app_user);

    FOR target IN
        SELECT c.relname AS name, coalesce(obj_description(c.oid), '') AS description
        FROM pg_class c
        JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public'
          AND c.relkind = 'r'
          AND c.relname <> 'flyway_schema_history'
    LOOP
        EXECUTE format('GRANT SELECT, INSERT ON public.%I TO %I', target.name, app_user);

        IF target.description NOT LIKE '%[append-only]' THEN
            EXECUTE format('GRANT UPDATE ON public.%I TO %I', target.name, app_user);

            IF target.description NOT LIKE '%[no-delete]' THEN
                EXECUTE format('GRANT DELETE ON public.%I TO %I', target.name, app_user);
            END IF;
        END IF;
    END LOOP;

    -- ビューは読むだけにする。
    FOR target IN
        SELECT c.relname AS name FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
        WHERE n.nspname = 'public' AND c.relkind = 'v'
    LOOP
        EXECUTE format('GRANT SELECT ON public.%I TO %I', target.name, app_user);
    END LOOP;
END
$$;
