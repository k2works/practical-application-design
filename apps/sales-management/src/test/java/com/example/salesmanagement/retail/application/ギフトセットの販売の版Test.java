package com.example.salesmanagement.retail.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.application.ギフトセットの構成の変更;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.販売の組み立て;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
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

/** ギフトセットを売った明細に、そのときの構成の版が残る（US-05 の受入条件 6）。 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@WithMockUser("staff")
class ギフトセットの販売の版Test {

    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private ギフトセットの登録 登録;

    @Autowired
    private ギフトセットの構成の変更 変更;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private 店頭販売の確定 確定;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Autowired
    private 販売の組み立て 組み立て;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 会計はそのときの版を残し前の販売は変わらない() {
        商品 ハム = 単品();
        商品 ギフト = ギフト(ハム);

        String 前 = 売る(ギフト);
        変更.変更する(ギフト.商品コード(), 1, 明細(ハム, 2));
        String 後 = 売る(ギフト);

        assertThat(版(前)).isEqualTo(1);
        assertThat(版(後)).isEqualTo(2);
    }

    @Test
    void 店頭販売の画面の区分にギフトセットがある() throws Exception {
        mockMvc.perform(get("/retail-sales"))
                .andExpect(content().string(Matchers.containsString("data-category=\"ギフトセット\"")));
    }

    @Test
    void 単品の明細は版を持たない() {
        assertThat(版(売る(単品()))).isNull();
    }

    @Test
    void 後入力の日付には_その日の終わりの版を使う() {
        商品 ハム = 単品();
        商品 ギフト = ギフト(ハム);
        変更.変更する(ギフト.商品コード(), 1, 明細(ハム, 2));
        LocalDate 今日 = LocalDate.now(時計);
        作成日を(ギフト, 1, 今日.minusDays(10));
        作成日を(ギフト, 2, 今日.minusDays(3));

        assertThat(商品一覧.構成の版を探す(ギフト.商品コード(), 今日.minusDays(4))).contains(1);
        assertThat(商品一覧.構成の版を探す(ギフト.商品コード(), 今日.minusDays(3))).contains(2);
        assertThat(商品一覧.構成の版を探す(ギフト.商品コード(), 今日.minusDays(20))).contains(1);
        assertThat(商品一覧.構成の版を探す(ハム.商品コード(), 今日)).isEmpty();
    }

    @Test
    void 版の作成日時はアプリの時計で付く() {
        商品 ギフト = ギフト(単品());

        assertThat(jdbc.queryForObject("SELECT CAST(\"作成日時\" AS DATE) FROM \"ギフトセット構成データ\""
                + " WHERE \"ギフト商品コード\" = ?", LocalDate.class, ギフト.商品コード().値()))
                .isEqualTo(LocalDate.now(時計));
    }

    @Test
    void 後入力の明細は販売した日の版になる() {
        商品 ハム = 単品();
        商品 ギフト = ギフト(ハム);
        変更.変更する(ギフト.商品コード(), 1, 明細(ハム, 2));
        LocalDate 今日 = LocalDate.now(時計);
        作成日を(ギフト, 1, 今日.minusDays(10));
        作成日を(ギフト, 2, 今日.minusDays(3));
        下書き 控え = new 下書き(List.of(new 下書きの行(ギフト.商品コード(), 1)));

        assertThat(組み立て.評価する(控え, 今日, 今日.minusDays(4)).明細().明細())
                .extracting(明細 -> 明細.品().構成版()).containsExactly(1);
    }

    @Test
    void 構成商品が販売終了でも今の版のセットは売れる() {
        商品 ハム = 単品();
        商品 ギフト = ギフト(ハム);
        jdbc.update("UPDATE \"商品マスタ\" SET \"販売終了日\" = DATE '2000-01-01' WHERE \"商品コード\" = ?",
                ハム.商品コード().値());

        assertThat(版(売る(ギフト))).isEqualTo(1);
    }

    private void 作成日を(商品 ギフト, int 版, LocalDate 日) {
        jdbc.update("UPDATE \"ギフトセット構成データ\" SET \"作成日時\" = ? WHERE \"ギフト商品コード\" = ? AND \"構成版\" = ?",
                日.atTime(12, 0), ギフト.商品コード().値(), 版);
    }

    private String 売る(商品 商品) {
        return 確定.確定する(UUID.randomUUID(), new 下書き(List.of(new 下書きの行(商品.商品コード(), 1)))).番号().値();
    }

    private Integer 版(String 販売番号) {
        return jdbc.queryForObject("SELECT d.\"構成版\" FROM \"店頭販売明細\" d JOIN \"店頭販売データ\" s"
                + " ON s.\"ID\" = d.\"店頭販売ID\" WHERE s.\"店頭販売番号\" = ?", Integer.class, 販売番号);
    }

    private static 構成明細の一覧 明細(商品 商品, int 数量) {
        return new 構成明細の一覧(List.of(new 構成明細(商品.商品コード(), 数量)));
    }

    private 商品 ギフト(商品 中身) {
        return 登録.登録する(new ギフトセットの内容(
                new 商品名("販売セット" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(), 明細(中身, 1)));
    }

    private 商品 単品() {
        return 単品の登録.登録する(
                new 商品の内容(
                        new 商品名("中身" + UUID.randomUUID(), "なかみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵), 税),
                new 単価(new 金額(500)));
    }
}
