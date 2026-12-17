package com.example.salesmanagement.proposal.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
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
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** S-07 案内作成（US-17）。購買の条件で案内可の顧客を抽出し、件数と一覧で確かめ、個別に除外する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class 案内作成画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Clock 時計;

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

    @Test
    void 開くと条件の入力だけが出る() throws Exception {
        mockMvc.perform(get("/campaigns"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("案内の対象を絞る")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("案内を希望しない顧客は含みません"))));
    }

    @Test
    void 条件に合う案内可の顧客だけが氏名つきで一覧に出る() throws Exception {
        String 可の氏名 = "案内可 " + 短い乱数();
        String 不可の氏名 = "案内不可 " + 短い乱数();
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        購入する(顧客を登録する(可の氏名, true), 商品);
        購入する(顧客を登録する(不可の氏名, false), 商品);

        mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(可の氏名)))
                .andExpect(content().string(Matchers.not(Matchers.containsString(不可の氏名))))
                .andExpect(content().string(Matchers.containsString("案内を希望しない顧客は含みません")));
    }

    @Test
    void 除外すると一覧から外れ_除外した顧客に移り_戻せる() throws Exception {
        String 氏名 = "除外 " + 短い乱数();
        顧客番号 番号 = 顧客を登録する(氏名, true);
        購入する(番号, 商品を登録する(商品区分.加工品, 販売単位.個数売り));

        String 除外なし = mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String 除外あり = mockMvc.perform(
                        get("/campaigns").param("search", "1").param("category", "PROC").param("excluded", 番号.値()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        // 除外すると、対象が 1 件減り、除外した顧客の欄に 1 件移り、氏名はそちらにだけ出る。戻すリンクもできる
        assertThat(対象の件数(除外あり)).isEqualTo(対象の件数(除外なし) - 1);
        assertThat(除外なし).contains(氏名).doesNotContain("除外した顧客（");
        assertThat(除外あり).contains("除外した顧客（1 件）", 氏名, "戻す");
        assertThat(除外あり.indexOf(氏名)).isGreaterThan(除外あり.indexOf("除外した顧客（1 件）"));
    }

    @Test
    void 一覧には最終購入日と来店回数が氏名と並ぶ() throws Exception {
        String 氏名 = "列 " + 短い乱数();
        購入する(顧客を登録する(氏名, true), 商品を登録する(商品区分.加工品, 販売単位.個数売り));

        String html = mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(html).contains("最終購入日", "来店回数", LocalDate.now(時計).toString(), "1 回");
    }

    @Test
    void 除外と戻すのリンクは表示し直しで_監査を重ねない() throws Exception {
        購入する(顧客を登録する("重ね " + 短い乱数(), true), 商品を登録する(商品区分.加工品, 販売単位.個数売り));
        String 開いた = mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int 記録の数 = 抽出の監査の数();
        String リンク = java.util.regex.Pattern.compile("href=\"(/campaigns\\?again=1[^\"]*excluded=[^\"]*)\"")
                .matcher(開いた).results().findFirst().orElseThrow().group(1).replace("&amp;", "&");

        mockMvc.perform(get(リンク)).andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("除外した顧客（")));

        assertThat(リンク).contains("again=1").doesNotContain("search=1");
        assertThat(抽出の監査の数()).isEqualTo(記録の数);
    }

    private int 抽出の監査の数() {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '案内抽出'", Integer.class));
    }

    private static int 対象の件数(String html) {
        java.util.regex.Matcher 一致 = java.util.regex.Pattern.compile("対象 (\\d+) 件").matcher(html);
        assertThat(一致.find()).isTrue();
        return Integer.parseInt(一致.group(1));
    }

    @Test
    void 合う顧客がいないときは案内を出し_条件を変えて再抽出できる() throws Exception {
        mockMvc.perform(get("/campaigns").param("search", "1").param("minVisits", "9999"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("条件に合う顧客はいません")))
                .andExpect(content().string(Matchers.containsString("name=\"minVisits\"")));
    }

    @Test
    void 入力の誤りは入力を残して同じ画面に出す() throws Exception {
        mockMvc.perform(get("/campaigns").param("search", "1").param("period", "within").param("days", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("日数は整数で入力してください")))
                .andExpect(content().string(Matchers.containsString("value=\"abc\"")));
        mockMvc.perform(get("/campaigns").param("search", "1").param("minVisits", "5").param("maxVisits", "2"))
                .andExpect(content().string(Matchers.containsString("来店回数の最小は、最大以下にしてください")));
    }

    @Test
    void 条件が1つもないときは断る() throws Exception {
        mockMvc.perform(get("/campaigns").param("search", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("条件を 1 つ以上指定してください")));
    }

    @Test
    void 抽出は件数だけを監査に残し_氏名や条件の値は残さない() throws Exception {
        String 氏名 = "監査 " + 短い乱数();
        購入する(顧客を登録する(氏名, true), 商品を登録する(商品区分.加工品, 販売単位.個数売り));

        mockMvc.perform(get("/campaigns").param("search", "1").param("category", "PROC")).andExpect(status().isOk());

        List<String> 備考 = jdbc.queryForList(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '案内抽出' ORDER BY \"ID\" DESC", String.class);
        org.assertj.core.api.Assertions.assertThat(備考).isNotEmpty();
        org.assertj.core.api.Assertions.assertThat(備考.getFirst()).startsWith("案内対象を抽出（").doesNotContain(氏名)
                .doesNotContain("PROC");
    }

    private 顧客番号 顧客を登録する(String 氏名, boolean 案内可) {
        顧客番号 番号 = 顧客登録.登録する(new 顧客名(氏名),
                new 顧客識別(null, new 会員番号("M-" + 短い乱数()))).顧客番号();
        if (案内可) {
            案内可否変更.変える(番号, 案内可否.可);
        }
        return 番号;
    }

    private String 商品を登録する(商品区分 区分, 販売単位 単位) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("案内の画面テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 単位, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
    }

    private void 購入する(顧客番号 顧客, String 商品) {
        確定.確定する(UUID.randomUUID(), new 下書き(List.of(new 下書きの行(new 商品コード(商品), 1))),
                new 会計の付帯(顧客, null));
    }

    private static String 短い乱数() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
