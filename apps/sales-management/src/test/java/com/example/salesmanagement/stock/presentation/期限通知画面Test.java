package com.example.salesmanagement.stock.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import com.example.salesmanagement.stock.application.期限の確認;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** S-19 期限の通知と、S-19b 期限の閾値（US-35）。通知の一覧、既読、閾値の変更と変更の記録。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 期限通知画面Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final String 通知画面 = "/stock/expiry-alerts";
    private static final String 閾値画面 = "/stock/expiry-thresholds";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 期限の確認 確認;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void US35_通知の画面は_ロットと状態と既読の操作を出す() throws Exception {
        String ロット = 期限間近のロットを通知する();

        mockMvc.perform(get(通知画面))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString(ロット)))
                .andExpect(content().string(Matchers.containsString("期限間近")))
                .andExpect(content().string(Matchers.containsString("既読にする")))
                .andExpect(content().string(Matchers.containsString("メールは送りません")));
    }

    @Test
    void US35_既読にすると_未読が減り_何度押しても1件() throws Exception {
        String ロット = 期限間近のロットを通知する();
        long 通知ID = 通知ID(ロット);

        long 前 = 未読の件数();

        mockMvc.perform(post(通知画面 + "/" + 通知ID + "/read").with(csrf())).andExpect(redirectedUrl(通知画面));
        mockMvc.perform(post(通知画面 + "/" + 通知ID + "/read").with(csrf())).andExpect(redirectedUrl(通知画面));

        assertThat(未読の件数()).as("未読の件数（メニューの数）").isEqualTo(前 - 1);

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"期限通知の既読データ\" WHERE \"期限通知ID\" = ?",
                Integer.class, 通知ID)).isEqualTo(1);
    }

    private long 未読の件数() {
        return Objects.requireNonNull(jdbc.queryForObject("SELECT COUNT(*) FROM \"期限通知データ\" n WHERE NOT EXISTS ("
                + "SELECT 1 FROM \"期限通知の既読データ\" r WHERE r.\"期限通知ID\" = n.\"ID\" AND r.\"ログインID\" = ?)",
                Long.class, "senmu"));
    }

    @Test
    void US35_閾値の画面は_温度帯ごとの閾値を出す() throws Exception {
        mockMvc.perform(get(閾値画面))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("冷蔵")))
                .andExpect(content().string(Matchers.containsString("冷凍")))
                .andExpect(content().string(Matchers.containsString("常温")));
    }

    @Test
    void US35_閾値を変えると_変更履歴に残り_元に戻せる() throws Exception {
        int 件数 = 変更履歴の件数();

        mockMvc.perform(post(閾値画面).param("temperature", "冷蔵").param("days", "3").with(csrf()))
                .andExpect(redirectedUrl(閾値画面));

        assertThat(閾値("冷蔵")).isEqualTo(3);
        assertThat(変更履歴の件数()).isEqualTo(件数 + 1);
    }

    @Test
    void US35_監査_閾値を変えると_変更前と変更後の日数を監査ログに残す() throws Exception {
        String 備考 = "期限の閾値 冷蔵: 2 日 → 4 日";
        int 件数 = 監査の件数(備考);

        mockMvc.perform(post(閾値画面).param("temperature", "冷蔵").param("days", "4").with(csrf()))
                .andExpect(redirectedUrl(閾値画面));

        assertThat(監査の件数(備考)).isEqualTo(件数 + 1);
    }

    private int 監査の件数(String 備考) {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"備考\" = ?", Integer.class, 備考));
    }
    @AfterEach
    void 閾値を初期値に戻す() throws Exception {
        mockMvc.perform(post(閾値画面).param("temperature", "冷蔵").param("days", "2").with(csrf()));
        assertThat(閾値("冷蔵")).isEqualTo(2);
    }

    @Test
    void US35_同じ値に変えても_履歴は増えない() throws Exception {
        int 件数 = 変更履歴の件数();

        mockMvc.perform(post(閾値画面).param("temperature", "冷凍").param("days", "30").with(csrf()))
                .andExpect(redirectedUrl(閾値画面));

        assertThat(変更履歴の件数()).isEqualTo(件数);
    }

    @Test
    void US35_負の閾値や数字でない入力は_メッセージで断る() throws Exception {
        mockMvc.perform(post(閾値画面).param("temperature", "冷蔵").param("days", "-1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("閾値は 0 以上で入力してください")));
        mockMvc.perform(post(閾値画面).param("temperature", "冷蔵").param("days", "abc").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("閾値は 0 以上の整数（日数）で入力してください")));
        assertThat(閾値("冷蔵")).isEqualTo(2);
    }

    @Test
    void US35_通知の一覧は_商品名と残日数と残数を出す() throws Exception {
        String ロット = 期限間近のロットを通知する();
        String 名前 = jdbc.queryForObject("SELECT m.\"商品名\" FROM \"在庫ロット\" l JOIN \"商品マスタ\" m "
                + "ON m.\"商品コード\" = l.\"商品コード\" WHERE l.\"ロット番号\" = ?", String.class, ロット);

        String 本文 = mockMvc.perform(get(通知画面)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(本文).as("期限の 1 日前、残数 5")
                .contains("<th>商品名</th>", "<th>残日数</th>", "<th>残数</th>", "<td>" + 名前)
                .contains("<td class=\"num\">1</td>", "<td class=\"num\">5</td>");
    }
    private String 期限間近のロットを通知する() {
        String ロット = "LOT-AL-" + UUID.randomUUID().toString().substring(0, 8);
        String 仕入先 = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '期限通知画面の仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", 仕入先);
        String 商品 = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("期限通知画面-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
        入荷記録.記録する(new 入荷の入力(
                仕入先, new 商品コード(商品), 今日, 5, 5, 今日.plusDays(1), null, ロット, "FACTORY-COLD"));
        確認.今日の状態を調べて通知する();
        return ロット;
    }

    private long 通知ID(String ロット) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT n.\"ID\" FROM \"期限通知データ\" n JOIN \"在庫ロット\" l ON l.\"ID\" = n.\"在庫ロットID\" WHERE l.\"ロット番号\" = ?",
                Long.class, ロット));
    }

    private int 閾値(String 温度) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"閾値日数\" FROM \"期限閾値マスタ\" WHERE CAST(\"温度帯\" AS VARCHAR(10)) = ?", Integer.class, 温度));
    }

    private int 変更履歴の件数() {
        return Objects.requireNonNull(
                jdbc.queryForObject("SELECT COUNT(*) FROM \"変更履歴データ\" WHERE \"テーブル名\" = '期限閾値マスタ'", Integer.class));
    }
}
