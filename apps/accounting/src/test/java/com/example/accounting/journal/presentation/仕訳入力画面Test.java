package com.example.accounting.journal.presentation;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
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

    @Autowired
    private 下書きの保存 保存;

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
    void 有効な取引先と製品を選べる() throws Exception {
        準備.用意する();
        仕訳の例.内訳のマスタを用意する(jdbcTemplate);
        jdbcTemplate.update("UPDATE \"製品マスタ\" SET \"有効\" = FALSE WHERE \"製品コード\" = 'P-002'");

        assertThat(画面()).contains(">C-001 見本の取引先<", ">P-001 見本の製品<").doesNotContain("P-002");
    }

    @Test
    void ない仕訳の修正と複製は404で理由を示す() throws Exception {
        準備.用意する();

        for (String 住所 : List.of("/journals/99999/edit", "/journals/99999/copy")) {
            画面の呼び出し.用意する(context).perform(get(住所).with(user("keiri")))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string(containsString("仕訳が見つかりません。")));
        }
    }

    @Test
    void 科目がなければ_先に登録するよう案内する() throws Exception {
        assertThat(画面()).contains(科目がないときの案内);
    }

    @Test
    void 決算整理の入力は_締めていない最初の月の末日と区分が決まって始まる() throws Exception {
        準備.用意する();

        assertThat(画面("/journals/new?category=決算整理"))
                .contains("value=\"2027-04-30\"", "value=\"決算整理\" selected=\"selected\"");

        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"月度\" = 1");
        assertThat(画面("/journals/new?category=決算整理")).contains("value=\"2027-05-31\"");
    }

    @Test
    void 決算整理の仕訳を複製すると_区分と対象の月の末日が入る() throws Exception {
        準備.用意する();
        int 番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()),
                仕訳の例.税込の売上("2027-04-30", 1_000).決算整理にする(), new 操作者("keiri")).下書き().番号().値();

        assertThat(画面("/journals/" + 番号 + "/copy"))
                .contains("value=\"2027-04-30\"", "value=\"決算整理\" selected=\"selected\"", "見本の売上");
    }

    @Test
    void 締めた月の決算整理を複製すると_締めていない月の末日が入る() throws Exception {
        準備.用意する();
        int 番号 = 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()),
                仕訳の例.税込の売上("2027-04-30", 1_000).決算整理にする(), new 操作者("keiri")).下書き().番号().値();
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"月度\" = 1");

        assertThat(画面("/journals/" + 番号 + "/copy"))
                .contains("value=\"2027-05-31\"", "value=\"決算整理\" selected=\"selected\"");
    }

    private String 画面() throws Exception {
        return 画面("/journals/new");
    }

    private String 画面(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user("keiri")))
                .andReturn().getResponse().getContentAsString();
    }
}
