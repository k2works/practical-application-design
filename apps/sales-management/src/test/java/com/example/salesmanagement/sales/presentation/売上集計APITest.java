package com.example.salesmanagement.sales.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * 売上の集計 API（US-20）。期間の合計と前期比、区分別・商品別、取消の打ち消し。
 * ほかのテストの販売と混ざらないよう、テストごとに遠い未来の日付を使う。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 売上集計APITest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 売上リポジトリ 売上;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 日の合計と区分別と商品別が出て_明細の合計と一致する() throws Exception {
        LocalDate 日 = LocalDate.of(2040, 5, 1);
        String 食肉 = 商品を登録する(商品区分.食肉, 販売単位.計量売り);
        String 加工品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(食肉, 日);
        仕込む(食肉, 日);
        仕込む(加工品, 日);

        集計("unit=day&date=" + 日)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value("2040-05-01"))
                .andExpect(jsonPath("$.to").value("2040-05-01"))
                .andExpect(jsonPath("$.total").value(2592))
                .andExpect(jsonPath("$.reconciled").value(true))
                .andExpect(jsonPath("$.categories.length()").value(2))
                .andExpect(jsonPath("$.categories[0].category").value("食肉"))
                .andExpect(jsonPath("$.categories[0].amount").value(1728))
                .andExpect(jsonPath("$.categories[0].quantity").value(2))
                .andExpect(jsonPath("$.categories[1].category").value("加工品"))
                .andExpect(jsonPath("$.products.length()").value(2))
                .andExpect(jsonPath("$.products[0].productCode").value(食肉))
                .andExpect(jsonPath("$.products[0].name").value("仕込みの商品"));
    }

    @Test
    void 取消は赤伝で打ち消され_販売の合計と一致する() throws Exception {
        LocalDate 日 = LocalDate.of(2040, 6, 3);
        String 残す商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        String 取り消す商品 = 商品を登録する(商品区分.総菜, 販売単位.個数売り);
        仕込む(残す商品, 日);
        String 取り消す販売 = 仕込む(取り消す商品, 日);

        取り消す(取り消す販売, 日);

        集計("unit=day&date=" + 日)
                .andExpect(jsonPath("$.total").value(864))
                .andExpect(jsonPath("$.reconciled").value(true))
                .andExpect(jsonPath("$.products.length()").value(1))
                .andExpect(jsonPath("$.products[0].productCode").value(残す商品))
                .andExpect(jsonPath("$.categories.length()").value(1));
    }

    @Test
    void 後日の取消は_元の日はそのままで取り消した日に負の売上が立つ() throws Exception {
        LocalDate 販売日 = LocalDate.of(2040, 6, 10);
        LocalDate 取消日 = 販売日.plusDays(1);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        取り消す(仕込む(商品, 販売日), 取消日);

        集計("unit=day&date=" + 販売日).andExpect(jsonPath("$.total").value(864));
        集計("unit=day&date=" + 取消日)
                .andExpect(jsonPath("$.total").value(-864))
                .andExpect(jsonPath("$.reconciled").value(true))
                .andExpect(jsonPath("$.products[0].amount").value(-864));
    }

    @Test
    void 週は月曜始まりで_前期比は直前の週と比べる() throws Exception {
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(商品, LocalDate.of(2040, 7, 2));
        仕込む(商品, LocalDate.of(2040, 7, 8));
        仕込む(商品, LocalDate.of(2040, 7, 9));
        仕込む(商品, LocalDate.of(2040, 6, 26));

        集計("unit=week&date=2040-07-04")
                .andExpect(jsonPath("$.from").value("2040-07-02"))
                .andExpect(jsonPath("$.to").value("2040-07-08"))
                .andExpect(jsonPath("$.total").value(1728))
                .andExpect(jsonPath("$.previousTotal").value(864))
                .andExpect(jsonPath("$.change").value(864))
                .andExpect(jsonPath("$.changeRate").value("+100.0%"))
                .andExpect(jsonPath("$.comparisonLabel").value("前週比"))
                .andExpect(jsonPath("$.ratio").value("200%"))
                .andExpect(jsonPath("$.previousFrom").value("2040-06-25"))
                .andExpect(jsonPath("$.previousTo").value("2040-07-01"))
                .andExpect(jsonPath("$.comparable").value(true));
    }

    @Test
    void 前期の売上がなければ比べない() throws Exception {
        仕込む(商品を登録する(商品区分.加工品, 販売単位.個数売り), LocalDate.of(2041, 3, 15));

        集計("unit=month&date=2041-03-20")
                .andExpect(jsonPath("$.from").value("2041-03-01"))
                .andExpect(jsonPath("$.to").value("2041-03-31"))
                .andExpect(jsonPath("$.total").value(864))
                .andExpect(jsonPath("$.comparable").value(false))
                .andExpect(jsonPath("$.changeRate").value("前期なし"))
                .andExpect(jsonPath("$.comparisonLabel").value("前月比"))
                .andExpect(jsonPath("$.ratio").value("前期なし"))
                .andExpect(jsonPath("$.previousFrom").value("2041-02-01"))
                .andExpect(jsonPath("$.previousTo").value("2041-02-28"));
    }

    @Test
    void 任意の期間は開始と終了を指定する() throws Exception {
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        仕込む(商品, LocalDate.of(2040, 9, 1));
        仕込む(商品, LocalDate.of(2040, 9, 5));
        仕込む(商品, LocalDate.of(2040, 9, 6));

        集計("from=2040-09-01&to=2040-09-05")
                .andExpect(jsonPath("$.total").value(1728))
                .andExpect(jsonPath("$.days").value(5));
    }

    @Test
    void 期間が正しくなければ断る() throws Exception {
        集計("from=2040-09-05&to=2040-09-01")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("期間の開始は、終了の日以前にしてください"));
        集計("from=2040-01-01&to=2041-01-01")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("期間は 366 日までにしてください"));
        集計("unit=day")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("日付を指定してください"));
        集計("unit=year&date=2040-01-01")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("単位は day・week・month のいずれかです"));
    }

    @Test
    void 商品別は50件まで_越えた分は1行にまとめ_合計は保つ() throws Exception {
        List<String> 商品 = IntStream.range(0, 売上の集計の上限 + 1)
                .mapToObj(i -> 商品を登録する(商品区分.加工品, 販売単位.個数売り)).toList();
        LocalDate ちょうど = LocalDate.of(2040, 10, 1);
        LocalDate 越える = LocalDate.of(2040, 10, 2);
        商品.stream().limit(売上の集計の上限).forEach(コード -> 仕込む(コード, ちょうど));
        商品.forEach(コード -> 仕込む(コード, 越える));

        集計("unit=day&date=" + ちょうど)
                .andExpect(jsonPath("$.products.length()").value(売上の集計の上限))
                .andExpect(jsonPath("$.products[?(@.name == 'その他')]").isEmpty())
                .andExpect(jsonPath("$.reconciled").value(true));
        集計("unit=day&date=" + 越える)
                .andExpect(jsonPath("$.products.length()").value(売上の集計の上限 + 1))
                .andExpect(jsonPath("$.products[" + 売上の集計の上限 + "].name").value("その他"))
                .andExpect(jsonPath("$.products[" + 売上の集計の上限 + "].amount").value(864))
                .andExpect(jsonPath("$.total").value(864L * (売上の集計の上限 + 1)))
                .andExpect(jsonPath("$.reconciled").value(true));
    }

    @Test
    void 紙の金額で入力した後入力の販売も_売上の合計と一致する() throws Exception {
        // 後入力は過去の日時だけ。時計が固定なので、ほかのテストの販売と同じ日になりうる。増えた分で確かめる。
        LocalDate 日 = LocalDate.now(時計).minusDays(30);
        String 商品 = 商品を登録する(商品区分.加工品, 販売単位.個数売り);
        long 前 = 日の合計(日);

        mockMvc.perform(post("/api/v1/retail-sales/backfill").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"requestId\":\"" + UUID.randomUUID() + "\",\"saleDateTime\":\"" + 日
                                + "T15:30:00\",\"acknowledgeDuplicate\":false,\"lines\":[{\"productCode\":\"" + 商品
                                + "\",\"quantity\":3,\"paperAmount\":2455}]}"))
                .andExpect(status().isCreated());

        集計("unit=day&date=" + 日)
                .andExpect(jsonPath("$.total").value(前 + 2455))
                .andExpect(jsonPath("$.products[?(@.productCode == '" + 商品 + "')].amount").value(2455))
                .andExpect(jsonPath("$.reconciled").value(true));
    }

    @Test
    void 閲覧を監査に残し_備考に個人情報を書かない() throws Exception {
        LocalDate 日 = LocalDate.of(2040, 12, 1);

        集計("unit=day&date=" + 日).andExpect(status().isOk());

        assertThat(jdbc.queryForObject(
                "SELECT COALESCE(\"備考\", '') FROM \"監査ログデータ\" WHERE \"テーブル名\" = '売上データ'"
                        + " AND CAST(\"操作\" AS VARCHAR) = '閲覧' AND \"レコードID\" = ?"
                        + " ORDER BY \"ID\" DESC LIMIT 1", String.class, "2040-12-01〜2040-12-01"))
                .isEqualTo("売上の集計を表示");
    }

    private static final int 売上の集計の上限 = com.example.salesmanagement.sales.domain.売上の集計.商品別の上限;

    private long 日の合計(LocalDate 日) throws Exception {
        String 本文 = 集計("unit=day&date=" + 日).andReturn().getResponse().getContentAsString();
        return Long.parseLong(本文.replaceAll(".*\"total\":(-?\\d+),.*", "$1"));
    }

    private ResultActions 集計(String 問い合わせ) throws Exception {
        return mockMvc.perform(get("/api/v1/sales/summary?" + 問い合わせ));
    }

    /** 1 個 800 円（外税 8%）で 864 円の販売と売上を、その日に仕込む。販売番号を返す。 */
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
                        new 商品名("集計の商品-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 単位, 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
