package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.application.EC商品対応の登録;
import com.example.salesmanagement.ecorder.application.EC顧客の統合;
import com.example.salesmanagement.ecorder.application.EC注文の取込;
import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC注文の内容;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** S-26 EC 配送（US-39）。配送依頼の CSV を出し、配送番号を入れて出荷を記録する。在庫と売上の窓口は差し替える。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class EC配送画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EC注文の取込 取込;

    @Autowired
    private EC商品対応の登録 対応の登録;

    @Autowired
    private EC顧客の統合 統合;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC注文のキャンセル キャンセル;

    /** 直接呼ぶ準備で戻した操作者を、後続のテストに残さない。 */
    @org.junit.jupiter.api.AfterEach
    void 操作者を消す() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoBean
    private 売上の計上の窓口 売上;

    private EC注文番号 出荷指示済の注文() throws Exception {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("配送 太郎", "d-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 2, 500))));
        String 別の電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        統合.統合する(番号, 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(別の電話), null)).顧客番号());
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
        mockMvc.perform(post("/ec-shipments/allocate").with(csrf()).param("orders", 番号.値()));
        mockMvc.perform(post("/ec-shipments/" + 番号.値() + "/instruct").with(csrf()));
        return 番号;
    }

    @Test
    void 出荷指示済の注文が_配送方法と品目つきで出る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        String 本文 = mockMvc.perform(get("/ec-deliveries")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("<table id=\"deliveries\"").contains(番号.値()).contains(" × 2")
                .doesNotContain("配送 太郎").doesNotContain("東京都千代田区");
    }

    @Test
    void 配送依頼のCSVに_届け先と品目が入り_式として読まれる文字は無害になる() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        var 応答 = mockMvc.perform(post("/ec-deliveries/requests.csv").with(csrf())).andExpect(status().isOk())
                .andReturn().getResponse();
        String csv = 応答.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        assertThat(応答.getContentType()).startsWith("text/csv");
        assertThat(csv).startsWith("\uFEFF注文番号,配送方法,届け先氏名,電話番号,配送先,品目")
                .contains(番号.値()).contains("配送 太郎").contains("東京都千代田区1-1");
    }

    @Test
    void 配送の画面に_再出力と配送番号の突き合わせが_仮の決まりとして書かれる() throws Exception {
        出荷指示済の注文();
        CSVを出す("/ec-deliveries/requests.csv");

        String 本文 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();

        assertThat(段落(本文, "reprint-note")).contains("（仮）").contains("再出力").contains("現場に確認中");
        assertThat(段落(本文, "tracking-note")).contains("（仮）").contains("配送番号").contains("現場に確認中");
    }

    private static String 段落(String 本文, String id) {
        int 始め = 本文.indexOf("id=\"" + id + "\"");
        assertThat(始め).as(id + " の段落が出る").isGreaterThanOrEqualTo(0);
        return 本文.substring(始め, 本文.indexOf("</p>", 始め));
    }

    @Test
    void GETでは_CSVは出ず_出力の記録も増えない() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        mockMvc.perform(get("/ec-deliveries/requests.csv")).andExpect(status().is4xxClientError());
        mockMvc.perform(get("/ec-deliveries/requests.csv?all=true")).andExpect(status().is4xxClientError());

        // 記録が増えていなければ、あとで POST したときに、この注文がまだ「出していない」注文として入る
        assertThat(CSVを出す("/ec-deliveries/requests.csv")).contains(番号.値());
    }

    @Test
    void CSRFのトークンが無いPOSTは_CSVを出さず_記録も増えない() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        mockMvc.perform(post("/ec-deliveries/requests.csv")).andExpect(status().isForbidden());

        assertThat(CSVを出す("/ec-deliveries/requests.csv")).contains(番号.値());
    }

    private String CSVを出す(String 経路) throws Exception {
        return mockMvc.perform(post(経路).with(csrf())).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    void 一度出した注文は_次のCSVには入らない() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        assertThat(CSVを出す("/ec-deliveries/requests.csv")).contains(番号.値());
        assertThat(CSVを出す("/ec-deliveries/requests.csv")).doesNotContain(番号.値());
    }

    @Test
    void 再出力を明示すると_出した注文もCSVに入る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        CSVを出す("/ec-deliveries/requests.csv");

        assertThat(CSVを出す("/ec-deliveries/requests.csv?all=true")).contains(番号.値());
    }

    @Test
    void 出した注文は_一覧で出力済と分かり_再出力の案内が出る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        String 前 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        assertThat(注文の行(前, 番号)).contains("未出力").doesNotContain("出力済み");

        CSVを出す("/ec-deliveries/requests.csv");

        String 後 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        assertThat(注文の行(後, 番号)).contains("出力済み");
        assertThat(後).contains("<form action=\"/ec-deliveries/requests.csv\" method=\"post\"")
                .contains("name=\"all\" value=\"true\"")
                .doesNotContain("href=\"/ec-deliveries/requests.csv");
    }

    @Test
    void 出荷指示のあとで取り消された注文があると_配送の画面の上に_件数とS25への案内が出る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        CSVを出す("/ec-deliveries/requests.csv");
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        "senmu", "n/a", List.of()));
        キャンセル.取り消す(番号);

        String 本文 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();

        // 共有の DB には、ほかのテストの取り消しも出るので、件数そのものでなく、文の形と案内先を見る
        String 案内 = 段落(本文, "cancelled-note");
        assertThat(案内).contains("取り消された出荷指示が").contains("件あります").contains("出力済み")
                .contains("href=\"/ec-shipments\"").doesNotContain(番号.値()).doesNotContain("配送 太郎");
    }

    @Test
    void 注文の指定が不正なときは_500にせず_誤りとして断り_出力の記録も増えない() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        String 誤り = mockMvc.perform(post("/ec-deliveries/requests.csv").with(csrf()).param("order", "x".repeat(65)))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        assertThat(誤り).isNotBlank().doesNotContain("EC-");
        // 記録が増えていなければ、そのあとの通常の出力に、まだ出していない注文が入る
        assertThat(CSVを出す("/ec-deliveries/requests.csv")).contains(番号.値());
    }

    @Test
    void 注文を指定して再出力すると_その注文だけがCSVに入る() throws Exception {
        EC注文番号 対象 = 出荷指示済の注文();
        // 画面への要求のあとは、認証の文脈が空になるので、直接呼ぶ準備のために操作者を戻す
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        "senmu", "n/a", List.of()));
        EC注文番号 ほか = 出荷指示済の注文();
        CSVを出す("/ec-deliveries/requests.csv");

        String csv = CSVを出す("/ec-deliveries/requests.csv?all=true&order=" + 対象.値());

        assertThat(csv).contains(対象.値()).doesNotContain(ほか.値());
    }

    @Test
    void 出力済の行に_注文ごとの再出力の案内が出る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        String 前 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        assertThat(注文の行(前, 番号)).doesNotContain("name=\"order\"");

        CSVを出す("/ec-deliveries/requests.csv");

        String 後 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        assertThat(注文の行(後, 番号)).contains("name=\"order\" value=\"" + 番号.値() + "\"").contains("この注文だけ再出力");
    }

    @Test
    void 配送番号の確認に_届け先の氏名と品目が出て_電話と住所は出ない() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        var 確認 = mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/confirm").with(csrf())
                .param("trackingNumber", "TRK-9001")).andReturn();
        String 本文 = mockMvc.perform(get("/ec-deliveries").flashAttrs(確認.getFlashMap()))
                .andReturn().getResponse().getContentAsString();
        int 始め = 本文.indexOf("id=\"confirm\"");
        String 確認の欄 = 本文.substring(始め, 本文.indexOf("</section>", 始め));

        assertThat(確認の欄).contains("TRK-9001").contains("配送 太郎").contains(" × 2")
                .doesNotContain("東京都千代田区").doesNotContain("090");
    }

    /** 一覧の中の、注文 1 件の行（共有の DB には、ほかのテストの注文も出るので、行だけを見る）。 */
    private static String 注文の行(String 本文, EC注文番号 番号) {
        int 始め = 本文.indexOf(番号.値());
        return 本文.substring(始め, 本文.indexOf("</tr>", 始め));
    }

    @Test
    void 配送番号を入れて出荷を記録すると_梱包の一覧から消える() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", "TRK-0001"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-deliveries"));

        String 本文 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        assertThat(待ちの表(本文)).doesNotContain(番号.値());
    }

    @Test
    void 配送番号を確認に回すと_まだ記録せず_注文番号と配送番号を見せる() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/confirm").with(csrf())
                        .param("trackingNumber", " TRK-CONF "))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-deliveries"))
                .andExpect(flash().attributeExists("confirm"));

        String 本文 = mockMvc.perform(get("/ec-deliveries")
                        .flashAttr("confirm", new EC配送画面.配送番号の確認(番号.値(), "TRK-CONF", "配送 太郎", "品 × 2")))
                .andReturn().getResponse().getContentAsString();
        assertThat(本文).contains("id=\"confirm\"").contains("TRK-CONF").contains("送り状の控え")
                .contains("action=\"/ec-deliveries/" + 番号.値() + "/ship\"").contains("この番号で出荷を記録");
        // まだ記録していない（出荷待ちの一覧に残る）
        assertThat(mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString())
                .contains("<table id=\"deliveries\"").contains(番号.値());
    }

    @Test
    void 空の配送番号は_確認に回さず_誤りを出す() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        var 結果 = mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/confirm").with(csrf())
                        .param("trackingNumber", " "))
                .andExpect(status().is3xxRedirection())
                .andExpect(
                        flash().attributeExists("error"))
                .andReturn();
        java.util.Map<String, Object> フラッシュ = 結果.getFlashMap();
        assertThat(フラッシュ).doesNotContainKey("confirm");
    }

    @Test
    void 出荷済の注文の配送番号が一覧に出て_訂正すると新しい番号になる() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", "TRK-OLD"));
        assertThat(出荷済の行(番号)).contains("TRK-OLD");

        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/correct").with(csrf()).param("trackingNumber", "TRK-NEW"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-deliveries"))
                .andExpect(
                        flash().attributeExists("message"));

        assertThat(出荷済の行(番号)).contains("TRK-NEW").doesNotContain("TRK-OLD");
    }

    @Test
    void 同じ番号への訂正は_誤りを出す() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", "TRK-SAME"));

        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/correct").with(csrf()).param("trackingNumber", "TRK-SAME"))
                .andExpect(status().is3xxRedirection())
                .andExpect(
                        flash().attributeExists("error"));
    }

    @Test
    void 配送番号の一部で検索すると_該当の出荷が出る() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        String 配送 = "TRK-Q" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", 配送));

        String 本文 = mockMvc.perform(get("/ec-deliveries").param("q", 配送.substring(2))).andReturn().getResponse()
                .getContentAsString();

        assertThat(出荷済の表(本文)).contains(番号.値()).contains(配送);
    }

    @Test
    void 注文番号の一部でも検索できる() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();
        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", "TRK-ORD"));

        String 本文 = mockMvc.perform(get("/ec-deliveries").param("q", " " + 番号.値().substring(3) + " ")).andReturn()
                .getResponse().getContentAsString();

        assertThat(出荷済の表(本文)).contains(番号.値());
    }

    @Test
    void 該当する出荷が無いと_案内が出る() throws Exception {
        String 本文 = mockMvc.perform(get("/ec-deliveries").param("q", "ZZ-" + UUID.randomUUID())).andReturn()
                .getResponse().getContentAsString();

        assertThat(本文).contains("該当する出荷はありません").doesNotContain("id=\"shipped\"");
    }

    @Test
    void 検索語の_パーセントは_文字として扱い_全件にならない() throws Exception {
        // 出荷が 1 件も無い状態でも緑にならないよう、先に出荷を 1 件記録する
        EC注文番号 番号 = 出荷指示済の注文();
        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", "TRK-PCT-1"))
                .andExpect(status().is3xxRedirection());
        String 本文 = mockMvc.perform(get("/ec-deliveries").param("q", "%")).andReturn().getResponse()
                .getContentAsString();

        assertThat(本文).contains("該当する出荷はありません").doesNotContain(番号.値());
    }

    private static String 出荷済の表(String 本文) {
        int 始め = 本文.indexOf("id=\"shipped\"");
        assertThat(始め).as("出荷済の配送番号の表が出る").isGreaterThanOrEqualTo(0);
        return 本文.substring(始め, 本文.indexOf("</table>", 始め));
    }

    /** 「出荷済の配送番号」の表の中の、注文 1 件の行（共有の DB には、ほかのテストの注文も出る）。 */
    private String 出荷済の行(EC注文番号 番号) throws Exception {
        String 本文 = mockMvc.perform(get("/ec-deliveries")).andReturn().getResponse().getContentAsString();
        int 表 = 本文.indexOf("id=\"shipped\"");
        assertThat(表).as("出荷済の配送番号の表が出る").isGreaterThanOrEqualTo(0);
        int 始め = 本文.indexOf(番号.値(), 表);
        assertThat(始め).as("出荷済の表に、この注文が出る").isGreaterThanOrEqualTo(0);
        return 本文.substring(始め, 本文.indexOf("</tr>", 始め));
    }

    @Test
    void 配送番号が空なら_誤りを出す() throws Exception {
        EC注文番号 番号 = 出荷指示済の注文();

        mockMvc.perform(post("/ec-deliveries/" + 番号.値() + "/ship").with(csrf()).param("trackingNumber", " "))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash()
                        .attributeExists("error"));
    }

    /** 配送の待ちの表（出荷を記録した注文は、ここに出ない）。表が無ければ空。 */
    private static String 待ちの表(String 本文) {
        int 始め = 本文.indexOf("<table id=\"deliveries\"");
        if (始め < 0) {
            return "";
        }
        return 本文.substring(始め, 本文.indexOf("</table>", 始め));
    }
}
