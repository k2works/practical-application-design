package com.example.productionmanagement.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.ja.前提;
import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

public class 製品Steps {

    private static final String 利用者 = "demo-planner";
    private static final String パスワード = "demo-planner-only";

    @Autowired
    private 画面の操作 画面;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder encoder;

    /** 利用者の登録の画面は 2-2 で作る。それまでは、DB に直接用意する。 */
    @前提("生産管理課の利用者がログインしている")
    public void 生産管理課の利用者がログインしている() throws IOException, InterruptedException {
        jdbcTemplate.update("""
                INSERT INTO "利用者マスタ" ("ログインID", "利用者名", "部門コード", "パスワードハッシュ", "仮パスワード",
                    "作成者", "更新者")
                VALUES (?, '生産管理課の利用者', '100', ?, FALSE, 'test', 'test') ON CONFLICT ("ログインID") DO NOTHING""",
                利用者, encoder.encode(パスワード));
        jdbcTemplate.update("""
                INSERT INTO "利用者役割" ("利用者ID", "役割", "作成者", "更新者")
                SELECT "利用者ID", '生産管理課', 'test', 'test' FROM "利用者マスタ" WHERE "ログインID" = ?
                ON CONFLICT DO NOTHING""", 利用者);

        HttpResponse<String> 応答 = 画面.送信する("/login", "/login", Map.of("username", 利用者, "password", パスワード));

        assertThat(応答.body()).contains("<h1>ホーム</h1>");
    }

    @前提("プレス加工製品「{}」を登録している")
    public void プレス加工製品を登録している(String 製品名) throws IOException, InterruptedException {
        HttpResponse<String> 応答 = 画面.送信する("/masters/products/new", "/masters/products",
                Map.of("name", 製品名, "category", "プレス加工製品", "material", "アルミ"));

        assertThat(応答.body()).contains("を登録しました", 製品名);
    }
}
