package com.example.accounting.security.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.testsupport.監査の読み取り;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** ログインの成功と失敗の記録とロックが、H2 と PostgreSQL で同じに働く（US-23、US-26）。 */
interface ログインの受付の契約 {

    ログインID 経理 = new ログインID("keiri");

    ログインの受付 受付();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 成功と失敗が_理由とともに残る() {
        受付().失敗する(経理);
        assertThat(受付().成功する(経理, 今のハッシュ())).isTrue();

        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("keiri/ログイン失敗/失敗", "keiri/ログイン成功/成功");
        assertThat(備考()).containsExactly("パスワードの誤り", "");
    }

    /** 照合している間にパスワードが変わったら、前のパスワードでのログインは受け付けない。 */
    @Test
    default void 照合したパスワードが今のものと違えば_受け付けない() {
        assertThat(受付().成功する(経理, new パスワードハッシュ("{bcrypt}mae-no-hash"))).isFalse();

        assertThat(監査の読み取り.すべて(jdbcTemplate())).isEmpty();
    }

    private パスワードハッシュ 今のハッシュ() {
        return 受付().ログインできる利用者(経理).map(利用者::ハッシュ).orElse(new パスワードハッシュ("なし"));
    }

    /** パスワードを誤って ID の欄に打つことがあるので、入力された文字を残さない。 */
    @Test
    default void 登録のないIDの失敗は_入力された文字を残さない() {
        受付().失敗する(new ログインID("himitsu-no-password"));

        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("登録のない ID/ログイン失敗/失敗");
        assertThat(備考()).containsExactly("登録のない ID");
    }

    @Test
    default void 五回続けて失敗すると_受け付けない() {
        パスワードハッシュ ロックの前 = 今のハッシュ();
        Collections.nCopies(5, 経理).forEach(受付()::失敗する);

        assertThat(受付().ログインできる利用者(経理)).isEmpty();
        assertThat(受付().成功する(経理, ロックの前)).as("確かめている間にロックされた").isFalse();
        受付().失敗する(経理);

        assertThat(備考()).hasSize(6).last().isEqualTo("ロック中");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).hasSize(6).containsOnly("keiri/ログイン失敗/失敗");
    }

    @Test
    default void 十五分が過ぎると受け付け_成功で失敗の回数を戻す() {
        jdbcTemplate().update(
                "UPDATE \"利用者マスタ\" SET \"連続失敗回数\" = 5, \"ロック日時\" = ? WHERE \"ログインID\" = 'keiri'",
                LocalDateTime.now(ZoneId.of("Asia/Tokyo")).minusMinutes(16));

        assertThat(受付().ログインできる利用者(経理)).isPresent();
        assertThat(受付().成功する(経理, 今のハッシュ())).isTrue();

        assertThat(失敗の状態()).isEqualTo("0/なし");
    }

    @Test
    default void 同時に失敗しても_回数を数え落とさない() throws InterruptedException {
        Callable<Boolean> 失敗 = () -> {
            受付().失敗する(経理);
            return true;
        };
        try (ExecutorService 同時 = Executors.newFixedThreadPool(4)) {
            assertThat(同時.invokeAll(Collections.nCopies(4, 失敗)))
                    .hasSize(4).allSatisfy(結果 -> assertThat(結果.get()).isTrue());
        }

        assertThat(失敗の状態()).isEqualTo("4/なし");
    }

    private String 失敗の状態() {
        return jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "連続失敗回数", COALESCE(CAST("ロック日時" AS VARCHAR), 'なし'))
                FROM "利用者マスタ" WHERE "ログインID" = 'keiri'""", String.class);
    }

    private List<String> 備考() {
        return jdbcTemplate().queryForList(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" ORDER BY \"ID\"", String.class);
    }
}
