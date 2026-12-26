package com.example.accounting.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.testsupport.記録の初期化;
import com.example.accounting.testsupport.進められる時計;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

/** IT2 のデモ項目。監査ログの照会画面は IT2 の範囲外なので、記録は DB から読んで確かめる。 */
public class 利用者と権限Steps {

    private static final String 経理担当者 = "keiri";
    private static final String 責任者 = "sekinin";
    private static final String 税理士 = "zeirishi";
    private static final String 見本の科目 = "61110";

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder パスワードの方式;

    @Autowired
    private 進められる時計 時計;

    private 利用者の端末 端末;
    private 利用者の端末 責任者の端末;
    private String 仮のパスワード;

    @Before("@demo-IT2")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        jdbcTemplate.update("DELETE FROM \"利用者マスタ\" WHERE \"ログインID\" = ?", 税理士);
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"連続失敗回数\" = 0, \"ロック日時\" = NULL");
        時計.戻す();
        端末 = new 利用者の端末(port);
        責任者の端末 = new 利用者の端末(port);
    }

    @After("@demo-IT2")
    public void 片付ける() {
        端末.close();
        責任者の端末.close();
        時計.戻す();
    }

    @前提("税理士がログインしている")
    public void 税理士がログインしている() {
        String パスワード = UUID.randomUUID().toString();
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "役割", "パスワードハッシュ", "利用者状態",
                                          "初回設定済", "作成者", "更新者")
                VALUES (?, '見本の税理士', '税理士', ?, '有効', TRUE, 'test', 'test')""",
                税理士, パスワードの方式.encode(パスワード));
        assertThat(端末.ログインしてみる(税理士, パスワード)).as("税理士のログイン").isTrue();
    }

    @もし("試算表を開く")
    public void 試算表を開く() {
        端末.開く("/trial-balance");
    }

    @ならば("試算表が表示され、メニューに「{word}」はない")
    public void 試算表だけが使える(String 使えない画面) {
        assertThat(端末.見出し()).isEqualTo("合計残高試算表");
        assertThat(端末.メニュー()).contains("試算表").doesNotContain(使えない画面);
    }

    @かつ("仕訳の保存を直接呼び出すと拒否され、拒否が監査ログに残る")
    public void 直接呼び出しても拒否される() {
        assertThat(端末.仕訳の保存を直接呼び出す()).isEqualTo(403);
        assertThat(監査ログ(税理士, "失敗")).anyMatch(備考 -> 備考.contains("/api/v1/journals"));
    }

    @前提("経理担当者が、誤ったパスワードで {int} 回続けて失敗した")
    public void 続けて失敗した(int 回数) {
        assertThat(IntStream.range(0, 回数).mapToObj(回 -> 端末.ログインしてみる(経理担当者, "誤り")))
                .hasSize(回数).containsOnly(false);
    }

    @もし("正しいパスワードでログインする")
    public void 正しいパスワードでログインする() {
        端末.ログインしてみる(経理担当者, CucumberSpringConfiguration.PASSWORD);
    }

    @ならば("ログインできない")
    public void ログインできない() {
        assertThat(端末.今の画面()).as("ロックされている間の画面").startsWith("/login");
    }

    @かつ("{int} 分が過ぎると、正しいパスワードでログインできる")
    public void 時間が過ぎるとログインできる(int 分) {
        時計.進める(Duration.ofMinutes(分));
        assertThat(端末.ログインしてみる(経理担当者, CucumberSpringConfiguration.PASSWORD)).as("ロックが解けた後").isTrue();
    }

    @前提("管理部門の責任者が、税理士を利用者に登録した")
    public void 税理士を登録した() {
        assertThat(責任者の端末.ログインしてみる(責任者, CucumberSpringConfiguration.責任者のパスワード)).isTrue();
        仮のパスワード = 責任者の端末.利用者を登録する(税理士, "見本の税理士", "税理士");
    }

    @もし("登録された人が、仮のパスワードでログインする")
    public void 仮のパスワードでログインする() {
        assertThat(端末.ログインしてみる(税理士, 仮のパスワード)).as("仮のパスワードでのログイン").isTrue();
    }

    @ならば("新しいパスワードを決めるまで、ほかの画面を使えない")
    public void パスワードを決めるまで使えない() {
        assertThat(端末.開く("/trial-balance")).isEqualTo("/password");
        端末.パスワードを決める(UUID.randomUUID().toString());
        assertThat(端末.開く("/trial-balance")).isEqualTo("/trial-balance");
    }

    @かつ("責任者がその利用者を無効にすると、次の操作から使えなくなる")
    public void 無効にすると使えない() {
        責任者の端末.利用者を無効にする(税理士);
        assertThat(端末.開く("/trial-balance")).startsWith("/login");
    }

    @前提("経理担当者が、費用の科目を「{word}」で登録している")
    public void 費用の科目を登録している(String 費用の区分) {
        assertThat(端末.ログインしてみる(経理担当者, CucumberSpringConfiguration.PASSWORD)).isTrue();
        端末.費用の科目を登録する(見本の科目, "広告宣伝費", 費用の区分);
    }

    @もし("費用の区分を「{word}」に変える")
    public void 費用の区分を変える(String 費用の区分) {
        端末.費用の区分を変える(見本の科目, 費用の区分);
    }

    @ならば("日時、利用者、対象の科目、変更の前後の内容が監査ログに残る")
    public void 変更が監査ログに残る() {
        assertThat(jdbcTemplate.queryForList("""
                SELECT CONCAT_WS('/', a."ログインID", a."対象キー", c."操作前データ", c."操作後データ")
                FROM "監査ログデータ" a JOIN "変更ログ" c ON c."ログID" = a."変更ログID"
                WHERE a."操作日時" IS NOT NULL AND c."操作種別" = 'UPDATE'""", String.class))
                .singleElement().asString().startsWith(経理担当者 + "/" + 見本の科目 + "/").contains("固定費", "変動費");
    }

    private List<String> 監査ログ(String ログインID, String 結果) {
        return jdbcTemplate.queryForList("""
                SELECT COALESCE("備考", '') FROM "監査ログデータ"
                WHERE "ログインID" = ? AND CAST("結果" AS VARCHAR) = ?""", String.class, ログインID, 結果);
    }
}
