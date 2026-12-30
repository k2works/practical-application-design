package com.example.accounting.closing.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.画面の呼び出し;
import com.example.accounting.testsupport.記録の初期化;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.WebApplicationContext;

/** 月次締めの画面（S-07、US-17）。 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(仕訳の準備.class)
class 締め画面Test {

    private static final 操作者 経理 = new 操作者("keiri");
    private static final String 四月 = "/closing/2027/1";
    private static final String 五月 = "/closing/2027/2";
    private static final String 申請のボタン = "締めを申請する";
    private static final String 取り下げのボタン = "申請を取り下げる";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private 仕訳の準備 準備;

    @Autowired
    private 下書きの保存 保存;

    @BeforeEach
    void 用意する() {
        準備.用意する();
    }

    @AfterEach
    void 記録を戻す() {
        記録の初期化.戻す(jdbcTemplate);
    }

    @Test
    void 条件を満たす月は_申請すると締め申請中になる() throws Exception {
        開く(四月).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("記帳可"), containsString("0 件"), containsString(申請のボタン),
                not(containsString(取り下げのボタン)), containsString(">月次締め</a>"))));

        送る(四月 + "/request").andExpect(redirectedUrl(四月));

        開く(四月).andExpect(content().string(allOf(
                containsString("締め申請中"), containsString("keiri"), containsString(取り下げのボタン),
                not(containsString(申請のボタン)))));
        開く("/closing").andExpect(content().string(containsString("締め申請中")));
        assertThat(履歴()).containsExactly("申請");
        assertThat(監査の操作()).contains("締め申請");
    }

    @Test
    void 申請した月には_下書きを作れない() throws Exception {
        送る(四月 + "/request");

        assertThatThrownBy(() -> 下書きを作る("2027-04-10")).isInstanceOf(起票日の誤り.class);
    }

    @Test
    void 未確定の仕訳がある月は申請できず_その一覧へのリンクを示す() throws Exception {
        下書きを作る("2027-04-10");

        開く(四月).andExpect(content().string(allOf(
                containsString("1 件"), not(containsString(申請のボタン)),
                containsString("未確定の仕訳の一覧"),
                containsString("from=2027-04-01&amp;to=2027-04-30&amp;status="))));
        送る(四月 + "/request").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("未確定の仕訳が 1 件あります")));
        assertThat(状態(1)).isEqualTo("記帳可");
        assertThat(履歴()).isEmpty();
    }

    @Test
    void 前の期間が締め済でなければ_申請できない() throws Exception {
        開く(五月).andExpect(content().string(not(containsString(申請のボタン))));
        送る(五月 + "/request").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("前の期間が締め済ではありません")));
        assertThat(状態(2)).isEqualTo("記帳可");
    }

    @Test
    void 承認の前なら取り下げて_記帳可に戻せる() throws Exception {
        送る(四月 + "/request");

        送る(四月 + "/withdraw").andExpect(redirectedUrl(四月));

        assertThat(状態(1)).isEqualTo("記帳可");
        assertThat(履歴()).containsExactly("申請", "取り下げ");
        assertThat(監査の操作()).contains("締め取り下げ");
        下書きを作る("2027-04-10");
    }

    @Test
    void 状態に合わない操作は断る() throws Exception {
        送る(四月 + "/withdraw").andExpect(status().isUnprocessableContent());
        送る(四月 + "/request");
        送る(四月 + "/request").andExpect(status().isUnprocessableContent());

        assertThat(履歴()).containsExactly("申請");
    }

    @Test
    void ない期間は_理由を示す() throws Exception {
        開く("/closing/2040/1").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("その会計期間はありません")));
    }

    private void 下書きを作る(String 日付) {
        保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 仕訳の例.税込の売上(日付, 1_000), 経理);
    }

    private ResultActions 開く(String path) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(path).with(user("keiri")));
    }

    private ResultActions 送る(String path) throws Exception {
        return 画面の呼び出し.用意する(context).perform(post(path).with(user("keiri")).with(csrf()));
    }

    private String 状態(int 月度) {
        return jdbcTemplate.queryForObject("SELECT CAST(\"会計期間状態\" AS VARCHAR) FROM \"会計期間マスタ\""
                + " WHERE \"決算期\" = 2027 AND \"月度\" = ?", String.class, 月度);
    }

    private List<String> 履歴() {
        return jdbcTemplate.queryForList(
                "SELECT CAST(\"締め操作\" AS VARCHAR) FROM \"会計期間履歴データ\" ORDER BY \"ID\"", String.class);
    }

    private List<String> 監査の操作() {
        return jdbcTemplate.queryForList(
                "SELECT CAST(\"操作\" AS VARCHAR) FROM \"監査ログデータ\" ORDER BY \"ID\"", String.class);
    }
}
