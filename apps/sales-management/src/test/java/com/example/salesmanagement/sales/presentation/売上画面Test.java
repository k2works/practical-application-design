package com.example.salesmanagement.sales.presentation;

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
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDate;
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

/** 売上ダッシュボード（S-10）。専務が期間を指定して、合計・前期比・区分別・商品別を見る（US-20）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上画面Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 販売ごとの明細が上限を超えたと戻されたときは_普通の文で案内する() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("from", "2046-04-05").param("to", "2046-04-05")
                        .param("csv", "too-large"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "販売ごとの明細は 10,000 行を超えるため出力できません。期間を短くして「表示する」を押してから、もう一度出力してください")));
    }

    @Test
    void 条件を省くと今日の日の集計を開く() throws Exception {
        mockMvc.perform(get("/sales-dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("売上（直営小売）")))
                .andExpect(content().string(Matchers.containsString("2030-04-01")));
    }

    @Test
    void 期間を指定すると合計と前期比と区分別と商品別が出て_内訳の一致を示す() throws Exception {
        LocalDate 日 = LocalDate.of(2042, 5, 7);
        String 食肉 = 商品を登録する(商品区分.食肉, 販売単位.計量売り);
        String 加工品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(食肉, 日);
        仕込む(加工品, 日);
        仕込む(加工品, 日.minusWeeks(1));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("1,728 円")))
                .andExpect(content().string(Matchers.containsString("前週比 200%")))
                .andExpect(content().string(Matchers.containsString("商品区分別")))
                .andExpect(content().string(Matchers.containsString("食肉")))
                .andExpect(content().string(Matchers.containsString("加工品")))
                .andExpect(content().string(Matchers.containsString("商品別")))
                .andExpect(content().string(Matchers.containsString("内訳の合計は、売上の合計と一致しています")));
    }

    @Test
    void 取消分は打ち消した合計で出る() throws Exception {
        LocalDate 日 = LocalDate.of(2042, 6, 4);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(商品, 日);
        取り消す(仕込む(商品, 日), 日);

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("864 円")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("1,728 円"))));
    }

    @Test
    void 週と月と任意の期間に切り替えられる() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "week").param("date", "2042-07-09"))
                .andExpect(content().string(Matchers.containsString("2042-07-07 〜 2042-07-13")));
        mockMvc.perform(get("/sales-dashboard").param("unit", "month").param("date", "2042-07-09"))
                .andExpect(content().string(Matchers.containsString("2042-07-01 〜 2042-07-31")));
        mockMvc.perform(get("/sales-dashboard").param("unit", "range")
                        .param("from", "2042-07-03").param("to", "2042-07-05"))
                .andExpect(content().string(Matchers.containsString("2042-07-03 〜 2042-07-05")));
    }

    @Test
    void フォームが送る空の開始と終了は_指定なしとして扱う() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "month").param("date", "2042-07-09")
                        .param("from", "").param("to", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("2042-07-01 〜 2042-07-31")));
    }

    @Test
    void 比べる期間の売上がなければ_読める文で伝える() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "week").param("date", "2042-07-09"))
                .andExpect(content().string(Matchers.containsString("前週比 なし（比べる期間の売上がありません）")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("前期なし"))));
    }

    @Test
    void 販売ごとの明細の_CSV_を出すリンクは_表示している期間の開始と終了を持つ() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "week").param("date", "2042-07-09"))
                .andExpect(content().string(Matchers.containsString(
                        "/api/v1/sales/sale-details.csv?from=2042-07-07&amp;to=2042-07-13")))
                .andExpect(content().string(Matchers.containsString("販売ごとの明細を CSV で出力する")));
    }

    @Test
    void 明細の_CSV_を出すリンクは_表示している期間と同じ条件を持つ() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "week").param("date", "2042-07-09"))
                .andExpect(content().string(Matchers.containsString(
                        "/api/v1/sales/details.csv?unit=week&amp;date=2042-07-09")));
    }

    @Test
    void 期間が正しくなければ理由を示し_入力を残す() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "range")
                        .param("from", "2042-07-05").param("to", "2042-07-03"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.containsString("期間の開始は、終了の日以前にしてください")))
                .andExpect(content().string(Matchers.containsString("value=\"2042-07-05\"")));
    }

    private String 仕込む(String 商品, LocalDate 日) {
        return 販売の仕込み.仕込む(jdbc, 商品, 日.atTime(10, 0));
    }

    private void 取り消す(String 販売番号, LocalDate 取消日) {
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売番号));
        売上.打ち消す(販売ID, 取消日, "EMP-002");
    }

    private String 商品を登録する(商品区分 区分, 販売単位 単位) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("画面の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 単位, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
