package com.example.accounting.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** 流動・固定の見出しを足す移行が、登録済みの科目も見出しの下に移すことを確かめる。 */
class 見出しの移行Test {

    private final DriverManagerDataSource 接続先 = new DriverManagerDataSource(
            "jdbc:h2:mem:heading-" + UUID.randomUUID() + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
            "sa", "");

    @Test
    void 登録済みの科目のパスに_見出しが入る() {
        移行する("20261228100000");
        JdbcTemplate jdbc = new JdbcTemplate(接続先);
        jdbc.update("""
                INSERT INTO "勘定科目マスタ" ("勘定科目コード", "勘定科目名", "勘定科目略名", "BSPL区分", "貸借区分",
                    "取引要素区分", "集計区分", "表示順", "作成者", "更新者")
                VALUES ('11410', '売掛金', '売掛金', 'BS', '借方', '資産', '計上科目', 11410, 'keiri', 'keiri')""");
        jdbc.update("""
                INSERT INTO "勘定科目構成マスタ" ("勘定科目コード", "勘定科目パス", "作成者", "更新者")
                VALUES ('11410', '10000~11410', 'keiri', 'keiri')""");

        移行する("latest");

        assertThat(jdbc.queryForList("""
                SELECT "勘定科目パス" FROM "勘定科目構成マスタ" WHERE "勘定科目コード" LIKE '11%'
                ORDER BY "勘定科目コード\"""", String.class))
                .isEqualTo(List.of("10000~11000", "10000~11000~11410"));
    }

    private void 移行する(String 版) {
        Flyway.configure().dataSource(接続先)
                .locations("classpath:db/migration", "classpath:db/vendor/h2")
                .target(版).load().migrate();
    }
}
