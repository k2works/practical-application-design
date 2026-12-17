package com.example.salesmanagement.proposal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** S-07 案内作成の、下書きの保存・再開・破棄と、宛名一覧（印刷用）（US-18 の一部）。 */
// 宛名一覧は上限を超えると断る。ほかのテストの顧客が積み上がっても落ちないよう、上限を大きくする（共有 DB を書き換えない。IT12 M9）
@SpringBootTest(properties = "sales.proposal.list-limit=100000")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 案内下書き画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 案内可否の変更 案内可否変更;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 店頭販売の確定 確定;

    @Autowired
    private JdbcTemplate jdbc;

    private final ListAppender<ILoggingEvent> 収集 = new ListAppender<>();
    private final Level 元のレベル = ルートのログ().getLevel();

    @AfterEach
    void ログの収集をやめる() {
        ルートのログ().detachAppender(収集);
        ルートのログ().setLevel(元のレベル);
    }

    @Test
    void 保存すると下書きの一覧へ移り_件名が出る() throws Exception {
        String 件名 = "春のご案内 " + 短い乱数();
        購入する(顧客を登録する("保存 " + 短い乱数(), null), 商品を登録する());

        mockMvc.perform(保存(件名, "本文です", null).param("category", "PROC"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns/drafts"));

        mockMvc.perform(get("/campaigns/drafts")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(件名)))
                .andExpect(content().string(Matchers.containsString("再開する")));
    }

    @Test
    void 下書きがないときは_ないと出る() throws Exception {
        jdbc.update("UPDATE \"案内下書き\" SET \"破棄日時\" = CURRENT_TIMESTAMP WHERE \"破棄日時\" IS NULL");

        mockMvc.perform(get("/campaigns/drafts")).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("下書きはありません")));
    }

    @Test
    void 再開すると_条件と除外と件名と本文が戻り_除外は重なる() throws Exception {
        String 外す氏名 = "外す " + 短い乱数();
        String 残す氏名 = "残す " + 短い乱数();
        顧客番号 外す = 顧客を登録する(外す氏名, null);
        購入する(外す, 商品を登録する());
        購入する(顧客を登録する(残す氏名, null), 商品を登録する());
        String 件名 = "再開 " + 短い乱数();
        mockMvc.perform(保存(件名, "再開する本文", 外す).param("category", "PROC").param("period", "within").param("days", "30"))
                .andExpect(status().is3xxRedirection());

        String html = mockMvc.perform(get("/campaigns").param("draft", 番号(件名)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(html).contains(件名, "再開する本文", "保存した下書きを開いています", "除外した顧客（1 件）");
        assertThat(html.indexOf(外す氏名)).isGreaterThan(html.indexOf("除外した顧客（1 件）"));
        assertThat(html.indexOf(残す氏名)).isLessThan(html.indexOf("除外した顧客（1 件）"));
        assertThat(html).contains("value=\"30\"").contains("value=\"within\"");
    }

    @Test
    void 再開は_抽出の監査を増やさない() throws Exception {
        購入する(顧客を登録する("監査 " + 短い乱数(), null), 商品を登録する());
        String 件名 = "監査 " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        int 前 = 監査の数("案内抽出");

        mockMvc.perform(get("/campaigns").param("draft", 番号(件名))).andExpect(status().isOk());

        assertThat(監査の数("案内抽出")).isEqualTo(前);
    }

    @Test
    void 再開した画面から直して保存すると_同じ下書きが更新される() throws Exception {
        購入する(顧客を登録する("更新 " + 短い乱数(), null), 商品を登録する());
        String 件名 = "更新前 " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        String 番号 = 番号(件名);
        int 前 = 下書きの数();

        mockMvc.perform(保存(件名 + " 更新後", "新しい本文", null).param("category", "PROC").param("draft", 番号))
                .andExpect(status().is3xxRedirection());

        assertThat(下書きの数()).isEqualTo(前);
        assertThat(jdbc.queryForObject("SELECT \"件名\" FROM \"案内下書き\" WHERE \"案内下書きID\" = ?", String.class, 番号))
                .isEqualTo(件名 + " 更新後");
    }

    @Test
    void 件名や本文が空なら_保存を断り_入力を残す() throws Exception {
        購入する(顧客を登録する("断る " + 短い乱数(), null), 商品を登録する());
        int 前 = 下書きの数();

        mockMvc.perform(保存("", "残る本文", null).param("category", "PROC"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("件名を入力してください")))
                .andExpect(content().string(Matchers.containsString("残る本文")));
        mockMvc.perform(保存("件名だけ", " ", null).param("category", "PROC"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("本文を入力してください")));

        assertThat(下書きの数()).isEqualTo(前);
    }

    @Test
    void 件名が101文字なら断る() throws Exception {
        購入する(顧客を登録する("長い " + 短い乱数(), null), 商品を登録する());

        mockMvc.perform(保存("あ".repeat(101), "本文", null).param("category", "PROC"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("件名は 100 文字までです")));
    }

    @Test
    void 条件が1つもないと_保存を断る() throws Exception {
        int 前 = 下書きの数();

        mockMvc.perform(保存("件名", "本文", null))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("条件を 1 つ以上指定してください")));

        assertThat(下書きの数()).isEqualTo(前);
    }

    @Test
    void 破棄は_確認のチェックがなければ断り_あれば一覧から消える() throws Exception {
        購入する(顧客を登録する("破棄 " + 短い乱数(), null), 商品を登録する());
        String 件名 = "破棄する " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        String 番号 = 番号(件名);

        mockMvc.perform(post("/campaigns/drafts/" + 番号 + "/discard").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("チェックを入れてください")))
                .andExpect(content().string(Matchers.containsString(件名)));
        mockMvc.perform(post("/campaigns/drafts/" + 番号 + "/discard").param("confirmed", "yes").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns/drafts"));

        mockMvc.perform(get("/campaigns/drafts"))
                .andExpect(content().string(Matchers.not(Matchers.containsString(件名))));
        mockMvc.perform(get("/campaigns").param("draft", 番号))
                .andExpect(content().string(Matchers.containsString("見つかりません")));
    }

    @Test
    void 下書きの一覧にも表にも_氏名は出ない() throws Exception {
        String 氏名 = "秘密 " + 短い乱数();
        顧客番号 外す = 顧客を登録する(氏名, null);
        購入する(外す, 商品を登録する());
        mockMvc.perform(保存("氏名のない件名", "本文", 外す).param("category", "PROC")).andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/campaigns/drafts"))
                .andExpect(content().string(Matchers.not(Matchers.containsString(氏名))));
        List<String> 文字 = jdbc.queryForList("SELECT \"件名\" || ' ' || \"本文\" FROM \"案内下書き\"", String.class);
        assertThat(String.join(" ", 文字)).doesNotContain(氏名);
    }

    @Test
    void 保存と破棄を_番号だけで監査に残す() throws Exception {
        購入する(顧客を登録する("監査 " + 短い乱数(), null), 商品を登録する());
        String 件名 = "秘密の件名 " + 短い乱数();
        mockMvc.perform(保存(件名, "秘密の本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/campaigns/drafts/" + 番号(件名) + "/discard").param("confirmed", "yes").with(csrf()));

        List<String> 備考 = jdbc.queryForList(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '案内下書き' ORDER BY \"ID\" DESC", String.class);

        assertThat(備考).startsWith("案内の下書きを破棄", "案内の下書きを保存");
        assertThat(String.join(" ", 備考)).doesNotContain("秘密");
    }

    @Test
    void 宛名一覧は_除外を除いて_氏名と電話番号を出す() throws Exception {
        String 氏名 = "宛名 " + 短い乱数();
        String 電話 = 電話番号();
        String 外す氏名 = "外れる " + 短い乱数();
        顧客番号 外す = 顧客を登録する(外す氏名, null);
        購入する(顧客を登録する(氏名, 電話), 商品を登録する());
        購入する(外す, 商品を登録する());

        String html = mockMvc.perform(get("/campaigns/labels").param("category", "PROC").param("excluded", 外す.値()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(html).contains("宛名", 氏名, 電話).doesNotContain(外す氏名);
    }

    @Test
    void 電話番号は_宛名一覧だけに出て_案内の一覧には出ない() throws Exception {
        String 氏名 = "電話 " + 短い乱数();
        String 電話 = 電話番号();
        購入する(顧客を登録する(氏名, 電話), 商品を登録する());

        mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(content().string(Matchers.containsString(氏名)))
                .andExpect(content().string(Matchers.not(Matchers.containsString(電話))));
    }

    @Test
    void 電話番号がない顧客も_氏名だけで宛名に出る() throws Exception {
        String 氏名 = "電話なし " + 短い乱数();
        購入する(顧客を登録する(氏名, null), 商品を登録する());

        mockMvc.perform(get("/campaigns/labels").param("category", "PROC"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(氏名)));
    }

    @Test
    void 宛名一覧は_件数だけを監査に残し_氏名と電話番号は残さない() throws Exception {
        String 氏名 = "宛名の監査 " + 短い乱数();
        String 電話 = 電話番号();
        購入する(顧客を登録する(氏名, 電話), 商品を登録する());

        mockMvc.perform(get("/campaigns/labels").param("category", "PROC")).andExpect(status().isOk());

        List<String> 備考 = jdbc.queryForList(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '案内宛名' ORDER BY \"ID\" DESC", String.class);
        assertThat(備考.getFirst()).startsWith("宛名一覧を出力（").doesNotContain(氏名).doesNotContain(電話);
    }

    @Test
    void 条件が誤っているときの宛名一覧は_宛名を出さず_理由と戻るリンクを出す() throws Exception {
        mockMvc.perform(get("/campaigns/labels").param("period", "within").param("days", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("日数は整数で入力してください")))
                .andExpect(content().string(Matchers.containsString("案内を作るに戻る")));
    }

    @Test
    void 案内の一覧に_保存と宛名一覧の入口が出る() throws Exception {
        購入する(顧客を登録する("入口 " + 短い乱数(), null), 商品を登録する());

        mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(content().string(Matchers.containsString("下書きに保存")))
                .andExpect(content().string(Matchers.containsString("宛名一覧（印刷用）を開く")))
                .andExpect(content().string(Matchers.containsString("下書きの一覧")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("送信する"))));
    }

    @Test
    void 再開した下書きの条件を変えて保存すると_元は変えず_新しい下書きになる() throws Exception {
        購入する(顧客を登録する("条件 " + 短い乱数(), null), 商品を登録する());
        String 件名 = "条件の変更 " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        String 番号 = 番号(件名);
        int 前 = 下書きの数();

        mockMvc.perform(保存(件名 + " 別条件", "本文", null).param("category", "MEAT").param("draft", 番号))
                .andExpect(status().is3xxRedirection());

        assertThat(下書きの数()).isEqualTo(前 + 1);
        assertThat(jdbc.queryForObject("SELECT \"商品分類コード\" FROM \"案内下書き\" WHERE \"案内下書きID\" = ?",
                String.class, 番号)).isEqualTo("PROC");
        assertThat(jdbc.queryForObject("SELECT \"件名\" FROM \"案内下書き\" WHERE \"案内下書きID\" = ?",
                String.class, 番号)).isEqualTo(件名);
    }

    @Test
    void 結果にいない顧客番号を除外に混ぜても_保存でき_除外は残らない() throws Exception {
        購入する(顧客を登録する("混ぜる " + 短い乱数(), null), 商品を登録する());
        String 件名 = "存在しない番号 " + 短い乱数();

        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC").param("excluded", "CST999999"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"案内下書き除外\" WHERE \"案内下書きID\" = ?",
                Integer.class, 番号(件名))).isZero();
    }

    @Test
    void 宛名一覧と戻るリンクは_下書きの番号を引き継ぐ() throws Exception {
        購入する(顧客を登録する("引き継ぐ " + 短い乱数(), null), 商品を登録する());
        String 件名 = "引き継ぎ " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        String 番号 = 番号(件名);

        mockMvc.perform(get("/campaigns").param("draft", 番号))
                .andExpect(content().string(
                        Matchers.containsString("/campaigns/labels?category=PROC&amp;draft=" + 番号)));
        mockMvc.perform(get("/campaigns/labels").param("category", "PROC").param("draft", 番号))
                .andExpect(content().string(Matchers.containsString("draft=" + 番号)));
    }

    @Test
    void 保存したあとで案内を希望しなくなった顧客は_再開にも宛名一覧にも出ない() throws Exception {
        String 氏名 = "取り下げ " + 短い乱数();
        顧客番号 顧客 = 顧客を登録する(氏名, 電話番号());
        購入する(顧客, 商品を登録する());
        String 件名 = "同意の取り下げ " + 短い乱数();
        mockMvc.perform(保存(件名, "本文", null).param("category", "PROC")).andExpect(status().is3xxRedirection());
        // 画面の要求のあとは認証の文脈が消えるので、同意の取り下げは表を直接更新して再現する
        jdbc.update("UPDATE \"顧客マスタ\" SET \"案内可否\" = FALSE WHERE \"取引先コード\" = ? AND \"顧客枝番\" = '00'",
                顧客.値());

        mockMvc.perform(get("/campaigns").param("draft", 番号(件名)))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString(氏名))));
        mockMvc.perform(get("/campaigns/labels").param("category", "PROC"))
                .andExpect(content().string(Matchers.not(Matchers.containsString(氏名))));
    }

    @Test
    void 条件に合う顧客がいないときは_宛名一覧へのリンクを出さない() throws Exception {
        mockMvc.perform(get("/campaigns").param("search", "1").param("minVisits", "9999"))
                .andExpect(content().string(Matchers.not(Matchers.containsString("宛名一覧（印刷用）を開く"))));
    }

    @Test
    void 案内の操作のログに_氏名と電話番号は出ない() throws Exception {
        String 氏名 = "ログ " + 短い乱数();
        String 電話 = 電話番号();
        顧客番号 顧客 = 顧客を登録する(氏名, 電話);
        購入する(顧客, 商品を登録する());
        ログを集める();

        String 一覧 = mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String 宛名 = mockMvc.perform(get("/campaigns/labels").param("category", "PROC"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        mockMvc.perform(保存("ログの件名", "本文", 顧客).param("category", "PROC"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/campaigns").param("draft", 番号("ログの件名"))).andExpect(status().isOk());

        assertThat(一覧).contains(氏名);
        assertThat(宛名).contains(氏名, 電話);
        String ログ = 収集.list.stream().map(ILoggingEvent::getFormattedMessage).collect(Collectors.joining("\n"));
        // 無関係なログだけで通らないよう、この操作の経路（案内の画面）のログが集まっていることを確かめる
        assertThat(ログ).contains("/campaigns").doesNotContain(氏名).doesNotContain(電話);
    }

    private void ログを集める() {
        ルートのログ().setLevel(Level.DEBUG);
        収集.start();
        ルートのログ().addAppender(収集);
    }

    private static Logger ルートのログ() {
        return (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
    }

    private MockHttpServletRequestBuilder 保存(String 件名, String 本文, 顧客番号 除外) {
        MockHttpServletRequestBuilder 要求 =
                post("/campaigns/drafts").param("subject", 件名).param("body", 本文).with(csrf());
        if (除外 != null) {
            要求.param("excluded", 除外.値());
        }
        return 要求;
    }

    private String 番号(String 件名) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"案内下書きID\" FROM \"案内下書き\" WHERE \"件名\" = ?", String.class, 件名));
    }

    private int 下書きの数() {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT COUNT(*) FROM \"案内下書き\" WHERE \"破棄日時\" IS NULL", Integer.class));
    }

    private int 監査の数(String 表) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = ?", Integer.class, 表));
    }

    private 顧客番号 顧客を登録する(String 氏名, String 電話) {
        電話番号 番号 = 電話 == null ? null : new 電話番号(電話);
        顧客番号 顧客 = 顧客登録.登録する(new 顧客名(氏名), new 顧客識別(番号, new 会員番号("M-" + 短い乱数()))).顧客番号();
        案内可否変更.変える(顧客, 案内可否.可);
        return 顧客;
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("案内の下書きテスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
    }

    private void 購入する(顧客番号 顧客, String 商品) {
        確定.確定する(UUID.randomUUID(), new 下書き(List.of(new 下書きの行(new 商品コード(商品), 1))),
                new 会計の付帯(顧客, null));
    }

    private static String 電話番号() {
        return "090%08d".formatted(ThreadLocalRandom.current().nextInt(100_000_000));
    }

    private static String 短い乱数() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
