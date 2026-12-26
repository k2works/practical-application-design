package com.example.accounting.security.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.初期パスワード;
import com.example.accounting.security.domain.利用者の情報;
import com.example.accounting.security.domain.役割;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 利用者の登録、パスワードの設定、役割の変更、無効化が、H2 と PostgreSQL で同じに働く（US-24、US-26）。 */
interface 利用者の管理の契約 {

    操作者 責任者 = new 操作者("sekinin");
    ログインID 税理士 = new ログインID("zeirishi");
    ログインID 二人目 = new ログインID("yamada");

    利用者の管理 管理();

    パスワードの設定 設定();

    ログインの受付 受付();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 登録すると_仮のパスワードはハッシュだけが残り_初回の設定を待つ() {
        初期パスワード 仮 = 管理().登録する(情報(税理士, 役割.税理士), 責任者);

        assertThat(列("パスワードハッシュ", 税理士)).startsWith("{bcrypt}").doesNotContain(仮.値());
        assertThat(列("初回設定済", 税理士)).isEqualToIgnoringCase("false");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly("sekinin/登録/成功/利用者マスタ/zeirishi/INSERT");
        assertThat(変更の記録()).singleElement().asString().contains("見本", "税理士").doesNotContain(仮.値(), "bcrypt");
        assertThat(受付().ログインできる利用者(税理士)).get().matches(利用者 -> !利用者.許す(操作.試算表の照会));
    }

    @Test
    default void 同じ利用者IDは登録できない() {
        利用者の情報 同じID = 情報(new ログインID("keiri"), 役割.税理士);

        利用者の管理 窓口 = 管理();

        assertThatThrownBy(() -> 窓口.登録する(同じID, 責任者))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("使われています");
    }

    @Test
    default void パスワードを決めると_初回の設定が済み_仮のパスワードは使えない() {
        初期パスワード 仮 = 管理().登録する(情報(税理士, 役割.税理士), 責任者);
        String 仮の値 = 仮.値();
        パスワードの設定 一度目 = 設定();
        assertThatThrownBy(() -> 一度目.決める(税理士, 仮の値))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("仮のパスワード");

        設定().決める(税理士, "correct-horse-battery");

        assertThat(列("初回設定済", 税理士)).isEqualToIgnoringCase("true");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly(
                "sekinin/登録/成功/利用者マスタ/zeirishi/INSERT", "zeirishi/変更/成功/利用者マスタ/zeirishi");
        パスワードの設定 二度目 = 設定();
        assertThatThrownBy(() -> 二度目.決める(税理士, "another-password-1"))
                .as("設定済みの人は、この入口では変えられない").isInstanceOf(業務ルール違反.class);
    }

    @Test
    default void 仮のパスワードを作り直すと_ロックが解けて_もう一度決める() {
        管理().登録する(情報(税理士, 役割.税理士), 責任者);
        設定().決める(税理士, "correct-horse-battery");
        List.of(1, 2, 3, 4, 5).forEach(回 -> 受付().失敗する(税理士));

        管理().仮のパスワードを作り直す(税理士, 責任者);

        assertThat(列("初回設定済", 税理士)).isEqualToIgnoringCase("false");
        assertThat(受付().ログインできる利用者(税理士)).isPresent();
    }

    @Test
    default void 役割を変えると_前後が残る() {
        管理().登録する(情報(税理士, 役割.税理士), 責任者);

        管理().役割を変える(税理士, 役割.社長, 責任者);

        assertThat(列("役割", 税理士)).isEqualTo("社長");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).last().isEqualTo("sekinin/権限変更/成功/利用者マスタ/zeirishi/UPDATE");
        assertThat(変更の記録()).last().asString().contains("税理士", "社長");
    }

    @Test
    default void 無効にすると_ログインできず_記録は残る() {
        管理().登録する(情報(税理士, 役割.税理士), 責任者);

        管理().無効にする(税理士, 責任者);

        assertThat(列("利用者状態", 税理士)).isEqualTo("停止");
        assertThat(受付().ログインできる利用者(税理士)).isEmpty();
        assertThat(監査の読み取り.すべて(jdbcTemplate())).containsExactly(
                "sekinin/登録/成功/利用者マスタ/zeirishi/INSERT", "sekinin/無効化/成功/利用者マスタ/zeirishi/UPDATE");
        利用者の管理 無効にした後 = 管理();
        assertThatThrownBy(() -> 無効にした後.役割を変える(税理士, 役割.社長, 責任者))
                .isInstanceOf(業務ルール違反.class);
    }

    @Test
    default void 最後の責任者は_無効にも_ほかの役割にもできない() {
        ログインID 最後 = new ログインID("sekinin");

        assertThatThrownBy(() -> 管理().無効にする(最後, 責任者)).hasMessageContaining("最後の");
        assertThatThrownBy(() -> 管理().役割を変える(最後, 役割.社長, 責任者)).hasMessageContaining("最後の");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).isEmpty();
    }

    @Test
    default void 初回の設定が済んでいない責任者は_残りの責任者に数えない() {
        管理().登録する(情報(二人目, 役割.管理部門の責任者), 責任者);
        利用者の管理 窓口 = 管理();
        ログインID 最後 = new ログインID("sekinin");

        assertThatThrownBy(() -> 窓口.無効にする(最後, 責任者)).hasMessageContaining("最後の");
        assertThatThrownBy(() -> 窓口.役割を変える(最後, 役割.社長, 責任者)).hasMessageContaining("最後の");

        設定().決める(二人目, "correct-horse-battery");
        窓口.役割を変える(最後, 役割.社長, 責任者);
        assertThat(列("役割", 最後)).isEqualTo("社長");
    }

    /** 責任者が互いに作り直すと、誰も入れなくなることがあるので、設定の済んだ最後の 1 人は作り直さない。 */
    @Test
    default void 設定の済んだ最後の責任者の仮のパスワードは_作り直せない() {
        管理().登録する(情報(二人目, 役割.管理部門の責任者), 責任者);
        利用者の管理 窓口 = 管理();
        ログインID 最後 = new ログインID("sekinin");
        操作者 二人目の操作 = new 操作者("yamada");

        assertThatThrownBy(() -> 窓口.仮のパスワードを作り直す(最後, 二人目の操作)).hasMessageContaining("最後の");
        assertThatThrownBy(() -> 窓口.仮のパスワードを作り直す(最後, 責任者)).hasMessageContaining("自分の");
    }

    @Test
    default void 二人の責任者が同時に互いを無効にしても_一人は残る() throws InterruptedException {
        管理().登録する(情報(二人目, 役割.管理部門の責任者), 責任者);
        設定().決める(二人目, "correct-horse-battery");
        List<Callable<Boolean>> 互いに = List.of(
                () -> 無効にできた(二人目, "sekinin"),
                () -> 無効にできた(new ログインID("sekinin"), "yamada"));

        try (ExecutorService 同時 = Executors.newFixedThreadPool(2)) {
            assertThat(同時.invokeAll(互いに)).hasSize(2)
                    .extracting(Future::get).containsExactlyInAnyOrder(true, false);
        }
        assertThat(jdbcTemplate().queryForObject("""
                SELECT COUNT(*) FROM "利用者マスタ"
                WHERE CAST("役割" AS VARCHAR) = '管理部門の責任者' AND CAST("利用者状態" AS VARCHAR) = '有効'""",
                Integer.class)).isEqualTo(1);
    }

    private boolean 無効にできた(ログインID 対象, String 操作する人) {
        try {
            管理().無効にする(対象, new 操作者(操作する人));
            return true;
        } catch (業務ルール違反 _) {
            return false;
        }
    }

    private static 利用者の情報 情報(ログインID ログインID, 役割 役割) {
        return 利用者の情報.入力から(ログインID.値(), "見本", "", 役割);
    }

    private String 列(String 名前, ログインID ログインID) {
        return jdbcTemplate().queryForObject(
                "SELECT CAST(\"%s\" AS VARCHAR) FROM \"利用者マスタ\" WHERE \"ログインID\" = ?".formatted(名前),
                String.class, ログインID.値());
    }

    private List<String> 変更の記録() {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', CAST("操作前データ" AS VARCHAR), CAST("操作後データ" AS VARCHAR))
                FROM "変更ログ" ORDER BY "ログID\"""", String.class);
    }
}
