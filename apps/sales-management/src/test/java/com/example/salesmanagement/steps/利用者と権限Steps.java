package com.example.salesmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.After;
import io.cucumber.java.ja.かつ;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** 利用者と権限のデモ項目。監査ログを照会する画面は IT2 の範囲外なので、記録は DB で確かめる。 */
public class 利用者と権限Steps {

    private static final int ロックする回数 = 5;

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private 店舗の端末 専務;
    private 店舗の端末 店舗スタッフ;
    private int 変更前の件数;
    private List<String> 変更前の操作 = List.of();

    @前提("店舗スタッフがログインしている")
    public void 店舗スタッフがログインしている() throws IOException, InterruptedException {
        店舗スタッフ = ログインした端末("staff");
    }

    @ならば("メニューに利用者管理が表示されない")
    public void メニューに出ない() throws IOException, InterruptedException {
        assertThat(店舗スタッフ.画面を開く("/retail-sales").body())
                .contains("href=\"/retail-sales\"")
                .doesNotContain("href=\"/users\"");
    }

    @かつ("利用者管理の画面を直接開くと拒否される")
    public void 直接開くと拒否() throws IOException, InterruptedException {
        assertThat(店舗スタッフ.画面を開く("/users").statusCode()).isEqualTo(403);
    }

    @前提("店舗スタッフが {int} 回続けてパスワードを間違えた")
    public void 続けて間違える(int 回数) throws IOException, InterruptedException {
        assertThat(回数).isEqualTo(ロックする回数);
        変更前の件数 = 監査の件数("ログイン失敗", "staff");
        店舗スタッフ = new 店舗の端末(port);
        for (int i = 0; i < 回数; i++) {
            店舗スタッフ.ログインを試みる("staff", "wrong-" + i);
        }
    }

    @ならば("正しいパスワードでもログインできない")
    public void 正しくても入れない() throws IOException, InterruptedException {
        assertThat(店舗スタッフ.ログインを試みる("staff", CucumberSpringConfiguration.PASSWORD)).isFalse();
    }

    @かつ("ログインの失敗が監査ログに残っている")
    public void 失敗が残る() {
        assertThat(監査の件数("ログイン失敗", "staff")).isGreaterThanOrEqualTo(変更前の件数 + ロックする回数);
    }

    @もし("専務がロックを解除する")
    public void 解除する() throws IOException, InterruptedException {
        専務 = ログインした端末("senmu");
        assertThat(専務.フォームを送る("/users", "/users/staff/unlock", Map.of()).statusCode()).isEqualTo(302);
    }

    @ならば("店舗スタッフはログインできる")
    public void 入れる() throws IOException, InterruptedException {
        assertThat(店舗スタッフ.ログインを試みる("staff", CucumberSpringConfiguration.PASSWORD)).isTrue();
    }

    @もし("店舗スタッフの役割に許す操作を変更する")
    public void 操作を変更する() throws IOException, InterruptedException {
        // 「専務がログインしている」は店頭販売のステップ定義にあるので、端末はここで作る。
        変更前の操作 = jdbcTemplate.queryForList(
                "SELECT \"操作\" FROM \"役割操作権限\" WHERE CAST(\"役割\" AS VARCHAR) = '店舗スタッフ'", String.class);
        専務 = ログインした端末("senmu");
        変更前の件数 = 監査の件数("権限変更", "senmu");
        assertThat(専務.フォームを送る("/permissions", "/permissions",
                        Map.of("role", "店舗スタッフ", "operations", "店頭販売")).statusCode())
                .isEqualTo(302);
    }

    @ならば("変更した人と内容が監査ログに残っている")
    public void 権限の変更が残る() {
        assertThat(監査の件数("権限変更", "senmu")).isEqualTo(変更前の件数 + 1);
        assertThat(jdbcTemplate.queryForObject(
                        "SELECT \"備考\" FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = '権限変更'"
                                + " ORDER BY \"ID\" DESC LIMIT 1",
                        String.class))
                .contains("店舗スタッフ");
    }

    /** 受け入れテストは DB を共有するので、変えた対応は戻す。 */
    @After
    public void 対応を戻す() {
        if (変更前の操作.isEmpty()) {
            return;
        }
        jdbcTemplate.update("DELETE FROM \"役割操作権限\" WHERE CAST(\"役割\" AS VARCHAR) = '店舗スタッフ'");
        変更前の操作.forEach(操作 -> jdbcTemplate.update(
                "INSERT INTO \"役割操作権限\" (\"役割\", \"操作\", \"作成者\", \"更新者\")"
                        + " VALUES (CAST('店舗スタッフ' AS \"役割\"), ?, 'system', 'system')",
                操作));
    }

    private 店舗の端末 ログインした端末(String loginId) throws IOException, InterruptedException {
        店舗の端末 端末 = new 店舗の端末(port);
        端末.ログインする(loginId, CucumberSpringConfiguration.PASSWORD);
        return 端末;
    }

    private int 監査の件数(String 操作, String loginId) {
        Integer 件数 = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM \"監査ログデータ\" WHERE CAST(\"操作\" AS VARCHAR) = ? AND \"ログインID\" = ?",
                Integer.class, 操作, loginId);
        return 件数 == null ? 0 : 件数;
    }
}
