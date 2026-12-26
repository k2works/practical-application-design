package com.example.accounting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 公開するデモ環境の安全な設定は、環境変数の打ち忘れに頼らず、プロファイルが持つ（ADR-011）。 */
@SpringBootTest
@ActiveProfiles("demo")
class DemoProfileTest {

    @Autowired
    private Environment environment;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void クッキーはHTTPSだけで送り_前段のヘッダーを使う() {
        assertThat(environment.getProperty("server.servlet.session.cookie.secure")).isEqualTo("true");
        assertThat(environment.getProperty("server.forward-headers-strategy")).isEqualTo("native");
    }

    @Test
    void 初期パスワードを渡さなければ_作らずログインできないままにする() {
        List<String> ハッシュ = jdbcTemplate.queryForList(
                "SELECT \"パスワードハッシュ\" FROM \"利用者マスタ\"", String.class);

        assertThat(ハッシュ).isNotEmpty().containsOnly("!");
    }

    @Test
    void 業務を再現した科目と会計年度が登録されている() {
        Integer 計上科目 = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"勘定科目マスタ\" WHERE \"集計区分\" = '計上科目'", Integer.class);
        List<Integer> 決算期 = jdbcTemplate.queryForList(
                "SELECT DISTINCT \"決算期\" FROM \"会計期間マスタ\" ORDER BY \"決算期\"", Integer.class);

        assertThat(計上科目).isGreaterThanOrEqualTo(20);
        assertThat(決算期).containsExactly(2026, 2027);
    }

    @Test
    void 四月から十二月まで_毎月の確定仕訳があり_下書きは残らない() {
        List<Integer> 月度 = jdbcTemplate.queryForList(
                "SELECT DISTINCT \"月度\" FROM \"仕訳\" WHERE \"仕訳状態\" = '確定' AND \"決算期\" = 2026 ORDER BY \"月度\"",
                Integer.class);
        Integer 下書き = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '下書き'", Integer.class);

        assertThat(月度).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9);
        assertThat(下書き).isZero();
    }

    @Test
    void 確定した仕訳は百件を超え_残高の借方と貸方が一致する() {
        Integer 確定 = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '確定'", Integer.class);
        Boolean 一致 = jdbcTemplate.queryForObject(
                "SELECT SUM(\"借方金額\") = SUM(\"貸方金額\") FROM \"月次勘定科目残高\"", Boolean.class);

        assertThat(確定).isGreaterThan(100);
        assertThat(一致).isTrue();
    }

    @Test
    void デモとして不自然でない_預金は不足せず_利益が出ている() {
        Long 預金 = jdbcTemplate.queryForObject(
                "SELECT SUM(\"借方金額\" - \"貸方金額\") FROM \"月次勘定科目残高\" WHERE \"勘定科目コード\" = '11120'",
                Long.class);
        Long 収益 = jdbcTemplate.queryForObject(
                "SELECT SUM(\"貸方金額\" - \"借方金額\") FROM \"月次勘定科目残高\" WHERE \"勘定科目コード\" LIKE '4%'",
                Long.class);
        Long 費用 = jdbcTemplate.queryForObject(
                "SELECT SUM(\"借方金額\" - \"貸方金額\") FROM \"月次勘定科目残高\" "
                        + "WHERE \"勘定科目コード\" LIKE '5%' OR \"勘定科目コード\" LIKE '6%'",
                Long.class);

        assertThat(預金).isPositive();
        assertThat(収益 - 費用).isPositive();
    }
}
