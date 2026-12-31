package com.example.accounting.closing.presentation;

import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.application.期首残高の指示;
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
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.shared.操作者;
import com.example.accounting.testsupport.仕訳の例;
import com.example.accounting.testsupport.仕訳の準備;
import com.example.accounting.testsupport.役割の見本;
import com.example.accounting.testsupport.画面の呼び出し;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    @Autowired
    private 仕訳の確定 確定;

    @Autowired
    private 仕訳の訂正 訂正;

    @Autowired
    private 期首残高の登録 期首残高;

    @BeforeEach
    void 用意する() {
        準備.用意する();
        役割の見本.足す(jdbcTemplate);
    }

    @AfterEach
    void 記録を戻す() {
        役割の見本.消す(jdbcTemplate);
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
    void 期首残高がない最初の月は_警告を示し_承知しなければ申請できない() throws Exception {
        開く(四月).andExpect(content().string(allOf(
                containsString("期首残高が登録されていません"), containsString("name=\"withoutOpeningBalance\""),
                containsString(申請のボタン))));

        画面の呼び出し.用意する(context).perform(post(四月 + "/request").with(user("keiri")).with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("期首残高が登録されていません")));

        assertThat(状態(1)).isEqualTo("記帳可");
        assertThat(履歴()).isEmpty();
    }

    @Test
    void 期首残高を登録していれば_警告は出ない() throws Exception {
        期首残高.登録する(new 期首残高の指示(new 保存要求ID(UUID.randomUUID().toString()), new 仕訳明細の集まり(List.of(
                仕訳の例.行(1, 貸借区分.借方, "11410", 1_000, "99"), 仕訳の例.行(2, 貸借区分.貸方, "21510", 1_000, "99"))),
                List.of(), Optional.empty()), 経理);

        開く(四月).andExpect(content().string(not(containsString("期首残高が登録されていません"))));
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
    void 繰越がまだないので_翌年度の月は申請できない() throws Exception {
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027");
        String 翌年度の四月 = "/closing/2028/1";

        開く(翌年度の四月).andExpect(content().string(not(containsString(申請のボタン))));
        送る(翌年度の四月 + "/request").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("翌年度への繰越がまだないため")));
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

    @Test
    void 社長が承認すると締め済になり_戻せない() throws Exception {
        送る(四月 + "/request");

        開く(四月, "社長").andExpect(content().string(allOf(
                containsString("承認する"), containsString("差し戻す"),
                containsString("data-src=\"/financial-statements?to=2027-04-30\""),
                containsString("view=%E6%90%8D%E7%9B%8A%E8%A8%88%E7%AE%97%E6%9B%B8"),
                containsString("span=%E7%B4%AF%E8%A8%88"))));
        承認する(申請の番号()).andExpect(redirectedUrl(四月));

        assertThat(状態(1)).isEqualTo("締め済");
        assertThat(履歴()).containsExactly("申請", "承認");
        assertThat(監査の操作()).contains("締め承認");
        開く(四月, "社長").andExpect(content().string(allOf(
                containsString("締め済"), not(containsString("承認する")), not(containsString("差し戻す")))));
        送る(四月 + "/withdraw").andExpect(status().isUnprocessableContent());
        承認する(申請の番号()).andExpect(status().isUnprocessableContent());
    }

    @Test
    void 画面を開いた後に申請し直されていたら_古い画面からは承認も差し戻しもできない() throws Exception {
        送る(四月 + "/request");
        int 社長が見た申請 = 申請の番号();
        開く(四月, "社長").andExpect(content().string(containsString("name=\"request\" value=\"" + 社長が見た申請 + "\"")));
        送る(四月 + "/withdraw");
        送る(四月 + "/request");

        承認する(社長が見た申請).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("申請し直されています")));
        画面の呼び出し.用意する(context).perform(post(四月 + "/reject").param("reason", "確かめてください")
                        .param("request", "" + 社長が見た申請).with(user("社長")).with(csrf()))
                .andExpect(status().isUnprocessableContent());

        assertThat(状態(1)).isEqualTo("締め申請中");
        承認する(申請の番号()).andExpect(redirectedUrl(四月));
    }

    @Test
    void 承認の操作は_申請中の月の社長にだけ出す() throws Exception {
        開く(四月, "社長").andExpect(content().string(allOf(
                not(containsString("承認する")), not(containsString(申請のボタン)))));
        送る(四月 + "/request");

        開く(四月).andExpect(content().string(allOf(
                not(containsString("承認する")), not(containsString("差し戻す")))));
    }

    @Test
    void 差し戻しは理由が要り_理由は経理担当者にも見える() throws Exception {
        送る(四月 + "/request");

        差し戻す("  ").andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("差し戻しの理由を入力してください")));
        差し戻す("あ".repeat(201)).andExpect(status().isUnprocessableContent());
        assertThat(状態(1)).isEqualTo("締め申請中");

        差し戻す("売掛金の残高を確かめてください").andExpect(redirectedUrl(四月));

        assertThat(状態(1)).isEqualTo("記帳可");
        assertThat(履歴()).containsExactly("申請", "差し戻し");
        assertThat(監査の操作()).contains("締め差し戻し");
        開く(四月).andExpect(content().string(allOf(
                containsString("売掛金の残高を確かめてください"), containsString(申請のボタン))));
    }

    @Test
    void 差し戻しの理由は_申請し直した後も履歴に残る() throws Exception {
        送る(四月 + "/request");
        差し戻す("売掛金の残高を確かめてください");
        送る(四月 + "/request");

        開く(四月).andExpect(content().string(allOf(
                containsString("締めの履歴"), containsString("理由：売掛金の残高を確かめてください"))));
    }

    @Test
    void 承認のときにも_未確定の仕訳がないことを確かめ直す() throws Exception {
        下書きを作る("2027-04-10");
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め申請中' AS \"会計期間状態\")"
                + " WHERE \"月度\" = 1");

        承認する(申請の番号()).andExpect(status().isUnprocessableContent())
                .andExpect(content().string(containsString("未確定の仕訳が 1 件あります")));

        assertThat(状態(1)).isEqualTo("締め申請中");
    }

    @Test
    void その月に記帳した訂正と決算整理を_一覧で示す() throws Exception {
        var 元 = 確定する(仕訳の例.税込の売上("2027-04-10", 100_000));
        確定する(仕訳の例.税込の売上("2027-04-30", 7_000).決算整理にする());
        訂正.訂正する(new 訂正の指示(元.番号(), new 訂正の日付(LocalDate.parse("2027-05-12")),
                new 訂正理由("金額の入力誤り"), new 訂正要求ID(新しい要求()), Optional.empty()), 経理);

        開く(四月).andExpect(content().string(allOf(
                containsString("決算整理"), containsString("7,700"), not(containsString("金額の入力誤り")))));
        開く(五月).andExpect(content().string(allOf(
                containsString("金額の入力誤り"), containsString("110,000"), containsString("2027-04-10"),
                containsString("href=\"/journals/" + 元.番号().値() + "\""),
                containsString("訂正後（円）"), containsString("訂正の行の起票日と金額は、元の仕訳のものです"),
                containsString("<td class=\"number\">0（取り消し）</td>"))));
    }

    @Test
    void 締めの申請は社長に_差し戻しは経理担当者に_ヘッダーの印で知らせる() throws Exception {
        開く("/closing", "社長").andExpect(content().string(containsString("通知 0")));
        送る(四月 + "/request");

        開く("/trial-balance", "社長").andExpect(content().string(allOf(
                containsString("通知 1"), containsString("2027年4月の締めの申請が届いています"),
                containsString("href=\"" + 四月 + "\""))));
        開く(四月).andExpect(content().string(containsString("通知 0")));
        開く("/closing", "税理士").andExpect(status().isForbidden());
        開く("/trial-balance", "税理士").andExpect(content().string(not(containsString("通知 "))));

        差し戻す("売掛金の残高を確かめてください");

        開く("/journals").andExpect(content().string(allOf(
                containsString("通知 1"),
                containsString("2027年4月の締めが差し戻されました：売掛金の残高を確かめてください"))));
        開く("/closing", "社長").andExpect(content().string(containsString("通知 0")));

        送る(四月 + "/request");
        開く(四月).andExpect(content().string(containsString("通知 0")));
    }

    @Test
    void 締めの承認は_次の月の締めを申請するまで経理担当者に知らせる() throws Exception {
        送る(四月 + "/request");
        承認する(申請の番号()).andExpect(redirectedUrl(四月));

        開く("/journals").andExpect(content().string(allOf(
                containsString("通知 1"), containsString("2027年4月の締めが承認されました"),
                containsString("href=\"" + 四月 + "\""))));
        開く("/closing", "社長").andExpect(content().string(containsString("通知 0")));

        送る(五月 + "/request");
        開く("/journals").andExpect(content().string(containsString("通知 0")));
    }

    /** 翌年度の月は繰越ができるまで締められないので、決算月の通知は日数で消す（IT7 の決めること 5）。 */
    @Test
    void 決算月の締めの承認は_30日たつと知らせない() throws Exception {
        jdbcTemplate.update("UPDATE \"会計期間マスタ\" SET \"会計期間状態\" = CAST('締め済' AS \"会計期間状態\") "
                + "WHERE \"決算期\" = 2027 AND \"月度\" < 12");
        String 決算月 = "/closing/2027/12";
        送る(決算月 + "/request").andExpect(redirectedUrl(決算月));
        画面の呼び出し.用意する(context).perform(post(決算月 + "/approve").param("request", "" + 申請の番号())
                .with(user("社長")).with(csrf())).andExpect(redirectedUrl(決算月));

        承認の日時を前にする(29);
        開く("/journals").andExpect(content().string(containsString("通知 1")));
        承認の日時を前にする(31);
        開く("/journals").andExpect(content().string(containsString("通知 0")));
    }

    private void 承認の日時を前にする(int 日数) {
        jdbcTemplate.update("UPDATE \"会計期間履歴データ\" SET \"操作日時\" = ? WHERE CAST(\"締め操作\" AS VARCHAR) = '承認'",
                LocalDateTime.now().minusDays(日数));
    }

    private 確定仕訳 確定する(仕訳の内容 内容) {
        var 下書き = 保存.保存する(new 保存要求ID(新しい要求()), 内容, 経理).下書き();
        return 確定.確定する(下書き.番号(), 1, new 確定要求ID(新しい要求()), 経理);
    }

    private static String 新しい要求() {
        return UUID.randomUUID().toString();
    }

    private ResultActions 開く(String path, String 利用者) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(path).with(user(利用者)));
    }

    private ResultActions 承認する(int 見た申請) throws Exception {
        return 画面の呼び出し.用意する(context).perform(
                post(四月 + "/approve").param("request", "" + 見た申請).with(user("社長")).with(csrf()));
    }

    private int 申請の番号() {
        return Objects.requireNonNull(jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(\"ID\"), 0) FROM \"会計期間履歴データ\"", Integer.class));
    }

    private ResultActions 差し戻す(String 理由) throws Exception {
        return 画面の呼び出し.用意する(context).perform(
                post(四月 + "/reject").param("reason", 理由).param("request", "" + 申請の番号()).with(user("社長")).with(csrf()));
    }

    private void 下書きを作る(String 日付) {
        保存.保存する(new 保存要求ID(UUID.randomUUID().toString()), 仕訳の例.税込の売上(日付, 1_000), 経理);
    }

    private ResultActions 開く(String path) throws Exception {
        return 画面の呼び出し.用意する(context).perform(get(path).with(user("keiri")));
    }

    private ResultActions 送る(String path) throws Exception {
        // 期首残高がないことは承知して送る。承知しない場合は、専用のテストで確かめる。
        return 画面の呼び出し.用意する(context).perform(post(path).param("withoutOpeningBalance", "true")
                .with(user("keiri")).with(csrf()));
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
