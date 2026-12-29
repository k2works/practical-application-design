package com.example.accounting.steps;

import com.example.accounting.testsupport.記録の初期化;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** IT4 のデモ項目で使う端末。シナリオごとに記録を戻し、手順の定義の間で共有する。 */
public class IT4の端末 {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private 経理の端末 開いている端末;

    @Before("@demo-IT4")
    public void 記録を戻して端末を用意する() {
        記録の初期化.戻す(jdbcTemplate);
        開いている端末 = new 経理の端末(port);
    }

    @After("@demo-IT4")
    public void 端末を片付ける() {
        開いている端末.close();
        // 訂正の関係は仕訳を指すので、ほかのシナリオが仕訳を消せるように、ここで戻す。
        記録の初期化.戻す(jdbcTemplate);
    }

    経理の端末 端末() {
        return 開いている端末;
    }

    /** 責任者が会計年度を作り、経理担当者がログインして科目を登録する。 */
    void 会計年度と科目を用意する(Stream<String> 科目の名前) {
        try (経理の端末 責任者の端末 = new 経理の端末(port)) {
            責任者の端末.ログインする("sekinin", CucumberSpringConfiguration.責任者のパスワード);
            責任者の端末.会計年度を作る(LocalDate.of(2027, 4, 1));
        }
        開いている端末.ログインする("keiri", CucumberSpringConfiguration.PASSWORD);
        科目の名前.map(見本の科目::名前で選ぶ).forEach(開いている端末::勘定科目を登録する);
    }
}
