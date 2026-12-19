package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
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
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.testsupport.販売の仕込み;
import com.example.salesmanagement.testsupport.重ならない日付;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * 売上ダッシュボード（S-10）の、顧客紐づけ率と顧客別の購入実績の上位（US-21、Bolt 58-3）。
 * 氏名は画面だけに出し、監査の備考には出さない（Q35、IT7 Q11）。期間は、テストごとに固有にして母集団を固定する（T53）。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上画面の顧客別Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 販売がない期間は_率がなく_紐づいた販売がないと伝える() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 重ならない日付.次().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("顧客紐づけ率")))
                .andExpect(content().string(Matchers.containsString("なし（期間に販売がありません）")))
                .andExpect(content().string(Matchers.containsString("この期間に、顧客に紐づいた販売はありません。")));
    }

    @Test
    void 顧客ありと匿名が1件ずつなら_率と上位と未紐づけの行が出る() throws Exception {
        LocalDate 日 = 重ならない日付.次();
        String 氏名 = "画面確認 " + UUID.randomUUID().toString().substring(0, 8);
        String 商品 = 商品を登録する();
        String 顧客 = 顧客を登録する(氏名);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客);
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("件数 50%（1 / 2 件）")))
                .andExpect(content().string(Matchers.containsString("金額 50%（864 / 1,728 円）")))
                .andExpect(content().string(Matchers.containsString(顧客)))
                .andExpect(content().string(Matchers.containsString(氏名)))
                .andExpect(content().string(Matchers.containsString("顧客未紐づけ")));
    }

    @Test
    void 匿名だけなら_率は0パーセントで_上位の表は出さず_未紐づけを表の外に書く() throws Exception {
        LocalDate 日 = 重ならない日付.次();
        販売の仕込み.仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("件数 0%（0 / 1 件）")))
                .andExpect(content().string(Matchers.containsString("この期間に、顧客に紐づいた販売はありません。")))
                .andExpect(content().string(Matchers.containsString("顧客未紐づけ：1 件・864 円")));
    }

    @Test
    void 顧客が12人なら_表の最後に11位以下の人数と合計金額が出て_氏名は出ない() throws Exception {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        List<String> 氏名 = IntStream.range(0, 顧客別の購入実績の一覧.上位の件数 + 2)
                .mapToObj(番 -> "十一位以下 " + UUID.randomUUID().toString().substring(0, 8)).toList();
        氏名.forEach(名 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する(名)));

        String 画面 = mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("data-row=\"below-top\"")))
                .andExpect(content().string(Matchers.containsString("11 位以下 2 人")))
                .andExpect(content().string(Matchers.containsString("1 人あたり平均 864 円")))
                .andExpect(content().string(Matchers.containsString("計 1,728 円")))
                .andExpect(content().string(Matchers.containsString("計 2 回")))
                .andExpect(content().string(Matchers.containsString("data-row=\"linked-total\"")))
                .andExpect(content().string(Matchers.containsString("紐づけ済み 計 12 人")))
                .andExpect(content().string(Matchers.containsString("計 10,368 円")))
                .andExpect(content().string(Matchers.containsString("計 12 回")))
                .andExpect(content().string(Matchers.containsString("11 位以下は、氏名を出さず、まとめた値だけです。")))
                .andExpect(content().string(Matchers.containsString("表に出る顧客すべての合計です")))
                .andExpect(content().string(Matchers.containsString("同じか、それより大きくなります")))
                .andReturn().getResponse().getContentAsString();

        assertThat(氏名.stream().filter(画面::contains).count()).isEqualTo(顧客別の購入実績の一覧.上位の件数);
    }

    @Test
    void 顧客が12人で_3人が2回買っていれば_2回以上購入の人数と割合が出て_数え方の注記がある() throws Exception {
        LocalDate 日 = 重ならない日付.次();
        String 商品 = 商品を登録する();
        List<String> 顧客 = IntStream.range(0, 顧客別の購入実績の一覧.上位の件数 + 2)
                .mapToObj(番 -> 顧客を登録する("繰り返し " + UUID.randomUUID().toString().substring(0, 8))).toList();
        顧客.forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 番号));
        顧客.subList(0, 3).forEach(番号 -> 販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(11, 0), 番号));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("data-row=\"repeat\">2 回以上購入 3 人（紐づけ済みの 25%）</p>")))
                .andExpect(content().string(Matchers.containsString(
                        "期間に 2 回以上買った顧客の人数です（同じ日の 2 回も数えます。案内の来店回数とは数え方が違います）。")))
                .andExpect(content().string(Matchers.containsString("data-row=\"first\">期間に初めて購入 12 人</p>")))
                .andExpect(content().string(Matchers.containsString("会員になった日ではなく、売上の履歴で決めます")));
    }

    @Test
    void 顧客がいなければ_2回以上と初めての行は出ない() throws Exception {
        LocalDate 日 = 重ならない日付.次();

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-row=\"repeat\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-row=\"first\""))));
    }

    @Test
    void 顧客がちょうど10人なら_11位以下の行は出ない() throws Exception {
        LocalDate 日 = LocalDate.of(2047, 3, 6);
        String 商品 = 商品を登録する();
        IntStream.range(0, 顧客別の購入実績の一覧.上位の件数).forEach(番 ->
                販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("ちょうど " + UUID.randomUUID())));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("below-top"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("1 人あたり平均"))))
                .andExpect(content().string(Matchers.containsString("紐づけ済み 計 10 人")));
    }

    @Test
    void 氏名は監査の備考にも_CSV_にも出ない() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 4, 5);
        String 氏名 = "秘密の氏名 " + UUID.randomUUID().toString().substring(0, 8);
        String 顧客 = 顧客を登録する(氏名);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0), 顧客);

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString(氏名)));
        List<String> 備考 = jdbc.queryForList(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"備考\" LIKE '顧客別の購入実績を表示%' ORDER BY \"ID\" DESC",
                String.class);
        String 明細のCSV = mockMvc.perform(get("/api/v1/sales/details.csv")
                        .param("unit", "day").param("date", 日.toString()))
                .andReturn().getResponse().getContentAsString();

        assertThat(備考).isNotEmpty().first().isEqualTo("顧客別の購入実績を表示（1 人）");
        assertThat(String.join(" ", 備考)).doesNotContain(氏名).doesNotContain(顧客);
        assertThat(明細のCSV).doesNotContain(氏名);
    }

    @Test
    void 期間が正しくなければ_顧客別の表は出さない() throws Exception {
        mockMvc.perform(get("/sales-dashboard").param("unit", "range")
                        .param("from", "2044-05-05").param("to", "2044-05-03"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().string(Matchers.not(Matchers.containsString("顧客紐づけ率"))));
    }

    @Test
    void 前の週より上がれば_ポイントの増減と前の週の率が出る() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 6, 8);
        String 商品 = 商品を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.minusDays(7).atTime(10, 0), 顧客を登録する("前週 " + UUID.randomUUID()));
        販売の仕込み.仕込む(jdbc, 商品, 日.minusDays(7).atTime(11, 0));
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("今週 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("件数 100%（1 / 1 件）")))
                .andExpect(content().string(Matchers.containsString("前週との差 +50 ポイント（前週 50%、1 / 2 件）")));
    }

    @Test
    void 前の週より下がれば_負のポイントで出る() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 7, 13);
        String 商品 = 商品を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.minusDays(7).atTime(10, 0), 顧客を登録する("前週 " + UUID.randomUUID()));
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("今週 " + UUID.randomUUID()));
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("前週との差 -50 ポイント（前週 100%、1 / 1 件）")));
    }

    @Test
    void 前の週に販売がなければ_比べられないと伝える() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 8, 10);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0), 顧客を登録する("今週 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("前週との差 なし（前週の紐づけ率を出せません）")))
                .andExpect(content().string(Matchers.containsString("前週比 なし（比べる期間の売上がありません）")));
    }

    @Test
    void 今期に販売がなければ_今期の率が出せないと伝える() throws Exception {
        LocalDate 日 = LocalDate.of(2047, 4, 10);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 日.minusDays(7).atTime(10, 0), 顧客を登録する("前週 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("前週との差 なし（この期間の紐づけ率を出せません）")));
    }

    @Test
    void 前の月と比べるときは_前月比と前月の件数が出る() throws Exception {
        LocalDate 日 = LocalDate.of(2046, 12, 14);
        String 商品 = 商品を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, LocalDate.of(2046, 11, 14).atTime(10, 0), 顧客を登録する("前月 " + UUID.randomUUID()));
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("今月 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "month").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("前月との差 ")))
                .andExpect(content().string(Matchers.containsString("（前月 ")));
    }

    @Test
    void 顧客未紐づけは_上位の表の行にせず_表の外に書く() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 9, 7);
        String 商品 = 商品を登録する();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("上位 " + UUID.randomUUID()));
        販売の仕込み.仕込む(jdbc, 商品, 日.atTime(11, 0));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("顧客未紐づけ：1 件・864 円")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("<td colspan=\"2\">顧客未紐づけ"))))
                .andExpect(content().string(Matchers.stringContainsInOrder(
                        "</table>", "data-row=\"unlinked\"", "data-row=\"repeat\"")));
    }

    @Test
    void 取消だけの期間は_取消が販売を上回ると伝え_上位の表は出さない() throws Exception {
        LocalDate 販売日 = LocalDate.of(2044, 10, 31);
        LocalDate 取消日 = LocalDate.of(2044, 11, 1);
        String 販売 = 販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 販売日.atTime(10, 0), 顧客を登録する("取消 " + UUID.randomUUID()));
        long 販売ID = Objects.requireNonNull(jdbc.queryForObject(
                "SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?", Long.class, 販売));
        売上.打ち消す(販売ID, 取消日, "EMP-002");

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 取消日.toString()))
                .andExpect(content().string(Matchers.containsString("なし（取消が販売を上回っています）")))
                .andExpect(content().string(Matchers.containsString("この期間に、顧客に紐づいた販売はありません。")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("aria-label=\"顧客別の購入実績\""))));
    }

    @Test
    void 顧客ごとの購入金額と購入回数が_行に出る() throws Exception {
        LocalDate 日 = LocalDate.of(2044, 11, 9);
        String 商品 = 商品を登録する();
        String 二回の顧客 = 顧客を登録する("二回 " + UUID.randomUUID());
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 二回の顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(11, 0), 二回の顧客);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(12, 0), 顧客を登録する("一回 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("1,728 円")))
                .andExpect(content().string(Matchers.containsString("2 回")))
                .andExpect(content().string(Matchers.containsString("864 円")))
                .andExpect(content().string(Matchers.containsString("1 回")));
    }

    @Test
    @Transactional
    void 初めて購入の説明に_売上の記録の開始日が出る() throws Exception {
        String 商品 = 商品を登録する();
        販売の仕込み.仕込む(jdbc, 商品, LocalDate.of(1900, 1, 5).atTime(10, 0));
        LocalDate 日 = 重ならない日付.次();
        販売の仕込み.顧客つきで仕込む(jdbc, 商品, 日.atTime(10, 0), 顧客を登録する("開始日 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString(
                        "売上の記録は 1900-01-05 からしかないので、その日に近い期間は、多くの人が「初めて」と出ます。")));
    }

    private static final String 歳暮の一言 = "12 月は歳暮の大口の注文が上位に並びます。固定客の動きは、12 月以外の月か、前の年の 12 月で見てください。";

    @Test
    @Transactional
    void 十二月の期間は_歳暮の一言と_行ごとの注記が出る() throws Exception {
        販売の仕込み.仕込む(jdbc, 商品を登録する(), LocalDate.of(1900, 1, 5).atTime(10, 0));
        LocalDate 日 = 重ならない日付.次の(Month.DECEMBER);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0), 顧客を登録する("歳暮 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString(歳暮の一言)))
                .andExpect(content().string(Matchers.containsString("data-note=\"linked-total\"")))
                .andExpect(content().string(Matchers.containsString("data-note=\"repeat\"")))
                .andExpect(content().string(Matchers.containsString("data-note=\"first\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-note=\"below-top\""))));
    }

    @Test
    void 十二月でも顧客がいなければ_歳暮の一言は出ない() throws Exception {
        String 日 = 重ならない日付.次の(Month.DECEMBER).toString();

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-season="))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-note="))));
    }

    @Test
    void 十二月を含まない期間は_歳暮の一言が出ない() throws Exception {
        LocalDate 日 = 重ならない日付.次の(Month.NOVEMBER);
        販売の仕込み.顧客つきで仕込む(jdbc, 商品を登録する(), 日.atTime(10, 0), 顧客を登録する("平月 " + UUID.randomUUID()));

        mockMvc.perform(get("/sales-dashboard").param("unit", "day").param("date", 日.toString()))
                .andExpect(content().string(Matchers.containsString("data-note=\"repeat\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-season="))));
    }

    private String 顧客を登録する(String 氏名) {
        return 顧客登録.登録する(new 顧客名(氏名),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号().値();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("顧客別画面の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
