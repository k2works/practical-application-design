package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** 仕訳入力の画面（S-02）が出す選択肢。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳入力画面Test {

    private static final String 科目がないときの案内 = "仕訳に使える勘定科目がありません。";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 仕訳に使える科目と税区分だけを選べる() throws Exception {
        準備.用意する();

        assertThat(画面()).containsSubsequence(">11410 売掛金<", ">21510 仮受消費税<", ">41110 売上高<",
                        ">課税売上 10 %<", ">課税売上 8 %（軽減）<", ">対象外<")
                .doesNotContain("10000 資産", 科目がないときの案内);
    }

    @Test
    void 科目がなければ_先に登録するよう案内する() throws Exception {
        assertThat(画面()).contains(科目がないときの案内);
    }

    private String 画面() throws Exception {
        return 画面の呼び出し.用意する(context).perform(get("/journals/new").with(user("keiri")))
                .andReturn().getResponse().getContentAsString();
    }
}
