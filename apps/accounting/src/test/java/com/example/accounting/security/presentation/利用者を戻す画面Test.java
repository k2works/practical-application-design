package com.example.accounting.security.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.記録の初期化;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.context.WebApplicationContext;

/** 無効にした利用者を戻し、氏名と連絡先を直す（IT3 の決定 5）。 */
@SpringBootTest
@ActiveProfiles("dev")
class 利用者を戻す画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String 元のハッシュ;

    @BeforeEach
    void 利用者を足す() {
        役割の見本.足す(jdbcTemplate);
        元のハッシュ = 値("パスワードハッシュ");
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
        記録の初期化.戻す(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"利用者名\" = '経理担当者', \"連絡先\" = NULL"
                + " WHERE \"ログインID\" = 'keiri'");
        // 同じ DB を使うほかのテストは、起動時のパスワードでログインする。
        jdbcTemplate.update("UPDATE \"利用者マスタ\" SET \"パスワードハッシュ\" = ? WHERE \"ログインID\" = 'keiri'", 元のハッシュ);
    }

    @Test
    void 確かめてから戻し_仮のパスワードで本人が決め直す() throws Exception {
        呼ぶ(post("/users/keiri/deactivate").with(csrf()));
        String 前のハッシュ = 値("パスワードハッシュ");

        assertThat(本文(get("/users/keiri/activate"))).contains("keiri を有効に戻します", "仮のパスワード");
        MvcResult 結果 = 呼ぶ(post("/users/keiri/activate").with(csrf()));

        assertThat((String) 結果.getFlashMap().get("temporary")).isNotBlank();
        assertThat(値("利用者状態")).isEqualTo("有効");
        assertThat(値("初回設定済")).isEqualToIgnoringCase("false");
        assertThat(値("役割")).isEqualTo("経理担当者");
        assertThat(値("停止日時")).isNull();
        assertThat(値("パスワードハッシュ")).isNotEqualTo(前のハッシュ);
        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains("sekinin/変更/成功/利用者マスタ/keiri/UPDATE");
    }

    @Test
    void 有効な利用者は戻せない() throws Exception {
        assertThat(呼ぶ(post("/users/keiri/activate").with(csrf())).getFlashMap().get("error").toString())
                .contains("無効な利用者ではありません");
    }

    @Test
    void 氏名と連絡先を直し_誤りは理由を示す() throws Exception {
        assertThat(本文(get("/users/keiri/profile"))).contains("value=\"経理担当者\"");

        呼ぶ(post("/users/keiri/profile").with(csrf()).param("name", "山田 花子").param("contact", "内線 12")
                .param("version", 版()));

        assertThat(値("利用者名")).isEqualTo("山田 花子");
        assertThat(値("連絡先")).isEqualTo("内線 12");
        assertThat(監査の読み取り.すべて(jdbcTemplate)).contains("sekinin/変更/成功/利用者マスタ/keiri/UPDATE");
        MvcResult 誤り = 呼ぶ(post("/users/keiri/profile").with(csrf()).param("version", 版())
                .param("name", " ").param("contact", ""));
        assertThat(誤り.getResponse().getStatus()).isEqualTo(422);
        assertThat(誤り.getResponse().getContentAsString()).contains("氏名を 100 文字までで入力してください");
    }

    @Test
    void 画面を開いた後に直された利用者は_上書きしない() throws Exception {
        String 古い版 = 版();
        呼ぶ(post("/users/keiri/profile").with(csrf()).param("name", "山田 花子").param("contact", "")
                .param("version", 古い版));

        MvcResult 結果 = 呼ぶ(post("/users/keiri/profile").with(csrf()).param("name", "後の人").param("contact", "")
                .param("version", 古い版));

        assertThat(結果.getResponse().getStatus()).isEqualTo(409);
        assertThat(結果.getResponse().getContentAsString()).contains("他の人が先に更新しました。", "value=\"山田 花子\"");
        assertThat(値("利用者名")).isEqualTo("山田 花子");
    }

    private String 版() {
        return 値("バージョン");
    }

    private MvcResult 呼ぶ(MockHttpServletRequestBuilder 要求) throws Exception {
        return 画面の呼び出し.用意する(context).perform(要求.with(user("sekinin"))).andReturn();
    }

    private String 本文(MockHttpServletRequestBuilder 要求) throws Exception {
        return 呼ぶ(要求).getResponse().getContentAsString();
    }

    private String 値(String 列) {
        Map<String, Object> 行 = jdbcTemplate.queryForMap(
                "SELECT CAST(\"" + 列 + "\" AS VARCHAR) AS v FROM \"利用者マスタ\" WHERE \"ログインID\" = 'keiri'");
        return (String) 行.values().iterator().next();
    }
}
