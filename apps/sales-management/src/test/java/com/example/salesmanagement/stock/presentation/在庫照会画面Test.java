package com.example.salesmanagement.stock.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import java.time.LocalDate;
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

/** S-18 在庫照会（US-34）。絞り込み、一覧、冷凍在庫の週次推移と期限別内訳。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 在庫照会画面Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 画面 = "/stock/inventory";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void US34_6a_画面は絞り込みの部品を出す() throws Exception {
        mockMvc.perform(get(画面))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("name=\"temperature\"")))
                .andExpect(content().string(Matchers.containsString("name=\"category\"")))
                .andExpect(content().string(Matchers.containsString("name=\"product\"")))
                .andExpect(content().string(Matchers.containsString("name=\"location\"")))
                .andExpect(content().string(Matchers.containsString("name=\"days\"")));
    }

    @Test
    void US34_6b_6c_一覧は_期限の近い順に_商品とロットと残日数と残数を出す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-S2", 4, 9, 場所);
        入荷する(商品, "LOT-S1", 7, 3, 場所);

        String 本文 = mockMvc.perform(get(画面).param("location", 場所))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("LOT-S1", "LOT-S2", 商品, "2030-04-04", "2030-04-10");
        assertThat(本文.indexOf("LOT-S1")).as("期限の近い順").isLessThan(本文.indexOf("LOT-S2"));
        assertThat(本文).contains(">3</td>", ">7</td>");
    }

    @Test
    void 商品企画を使える利用者には_行ごとに企画へ紐づける入口を出す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品(温度帯.冷凍);
        入荷する(商品, "LOT-P1", 4, 9, 場所);

        String 本文 = mockMvc.perform(get(画面).param("location", 場所))
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).contains("/product-plans/lot-link?product=" + 商品 + "&amp;lot=LOT-P1");
    }

    @Test
    void US34_6a_温度帯で絞り込める() throws Exception {
        String 場所 = 場所を作る();
        入荷する(商品(温度帯.冷凍), "LOT-F9", 5, 5, 場所);
        入荷する(商品(温度帯.冷蔵), "LOT-C9", 5, 5, 場所);

        mockMvc.perform(get(画面).param("location", 場所).param("temperature", "冷凍"))
                .andExpect(content().string(Matchers.containsString("LOT-F9")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("LOT-C9"))));
    }

    @Test
    void US34_6a_残日数で絞り込める() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-D3", 5, 3, 場所);
        入荷する(商品, "LOT-D40", 5, 40, 場所);

        mockMvc.perform(get(画面).param("location", 場所).param("days", "7"))
                .andExpect(content().string(Matchers.containsString("LOT-D3")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("LOT-D40"))));
    }

    @Test
    void US34_6c_期限切れは_語でも示す() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-X1", 5, 3, 場所);
        jdbc.update("UPDATE \"在庫ロット\" SET \"期限\" = ? WHERE \"ロット番号\" = 'LOT-X1' AND \"商品コード\" = ?",
                今日.minusDays(2), 商品);

        mockMvc.perform(get(画面).param("location", 場所))
                .andExpect(content().string(Matchers.containsString("LOT-X1")))
                .andExpect(content().string(Matchers.containsString("（期限切れ）")));
    }

    @Test
    void US34_6d_該当が0件なら_その旨を出す() throws Exception {
        mockMvc.perform(get(画面).param("location", 場所を作る()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("該当する在庫はありません")));
    }

    @Test
    void 条件の誤りは_メッセージで返し_一覧は出さない() throws Exception {
        mockMvc.perform(get(画面).param("days", "abc"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("role=\"alert\"")))
                .andExpect(content().string(Matchers.containsString("残日数は数字で入力してください")));
        mockMvc.perform(get(画面).param("days", "-1"))
                .andExpect(content().string(Matchers.containsString("残日数は 0 以上で入力してください")));
        mockMvc.perform(get(画面).param("temperature", "危険"))
                .andExpect(content().string(Matchers.containsString("温度帯が正しくありません")));
        mockMvc.perform(get(画面).param("category", "危険"))
                .andExpect(content().string(Matchers.containsString("在庫区分が正しくありません")));
    }

    @Test
    void US34_7_冷凍在庫の推移と期限別内訳を出す() throws Exception {
        mockMvc.perform(get(画面))
                .andExpect(content().string(Matchers.containsString("冷凍在庫の週次推移")))
                .andExpect(content().string(Matchers.containsString("2030-03-31")))
                .andExpect(content().string(Matchers.containsString("冷凍在庫の期限別内訳")))
                .andExpect(content().string(Matchers.containsString("7 日以内")))
                .andExpect(content().string(Matchers.containsString("それ以降")));
    }

    @Test
    void 商品名を出し_絞り込みの商品は名前で選べる() throws Exception {
        String 場所 = 場所を作る();
        String 商品 = 商品(温度帯.冷蔵);
        入荷する(商品, "LOT-N1", 4, 5, 場所);
        String 名前 = jdbc.queryForObject("SELECT \"商品名\" FROM \"商品マスタ\" WHERE \"商品コード\" = ?", String.class, 商品);

        String 本文 = mockMvc.perform(get(画面).param("location", 場所).param("product", 商品))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).as("一覧に商品名が出て、商品は名前で選ぶ（入力欄ではなく、選択肢）")
                .contains("<td>" + 名前)
                .contains("<option value=\"" + 商品 + "\" selected=\"selected\">" + 名前)
                .doesNotContain("<input type=\"text\" name=\"product\"");
    }
    private String 場所を作る() {
        String コード = "V-" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"ロケーションマスタ\" (\"ロケーションコード\", \"倉庫コード\", \"保管場所区分\", \"作成者\", \"更新者\") "
                + "SELECT ?, \"倉庫コード\", '冷蔵庫', 't', 't' FROM \"ロケーションマスタ\" WHERE \"ロケーションコード\" = 'FACTORY-COLD'",
                コード);
        return コード;
    }

    private void 入荷する(String 商品, String ロット, int 数量, int 期限までの日数, String 場所) {
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '在庫照会画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, 場所));
    }

    private String 商品(温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("在庫照会画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
