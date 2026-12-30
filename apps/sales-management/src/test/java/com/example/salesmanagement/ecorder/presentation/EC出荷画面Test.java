package com.example.salesmanagement.ecorder.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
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
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品の一覧;
import com.example.salesmanagement.shared.顧客番号;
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

/** S-25 EC 出荷（US-38）。顧客を結んだ注文を選んで一括引当し、引当済の注文に出荷を指示する。在庫の窓口は差し替える。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class EC出荷画面Test {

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
    private com.example.salesmanagement.ecorder.application.EC注文の引当 引当;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC出荷の記録 出荷;

    @Autowired
    private com.example.salesmanagement.ecorder.application.EC注文のキャンセル キャンセル;

    @Autowired
    private com.example.salesmanagement.ecorder.application.配送依頼の出力 配送依頼;

    /** 直近に「人が対応する注文」を作ったときの配送番号。 */
    private String 直近の配送番号;

    @MockitoBean
    private 在庫の引当の窓口 窓口;

    @MockitoBean
    private com.example.salesmanagement.shared.売上の計上の窓口 売上;

    private EC注文番号 取込済の注文() {
        String 商品 = "SKU-" + UUID.randomUUID();
        対応の登録.登録する(new EC商品コード(商品), new 商品コード("PD000001"));
        EC注文番号 番号 = new EC注文番号("EC-" + UUID.randomUUID());
        String 電話 = "090" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        取込.取り込む(番号, EC注文の内容.作る(LocalDateTime.parse("2030-04-01T09:00:00"), "東京都千代田区1-1",
                EC顧客.作る("出荷 太郎", "s-" + UUID.randomUUID() + "@example.com", 電話, true),
                List.of(EC注文明細.作る(商品, 1, 500))));
        return 番号;
    }

    private EC注文番号 結んだ注文() {
        EC注文番号 番号 = 取込済の注文();
        String 電話 = "080" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        顧客番号 相手 = 顧客登録.登録する(new 顧客名("既存 顧客"), new 顧客識別(new 電話番号(電話), null)).顧客番号();
        統合.統合する(番号, 相手);
        return 番号;
    }

    /** 出荷まで終えた注文に、EC 側のキャンセルが来た。 */
    private EC注文番号 人が対応する注文() {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        引当.引き当てる(番号);
        引当.出荷を指示する(番号);
        直近の配送番号 = "TRK-" + UUID.randomUUID().toString().substring(0, 8);
        出荷.出荷する(番号, new com.example.salesmanagement.ecorder.domain.配送番号(直近の配送番号));
        キャンセル.取り消す(番号);
        return 番号;
    }

    private void 在庫は足りる() {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(true);
        when(窓口.引き当てる(any(商品コード.class), anyInt(), anyString()))
                .thenAnswer(呼び出し -> new 引当番号の一覧(List.of("AL-" + Integer.toHexString(呼び出し.getArgument(2).hashCode()))));
    }

    @Test
    void 人が対応する注文の欄が出る() throws Exception {
        mockMvc.perform(get("/ec-shipments")).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("人が対応する注文")));
    }

    @Test
    void 引当の対象と_顧客を結んでいない注文が分かれて出る() throws Exception {
        EC注文番号 結んだ = 結んだ注文();
        EC注文番号 未統合 = 取込済の注文();

        String 本文 = mockMvc.perform(get("/ec-shipments")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("<h1>EC 出荷</h1>")
                .contains("value=\"" + 結んだ.値() + "\"")
                .doesNotContain("value=\"" + 未統合.値() + "\"")
                .contains("顧客を結んでいない注文");
    }

    @Test
    void 選んだ注文を一括で引き当てると_引当済になり_結果が出る() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();

        mockMvc.perform(post("/ec-shipments/allocate").with(csrf()).param("orders", 番号.値()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-shipments"));

        mockMvc.perform(get("/ec-shipments").flashAttr("results", List.of(番号.値() + "：引当済")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(番号.値() + "：引当済")))
                .andExpect(content().string(
                        org.hamcrest.Matchers.containsString("action=\"/ec-shipments/" + 番号.値() + "/instruct\"")));
    }

    @Test
    void 在庫が足りなければ_引当待ちになり_結果に出る() throws Exception {
        when(窓口.足りる(any(必要な商品の一覧.class))).thenReturn(false);
        EC注文番号 番号 = 結んだ注文();

        mockMvc.perform(post("/ec-shipments/allocate").with(csrf()).param("orders", 番号.値()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("results", List.of(番号.値() + "：引当待ち")));
    }

    @Test
    void 注文を選ばずに引き当てると_誤りを出す() throws Exception {
        mockMvc.perform(post("/ec-shipments/allocate").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attribute("error", "引き当てる注文を選んでください"));
    }

    @Test
    void 引当済の注文に出荷を指示すると_梱包一覧に出る() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        mockMvc.perform(post("/ec-shipments/allocate").with(csrf()).param("orders", 番号.値()));

        mockMvc.perform(post("/ec-shipments/" + 番号.値() + "/instruct").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-shipments"));

        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();
        assertThat(本文).contains("<table id=\"packing\"").contains(番号.値());
    }

    @Test
    void 人が対応する注文は_対応済みにすると_欄から消える() throws Exception {
        EC注文番号 番号 = 人が対応する注文();

        String 前 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();
        assertThat(前).contains("action=\"/ec-shipments/" + 番号.値() + "/handled\"");

        mockMvc.perform(post("/ec-shipments/" + 番号.値() + "/handled").param("confirmed", "true").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/ec-shipments"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attributeExists("message"));

        String 後 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();
        assertThat(後).doesNotContain("/ec-shipments/" + 番号.値() + "/handled");
    }

    @Test
    void 人が対応する注文の行に_配送番号と届け先の氏名が出て_電話と住所は出ない() throws Exception {
        EC注文番号 番号 = 人が対応する注文();

        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();
        String 表 = 本文.substring(本文.indexOf("id=\"manual\""));
        String 行 = 表.substring(表.lastIndexOf("<tr", 表.indexOf(番号.値())), 表.indexOf("</tr>", 表.indexOf(番号.値())));

        assertThat(行).contains(直近の配送番号).contains("出荷 太郎").doesNotContain("東京都千代田区");
    }

    @Test
    void 注文番号が不正なときは_確認の画面でも_500にせず_誤りの表示に戻る() throws Exception {
        mockMvc.perform(post("/ec-shipments/" + "x".repeat(65) + "/handled").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void 確認なしで対応済みにしようとすると_確認の画面が出て_記録はされない() throws Exception {
        EC注文番号 番号 = 人が対応する注文();

        String 画面 = mockMvc.perform(post("/ec-shipments/" + 番号.値() + "/handled").with(csrf()))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(画面).contains(番号.値()).contains(直近の配送番号).contains("出荷 太郎").contains("name=\"confirmed\"")
                .contains("まだ記録していません")
                .doesNotContain("東京都千代田区");
        String 一覧 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();
        assertThat(一覧).contains("/ec-shipments/" + 番号.値() + "/handled");
    }

    @Test
    void 出荷指示のあとで取り消された注文は_梱包を止める注文として出る() throws Exception {
        在庫は足りる();
        EC注文番号 指示後 = 結んだ注文();
        引当.引き当てる(指示後);
        引当.出荷を指示する(指示後);
        キャンセル.取り消す(指示後);
        EC注文番号 指示前 = 結んだ注文();
        引当.引き当てる(指示前);
        キャンセル.取り消す(指示前);

        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("取り消された出荷指示").contains("梱包");
        assertThat(取り消された指示の表(本文)).contains(指示後.値()).doesNotContain(指示前.値());
    }

    /** 「取り消された出荷指示」の表だけ（共有の DB には、ほかのテストの注文も出るので、表の中だけを見る）。 */
    private static String 取り消された指示の表(String 本文) {
        int 始め = 本文.indexOf("id=\"cancelled\"");
        return 始め < 0 ? "" : 本文.substring(始め, 本文.indexOf("</table>", 始め));
    }

    @Test
    void 取り消された出荷指示の行に_未出力と品目が出る() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        引当.引き当てる(番号);
        引当.出荷を指示する(番号);
        キャンセル.取り消す(番号);

        String 行 = 取り消された指示の行(番号);

        assertThat(行).contains("未出力").contains(" × 1").doesNotContain("出力済み")
                .doesNotContain("出荷 太郎").doesNotContain("東京都千代田区");
    }

    @Test
    void 配送依頼を出力したあとに取り消された指示は_出力済みと出る() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        引当.引き当てる(番号);
        引当.出荷を指示する(番号);
        配送依頼.出力する();
        キャンセル.取り消す(番号);

        String 行 = 取り消された指示の行(番号);

        assertThat(行).contains("出力済み").contains(" × 1").doesNotContain("未出力");
    }

    @Test
    void 取り消された出荷指示の欄に_仮の決まりが書かれる() throws Exception {
        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("（仮）").contains("配送業者");
    }

    @Test
    void 引当の欄に_冷蔵と冷凍が混ざる注文の扱いが_仮の決まりとして書かれる() throws Exception {
        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();

        int 始め = 本文.indexOf("id=\"mixed-note\"");
        assertThat(始め).as("混在の案内の段落が出る").isGreaterThanOrEqualTo(0);
        String 段落 = 本文.substring(始め, 本文.indexOf("</p>", 始め));
        assertThat(段落).contains("（仮）").contains("冷蔵と冷凍").contains("混ざる").contains("人が分けて").contains("現場に確認中");
    }

    /** 取り消された指示の表の、指定の注文の行だけ。 */
    private String 取り消された指示の行(EC注文番号 番号) throws Exception {
        String 表 = 取り消された指示の表(mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString());
        int 位置 = 表.indexOf(番号.値());
        assertThat(位置).as("取り消された指示の表に、%s がある", 番号.値()).isGreaterThanOrEqualTo(0);
        int 始め = 表.lastIndexOf("<tr", 位置);
        return 表.substring(始め, 表.indexOf("</tr>", 位置));
    }

    @Test
    void 取り消された出荷指示が無い注文は_欄に出ない() throws Exception {
        在庫は足りる();
        EC注文番号 番号 = 結んだ注文();
        引当.引き当てる(番号);
        引当.出荷を指示する(番号);

        String 本文 = mockMvc.perform(get("/ec-shipments")).andReturn().getResponse().getContentAsString();

        assertThat(取り消された指示の表(本文)).doesNotContain(番号.値());
    }

    @Test
    void 人が対応する注文でない番号を対応済みにすると_誤りを出す() throws Exception {
        mockMvc.perform(post("/ec-shipments/EC-NONE/handled").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attributeExists("error"));
    }

    @Test
    void 引き当てていない注文への出荷指示は_誤りを出す() throws Exception {
        EC注文番号 番号 = 結んだ注文();

        mockMvc.perform(post("/ec-shipments/" + 番号.値() + "/instruct").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash()
                        .attributeExists("error"));
    }
}
