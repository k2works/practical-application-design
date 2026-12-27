package com.example.accounting.journal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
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

/** 仕訳を確定する API の形と、誤りの示し方（US-10）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 仕訳の確定APITest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 下書きの保存 保存;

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
    void 確定すると仕訳番号を返し_再送にも同じ応答を返す() throws Exception {
        int 番号 = 下書き(仕訳の例.税込の売上("2027-04-10", 100_000));

        String 最初 = 送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 1}").andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(番号))
                .andExpect(jsonPath("$.status").value("確定"))
                .andExpect(jsonPath("$.journalNumber").value("J-2027-000001"))
                .andExpect(jsonPath("$.debitTotal").value(110_000))
                .andExpect(jsonPath("$.creditTotal").value(110_000))
                .andReturn().getResponse().getContentAsString();

        送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 1}").andExpect(status().isOk())
                .andExpect(content().json(最初));
    }

    @Test
    void 確定済みは409で_付いている仕訳番号を返す() throws Exception {
        int 番号 = 下書き(仕訳の例.税込の売上("2027-04-10", 1_000));
        送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 1}");

        送る(番号, "{\"requestId\": \"confirm-2\", \"version\": 1}").andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_CONFIRMED"))
                .andExpect(jsonPath("$.journalNumber").value("J-2027-000001"));
    }

    @Test
    void 確定した後に保存を再送すると_確定した状態と仕訳番号を返す() throws Exception {
        String 保存の要求 = """
                {"requestId": "save-1", "entryDate": "2027-04-10", "type": "通常", "description": "見本の売上", "lines": [
                 {"side": "借方", "accountCode": "11410", "amount": 100, "taxCode": "99"},
                 {"side": "貸方", "accountCode": "41110", "amount": 100, "taxCode": "10"}]}""";
        送る("/api/v1/journals", 保存の要求).andExpect(jsonPath("$.status").value("下書き"))
                .andExpect(jsonPath("$.journalNumber").isEmpty());
        int 番号 = jdbcTemplate.queryForList("SELECT \"ID\" FROM \"仕訳\"", Integer.class).getFirst();
        送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 1}");

        送る("/api/v1/journals", 保存の要求).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("確定"))
                .andExpect(jsonPath("$.journalNumber").value("J-2027-000001"))
                .andExpect(jsonPath("$.confirmable").value(false));
    }

    @Test
    void 同じ要求でほかの仕訳を確定すると409にする() throws Exception {
        送る(下書き(仕訳の例.税込の売上("2027-04-10", 1_000)), "{\"requestId\": \"confirm-1\", \"version\": 1}");

        送る(下書き(仕訳の例.税込の売上("2027-04-10", 1_000)), "{\"requestId\": \"confirm-1\", \"version\": 1}")
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("REQUEST_ID_CONFLICT"));
    }

    @Test
    void 確定できない仕訳は422で理由を返す() throws Exception {
        int 番号 = 下書き(仕訳の例.仕訳("2027-04-10", 仕訳の例.行(1, 貸借区分.借方, "11410", 100, "99")));

        送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 1}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("NOT_CONFIRMABLE"))
                .andExpect(jsonPath("$.reasons.length()").value(2))
                .andExpect(jsonPath("$.reasons[0]").value("貸借が一致していません。借方が 100 円多くなっています。"));
        送る(番号, "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE"));
    }

    @Test
    void ない仕訳は404_番号でなければ400にする() throws Exception {
        送る(-1, "{\"requestId\": \"confirm-1\", \"version\": 1}").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
        送る("/api/v1/journals/abc/confirm", "{\"requestId\": \"confirm-1\", \"version\": 1}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void 確かめた版と違えば409にし_版がない要求は422にする() throws Exception {
        int 番号 = 下書き(仕訳の例.税込の売上("2027-04-10", 1_000));

        送る(番号, "{\"requestId\": \"confirm-1\", \"version\": 0}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("VERSION_CONFLICT"))
                .andExpect(jsonPath("$.detail").value("ほかの人が直しました。開き直して確かめてください。"));
        送る(番号, "{\"requestId\": \"confirm-1\"}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BUSINESS_RULE"));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM \"仕訳\" WHERE \"仕訳状態\" = '確定'", Integer.class)).isZero();
    }

    private int 下書き(仕訳の内容 内容) {
        return 保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, new 操作者("keiri")).下書き().番号().値();
    }

    private ResultActions 送る(int 番号, String 内容) throws Exception {
        return 送る("/api/v1/journals/" + 番号 + "/confirm", 内容);
    }

    private ResultActions 送る(String 宛先, String 内容) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post(宛先)
                .with(user("keiri")).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(内容));
    }
}
