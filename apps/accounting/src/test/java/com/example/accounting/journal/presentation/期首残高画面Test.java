package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.context.WebApplicationContext;

/** 期首残高の画面と API（S-13、US-06）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 期首残高画面Test {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 画面は_貸借対照表の科目だけを並べる() throws Exception {
        jdbcTemplate.update("UPDATE \"勘定科目マスタ\" SET \"取引先必須\" = TRUE WHERE \"勘定科目コード\" = '11410'");

        assertThat(画面("/opening-balance"))
                .contains("期首残高", "2027-04-01", "data-account=\"21510\"", "data-partner-account=\"11410\"", "内訳を追加",
                        "借方の合計", "貸方の合計", "差額", "期首残高を確定する", ">期首残高</a>")
                .doesNotContain("data-account=\"41110\"");
    }

    @Test
    void 確定すると番号を返し_画面は登録済みを示し_詳細に訂正するを出さない() throws Exception {
        登録を送る(1_000, 1_000).andExpect(status().isOk())
                .andExpect(jsonPath("$.journalNumber").value("J-2027-000001"));
        int 番号 = jdbcTemplate.queryForList("SELECT \"ID\" FROM \"仕訳\"", Integer.class).getFirst();

        assertThat(画面("/opening-balance"))
                .contains("期首残高は登録済みです", "href=\"/journals/" + 番号 + "\"")
                .doesNotContain("期首残高を確定する");
        assertThat(画面("/journals/" + 番号)).doesNotContain("/correction\"", "/copy\"")
                .contains("<a href=\"/opening-balance\">期首残高の画面を開く</a>");
        画面の呼び出し.用意する(context).perform(get("/journals/" + 番号 + "/copy").with(user("keiri")))
                .andExpect(status().isConflict());
    }

    @Test
    void 最初の月を締めた後は_訂正で直すことと期首残高の仕訳の一覧を案内する() throws Exception {
        最初の月の状態にする("締め済");

        assertThat(画面("/opening-balance"))
                .contains("最初の会計期間は締めたので", "href=\"/journals?category=%E6%9C%9F%E9%A6%96%E6%AE%8B%E9%AB%98\"")
                .doesNotContain("期首残高を確定する");
    }

    @Test
    void 締めの申請中は_申請を取り下げる案内を出す() throws Exception {
        最初の月の状態にする("締め申請中");

        assertThat(画面("/opening-balance")).contains("締めを申請中", "href=\"/closing/2027/1\"")
                .doesNotContain("期首残高を確定する");
    }

    private void 最初の月の状態にする(String 状態) {
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST(? AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" = 1", 状態);
    }

    @Test
    void 貸借が一致しなければ_理由を返す() throws Exception {
        登録を送る(1_000, 900).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("NOT_CONFIRMABLE"));
    }

    @Test
    void 登録済みなら_今の残高を入れた欄と_登録し直すを出し_登録し直せる() throws Exception {
        登録を送る(1_000, 1_000).andExpect(status().isOk());
        int 元 = jdbcTemplate.queryForList("SELECT \"ID\" FROM \"仕訳\"", Integer.class).getFirst();

        assertThat(画面("/opening-balance"))
                .contains("期首残高を登録し直す", "data-replaces=\"" + 元 + "\"", "value=\"1000\"");

        送る("""
                {"requestId":"%s","replaces":%d,"lines":[{"side":"借方","accountCode":"11410","amount":2000},\
                 {"side":"貸方","accountCode":"21510","amount":2000}]}""".formatted(UUID.randomUUID(), 元))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.journalNumber").value("J-2027-000003"));
        assertThat(画面("/opening-balance")).contains("J-2027-000003", "value=\"2000\"");
    }

    @Test
    void 内訳の合計が合わなければ_差額の理由を返す() throws Exception {
        jdbcTemplate.update("UPDATE \"勘定科目マスタ\" SET \"取引先必須\" = TRUE WHERE \"勘定科目コード\" = '11410'");

        送る("""
                {"requestId":"%s","totals":[{"side":"借方","accountCode":"11410","amount":1000}],\
                 "lines":[{"side":"貸方","accountCode":"21510","amount":1000}]}""".formatted(UUID.randomUUID()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail")
                        .value("科目 11410（売掛金）の内訳の合計が、科目の残高と合いません（差額 1,000 円）。"));
    }

    private ResultActions 送る(String 本文) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post("/api/v1/opening-balance")
                .with(user("keiri")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(本文));
    }

    private ResultActions 登録を送る(int 借方, int 貸方) throws Exception {
        String 本文 = """
                {"requestId":"%s","lines":[{"side":"借方","accountCode":"11410","amount":%d},\
                 {"side":"貸方","accountCode":"21510","amount":%d}]}""".formatted(UUID.randomUUID(), 借方, 貸方);
        return 送る(本文);
    }

    private String 画面(String 住所) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(住所).with(user("keiri")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
