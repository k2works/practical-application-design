package com.example.salesmanagement.product.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 価格の追加は、前の価格を閉じ、変更履歴と監査ログに残す（US-02）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 価格の追加Test {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 価格の追加 追加;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 追加すると前の価格が閉じて適用日で単価が切り替わる() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 登録.登録する(加工品(), new 単価(new 金額(1200)));

        追加.追加する(商品.商品コード(), 販路.直営小売, new 単価(new 金額(1300)), 今日.plusDays(30));

        assertThat(単価(商品, 今日.plusDays(29))).isEqualTo(1200);
        assertThat(単価(商品, 今日.plusDays(30))).isEqualTo(1300);
        assertThat(行の数("販路別販売単価", 商品)).isEqualTo(2);
        assertThat(jdbc.queryForObject(
                        "SELECT \"適用終了日\" FROM \"販路別販売単価\" WHERE \"商品コード\" = ? AND \"適用開始日\" = ?",
                        LocalDate.class, 商品.商品コード().値(), 今日))
                .isEqualTo(今日.plusDays(29));
    }

    @Test
    void 変更履歴に前の価格を閉じた更新と新しい価格の追加が残る() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 登録.登録する(加工品(), new 単価(new 金額(1200)));

        追加.追加する(商品.商品コード(), 販路.直営小売, new 単価(new 金額(1300)), 今日.plusDays(30));

        assertThat(履歴の数(商品, "UPDATE")).isEqualTo(1);
        assertThat(履歴の数(商品, "INSERT")).isEqualTo(1);
        assertThat(jdbc.queryForObject(
                        "SELECT \"変更者\" FROM \"変更履歴データ\" WHERE \"レコードID\" LIKE ? AND \"操作種別\" = 'INSERT'",
                        String.class, 商品.商品コード().値() + "%"))
                .isEqualTo("senmu");
    }

    @Test
    void 価格の変更が監査ログに残る() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 登録.登録する(加工品(), new 単価(new 金額(1200)));

        追加.追加する(商品.商品コード(), 販路.直営小売, new 単価(new 金額(1300)), 今日.plusDays(30));

        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ? AND CAST(\"操作\" AS VARCHAR) = '価格変更'",
                        Integer.class, 商品.商品コード().値()))
                .isEqualTo(1);
    }

    @Test
    void 重なる価格は断り何も保存しない() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 登録.登録する(加工品(), new 単価(new 金額(1200)));
        追加.追加する(商品.商品コード(), 販路.直営小売, new 単価(new 金額(1300)), 今日.plusDays(30));
        int 履歴 = 履歴の数(商品, "INSERT") + 履歴の数(商品, "UPDATE");

        単価 安い単価 = new 単価(new 金額(1100));
        LocalDate 重なる開始日 = 今日.plusDays(15);

        商品コード 重なる商品 = 商品.商品コード();

        assertThatThrownBy(() -> 追加.追加する(重なる商品, 販路.直営小売, 安い単価, 重なる開始日))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("重なり");

        assertThat(行の数("販路別販売単価", 商品)).isEqualTo(2);
        assertThat(履歴の数(商品, "INSERT") + 履歴の数(商品, "UPDATE")).isEqualTo(履歴);
    }

    @Test
    void 別の販路の価格を追加しても直営小売の価格は変わらない() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 登録.登録する(加工品(), new 単価(new 金額(1200)));

        追加.追加する(商品.商品コード(), 販路.EC, new 単価(new 金額(1500)), 今日);

        assertThat(単価(商品, 今日)).isEqualTo(1200);
        assertThat(行の数("販路別販売単価", 商品)).isEqualTo(2);
    }

    private long 単価(商品 商品, LocalDate 日) {
        return 商品一覧.店頭の商品を探す(商品.商品コード(), 日).orElseThrow().単価().金額().円();
    }

    private int 行の数(String 表, 商品 商品) {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"" + 表 + "\" WHERE \"商品コード\" = ?", Integer.class, 商品.商品コード().値());
        return 件数 == null ? 0 : 件数;
    }

    private int 履歴の数(商品 商品, String 種別) {
        Integer 件数 = jdbc.queryForObject(
                "SELECT count(*) FROM \"変更履歴データ\" WHERE \"レコードID\" LIKE ? AND \"操作種別\" = ?",
                Integer.class, 商品.商品コード().値() + "%", 種別);
        return 件数 == null ? 0 : 件数;
    }

    private static 商品の内容 加工品() {
        return new 商品の内容(
                new 商品名("価格のテスト-" + UUID.randomUUID(), "よみ"),
                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
    }
}
