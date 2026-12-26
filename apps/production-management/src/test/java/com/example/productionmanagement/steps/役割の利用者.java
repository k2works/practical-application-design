package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.spring.ScenarioScope;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

/** 1 つのシナリオの中で、役割を 1 つだけ持つ利用者に替わる。 */
@ScenarioScope
public class 役割の利用者 {

    private static final String パスワード = "demo-user-only";
    private static final Map<String, String> ログインID = Map.of(
            "営業", "demo-sales", "生産管理課", "demo-planner", "品質管理課", "demo-inspector");

    private final Map<String, Boolean> ログイン済み = new HashMap<>();

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;

    public void 替わる(String 役割) throws IOException, InterruptedException {
        画面.使う人を替える(役割);
        if (ログイン済み.putIfAbsent(役割, true) == null) {
            用意する(ログインID.get(役割), 役割);
            assertThat(画面.送信する("/login", "/login",
                    Map.of("username", ログインID.get(役割), "password", パスワード)).body()).contains("<h1>ホーム</h1>");
        }
    }

    private void 用意する(String 利用者, String 役割) {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "仮パスワード",
                    "作成者", "更新者")
                VALUES (?, ?, '100', ?, FALSE, 'test', 'test') ON CONFLICT ("ログインID") DO NOTHING""",
                利用者, 役割 + "の利用者", encoder.encode(パスワード));
        jdbcTemplate.update("""
                INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
                SELECT "利用者ID", CAST(? AS "役割"), 'test', 'test' FROM "利用者マスタ" WHERE "ログインID" = ?
                ON CONFLICT DO NOTHING""", 役割, 利用者);
    }
}
