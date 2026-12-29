package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.database.AccountingDatabase;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.testsupport.仕訳の準備;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ DB 製品に、アプリケーション用の利用者で接続して、仕訳を訂正する。 */
@Tag("postgres")
@SpringBootTest
@Import(仕訳の準備.class)
class 仕訳の訂正PostgresTest implements 仕訳の訂正の契約 {

    @Autowired
    private 下書きの保存 保存の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private 仕訳の確定 確定の窓口;

    @Autowired
    private 仕訳の訂正 訂正の窓口;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 試算表の照会 試算表の窓口;

    @Autowired
    private 総勘定元帳の照会 元帳の窓口;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @DynamicPropertySource
    static void 接続先(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", AccountingDatabase::jdbcUrl);
        registry.add("spring.datasource.username", () -> AccountingDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> AccountingDatabase.APP_PASSWORD);
    }

    @AfterEach
    void 記録を戻す() throws SQLException {
        AccountingDatabase.記録を戻す();
    }

    @Override
    public 下書きの保存 保存() {
        return 保存の窓口;
    }

    @Override
    public JdbcTemplate jdbcTemplate() {
        return jdbc;
    }

    @Override
    public 仕訳の確定 確定() {
        return 確定の窓口;
    }

    @Override
    public 仕訳の訂正 訂正() {
        return 訂正の窓口;
    }

    /** アプリケーションの検査を通らない書き込みも、DB が断る。 */
    @Test
    void 食い違う訂正の関係は_直接の書き込みでも残せない() {
        仕訳ID 元 = 確定した仕訳を作る(税込の売上("2027-05-10", 1_000));
        仕訳ID ほか = 確定した仕訳を作る(税込の売上("2027-05-11", 2_000));
        仕訳ID 赤伝 = 訂正().訂正する(指示(元, "2027-06-01", 新しい訂正要求()), 経理).赤伝();

        assertThatThrownBy(() -> 直接残す(赤伝, ほか)).hasStackTraceContaining("訂正できるのは");
        assertThatThrownBy(() -> 直接残す(ほか, 元)).hasStackTraceContaining("確定した赤伝の仕訳");
        assertThatThrownBy(() -> 直接残す(ほか, 赤伝)).hasStackTraceContaining("打ち消しになっていません");
    }

    private void 直接残す(仕訳ID 元, 仕訳ID 赤伝) {
        jdbc.update("""
                INSERT INTO "仕訳訂正データ" ("元仕訳ID", "赤伝仕訳ID", "訂正理由", "訂正者ID", "訂正日時")
                SELECT ?, ?, '直接', "利用者ID", CURRENT_TIMESTAMP FROM "利用者マスタ" WHERE "ログインID" = 'keiri'""",
                元.値(), 赤伝.値());
    }

    @Override
    public 試算表の照会 試算表() {
        return 試算表の窓口;
    }

    @Override
    public 総勘定元帳の照会 元帳() {
        return 元帳の窓口;
    }
}
