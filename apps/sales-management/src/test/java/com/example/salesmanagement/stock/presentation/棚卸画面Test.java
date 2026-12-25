package com.example.salesmanagement.stock.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.domain.呼び出し元;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** S-17 棚卸（US-33）。保管場所を選び、ロットごとに数えた実数を入れて確定する。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 棚卸画面Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void US33_1a_画面は保管場所を選ばせる() throws Exception {
        mockMvc.perform(get("/stock/stocktakes/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("name=\"location\"")))
                .andExpect(content().string(Matchers.containsString("value=\"FACTORY-COLD\"")));
    }

    @Test
    void US33_1b_開始すると_数える表にロットと期限と帳簿数を出す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V1", 10, 5, 場所);

        String 表 = 開始する(場所);

        mockMvc.perform(get(表))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("LOT-V1")))
                .andExpect(content().string(Matchers.containsString("2030-04-06")))
                .andExpect(content().string(Matchers.containsString("name=\"bookQty\" value=\"10\"")))
                .andExpect(content().string(Matchers.containsString("name=\"actual\"")));
    }

    @Test
    void 数える表は_商品名と残日数も出す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V9", 10, 5, 場所);
        String 名前 = jdbc.queryForObject("SELECT \"商品名\" FROM \"商品マスタ\" WHERE \"商品コード\" = ?", String.class, 商品);

        String 本文 = mockMvc.perform(get(開始する(場所))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).as("期限まで 5 日")
                .contains("<th>商品名</th>", "<th>残日数</th>", "<td>" + 名前)
                .contains("<td class=\"num\">5</td>");
    }
    @Test
    void US33_2b_確定すると_差異の分が履歴に残り_入力の画面に戻る() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V2", 10, 5, 場所);
        String 表 = 開始する(場所);

        mockMvc.perform(確定(表, 商品, "LOT-V2", "10", 数え("7", "破損", "")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stock/stocktakes/new"))
                .andExpect(flash().attributeExists("counted"));

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"入出庫履歴データ\" WHERE \"移動区分\" = '棚卸減'", Integer.class))
                .isGreaterThanOrEqualTo(1);
        mockMvc.perform(get(表))
                .andExpect(content().string(Matchers.containsString("確定済み")));
    }

    @Test
    void US33_2c_確定済みの棚卸は_再確定を断る() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V3", 10, 5, 場所);
        String 表 = 開始する(場所);
        mockMvc.perform(確定(表, 商品, "LOT-V3", "10", 数え("10", "", "")));

        mockMvc.perform(確定(表, 商品, "LOT-V3", "10", 数え("10", "", "")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("確定済み")));
    }

    @Test
    void US33_2d_開始のあとで動いたロットは_現在の帳簿数を出して_実数を空にし_数え直しを求める() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V4", 10, 5, 場所);
        String 表 = 開始する(場所);
        // MockMvc の処理のあとで認証が消えるので、@WithMockUser の利用者を戻してから、画面を通さずに引き当てる。
        SecurityContextHolder.setContext(TestSecurityContextHolder.getContext());
        引当記録.引当を求める(new 引当の依頼(new 商品コード(商品), 3, new 呼び出し元("出庫指示", "SHIP-V4")));

        mockMvc.perform(確定(表, 商品, "LOT-V4", "10", 数え("7", "破損", "")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("動き")))
                .andExpect(content().string(Matchers.containsString("name=\"bookQty\" value=\"7\"")))
                .andExpect(content().string(Matchers.containsString("の実数\" value=\"\"")));
    }

    @Test
    void US33_2a_入力の誤りは_理由を出し_入力を残す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V5", 10, 5, 場所);
        String 表 = 開始する(場所);

        mockMvc.perform(確定(表, 商品, "LOT-V5", "10", 数え("abc", "", "")))
                .andExpect(content().string(Matchers.containsString("実数は数字で入力してください")));
        mockMvc.perform(確定(表, 商品, "LOT-V5", "10", 数え("", "", "")))
                .andExpect(content().string(Matchers.containsString("の実数を入力してください")));
        mockMvc.perform(確定(表, 商品, "LOT-V5", "10", 数え("9", "", "")))
                .andExpect(content().string(Matchers.containsString("は数が合いません。差異の理由を選んでください")))
                .andExpect(content().string(Matchers.containsString("LOT-V5 の実数\" value=\"9\"")));
        mockMvc.perform(確定(表, 商品, "LOT-V5", "10", 数え("9", "その他", "")))
                .andExpect(content().string(Matchers.containsString("の理由が「その他」です。備考を入力してください")));
    }

    @Test
    void US33_3a_期限が切れていないロットは_廃棄にできない() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V6", 10, 5, 場所);
        String 表 = 開始する(場所);

        mockMvc.perform(確定(表, 商品, "LOT-V6", "10", 数え("", "", "")).param("discard", "0"))
                .andExpect(content().string(Matchers.containsString("は期限が切れていないので、廃棄にできません")));
    }

    @Test
    void US33_監査_確定は_保管場所と調整と廃棄の数を監査ログに残す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-A1", 10, 5, 場所);
        String 表 = 開始する(場所);

        mockMvc.perform(確定(表, 商品, "LOT-A1", "10", 数え("7", "破損", ""))).andExpect(status().is3xxRedirection());

        assertThat(監査の件数("棚卸確定データ", "棚卸の確定: 保管場所 " + 場所 + "、調整 1 ロット、廃棄 0 ロット"))
                .as("確定の監査ログ").isEqualTo(1);
        assertThat(監査の件数("棚卸データ", "棚卸の開始: " + 場所)).as("開始の監査ログ").isEqualTo(1);
    }

    @Test
    void US33_監査_期限切れのロットの廃棄は_廃棄のロット数を監査ログに残す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-A2", 10, 5, 場所);
        jdbc.update("UPDATE \"在庫ロット\" SET \"期限\" = ? WHERE \"ロット番号\" = 'LOT-A2' AND \"商品コード\" = ?",
                今日.minusDays(1), 商品);
        String 表 = 開始する(場所);

        mockMvc.perform(確定(表, 商品, "LOT-A2", "10", 数え("", "", "")).param("discard", "0"))
                .andExpect(status().is3xxRedirection());

        assertThat(監査の件数("棚卸確定データ", "棚卸の確定: 保管場所 " + 場所 + "、調整 1 ロット、廃棄 1 ロット"))
                .as("廃棄の監査ログ").isEqualTo(1);
    }

    private int 監査の件数(String テーブル, String 備考) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = ? AND \"備考\" = ?",
                Integer.class, テーブル, 備考));
    }
    @Test
    void US33_1c_棚卸表は_数える前の表を印刷用に出し_実数と理由の欄は空にする() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "LOT-V7", 10, 5, 場所);
        String 表 = 開始する(場所);

        mockMvc.perform(get(表 + "/sheet"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("LOT-V7")))
                .andExpect(content().string(Matchers.containsString("2030-04-06")))
                .andExpect(content().string(Matchers.containsString(場所)))
                .andExpect(content().string(Matchers.not(Matchers.containsString("name=\"actual\""))));
    }

    @Test
    void US33_1c_棚卸表は_CSVでも出せる() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品();
        入荷する(商品, "=LOT-V8", 10, 5, 場所);
        String 表 = 開始する(場所);

        String csv = mockMvc.perform(get(表 + "/sheet.csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", Matchers.startsWith("text/csv")))
                .andExpect(header().string("Content-Disposition", Matchers.containsString("stocktake_")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(csv).startsWith("\uFEFF棚卸番号,保管場所,ロット番号,商品コード,期限,帳簿数\r\n")
                .contains("'=LOT-V8").contains(",2030-04-06,10\r\n");
    }
    @Test
    void 存在しない棚卸は_理由を出して選ぶ画面に戻す() throws Exception {
        mockMvc.perform(get("/stock/stocktakes/ST-NONE"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("がありません")));
    }

    private MockHttpServletRequestBuilder 確定(String 表, String 商品, String ロット, String 帳簿数, 数え 数え) {
        return post(表 + "/confirm").with(csrf())
                .param("lotProduct", 商品).param("lotNumber", ロット).param("bookQty", 帳簿数)
                .param("actual", 数え.実数()).param("reason", 数え.理由()).param("note", 数え.備考());
    }

    private static 数え 数え(String 実数, String 理由, String 備考) {
        return new 数え(実数, 理由, 備考);
    }

    /** 画面に入れた、1 ロットの実数と理由と備考。 */
    private record 数え(String 実数, String 理由, String 備考) {
    }

    private String 開始する(String 場所) throws Exception {
        String 行き先 = mockMvc.perform(post("/stock/stocktakes").with(csrf()).param("location", 場所))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
        assertThat(行き先).startsWith("/stock/stocktakes/ST");
        return 行き先;
    }

    private String 場所を作る() {
        String コード = "T-" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"ロケーションマスタ\" (\"ロケーションコード\", \"倉庫コード\", \"保管場所区分\", \"作成者\", \"更新者\") "
                + "SELECT ?, \"倉庫コード\", '冷蔵庫', 't', 't' FROM \"ロケーションマスタ\" WHERE \"ロケーションコード\" = 'FACTORY-COLD'",
                コード);
        return コード;
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数, String 場所) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '棚卸画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, 場所));
    }

    private String 商品() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("棚卸画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
