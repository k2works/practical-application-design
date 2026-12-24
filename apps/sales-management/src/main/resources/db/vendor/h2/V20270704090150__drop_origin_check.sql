-- H2 だけの手当て。H2 は、複数の列にまたがる CHECK（店頭販売ID・受注ID・出荷ID）がある列を、そのままでは外せない。
-- 制約の名前は自動で付いているので、名前を引いて、先に外す。PostgreSQL は列を外すと自動で消えるので、この移行はない。
-- H2 は制約の式の日本語を Unicode エスケープ（受注 = \53d7\6ce8）で持つので、その表記で探す。LIKE は \ が特別なので POSITION を使う。
EXECUTE IMMEDIATE (
    SELECT 'ALTER TABLE "売上データ" DROP CONSTRAINT "' || tc.CONSTRAINT_NAME || '"'
    FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
    JOIN INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc
      ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME
    WHERE tc.TABLE_NAME = '売上データ' AND tc.CONSTRAINT_TYPE = 'CHECK'
      AND POSITION('\53d7\6ce8ID' IN cc.CHECK_CLAUSE) > 0);