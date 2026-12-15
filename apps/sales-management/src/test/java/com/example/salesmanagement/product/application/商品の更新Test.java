package com.example.salesmanagement.product.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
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

/** 商品の更新と販売終了は、保存され、変更履歴と監査ログに残る（US-03）。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品の更新Test {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 商品の更新 更新;

    @Autowired
    private 商品の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 更新した名称と規格と原価と温度帯が保存される() {
        商品 登録した = 登録.登録する(加工品(), new 単価(new 金額(1200)));
        String 新しい名称 = "更新後の名称-" + UUID.randomUUID();

        更新.更新する(登録した.商品コード(), new 商品名(新しい名称, "こうしん"), new 規格と原価("300g", new 金額(700)), 温度帯.冷凍);

        商品 読み直し = 照会.商品コードで探す(登録した.商品コード()).orElseThrow();
        assertThat(読み直し.内容().名称().名称()).isEqualTo(新しい名称);
        assertThat(読み直し.内容().規格と原価().規格()).isEqualTo("300g");
        assertThat(読み直し.内容().規格と原価().原価()).isEqualTo(new 金額(700));
        assertThat(読み直し.内容().扱い().温度帯()).isEqualTo(温度帯.冷凍);
        assertThat(読み直し.内容().扱い().区分()).isEqualTo(商品区分.加工品);
    }

    @Test
    void 更新は変更履歴と監査ログに残る() {
        商品 登録した = 登録.登録する(加工品(), new 単価(new 金額(1200)));

        更新.更新する(登録した.商品コード(), new 商品名("履歴の確認-" + UUID.randomUUID(), "よみ"), 規格と原価.なし(), 温度帯.冷蔵);

        assertThat(件数("SELECT count(*) FROM \"変更履歴データ\" WHERE \"レコードID\" = '" + 登録した.商品コード().値()
                + "' AND \"操作種別\" = 'UPDATE' AND \"テーブル名\" = '商品マスタ'")).isEqualTo(1);
        assertThat(件数("SELECT count(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = '" + 登録した.商品コード().値()
                + "' AND CAST(\"操作\" AS VARCHAR) = '更新'")).isEqualTo(1);
    }

    @Test
    void 販売終了日の翌日から店頭の検索に出ない() {
        LocalDate 今日 = LocalDate.now(時計);
        String 名称 = "終了の確認-" + UUID.randomUUID();
        商品 登録した = 登録.登録する(加工品(名称), new 単価(new 金額(1200)));

        更新.販売終了にする(登録した.商品コード(), 今日.plusDays(3));

        assertThat(照会.店頭で販売できる商品を探す(名称, 今日.plusDays(3))).hasSize(1);
        assertThat(照会.店頭で販売できる商品を探す(名称, 今日.plusDays(4))).isEmpty();
        assertThat(照会.商品コードで探す(登録した.商品コード())).isPresent();
    }

    @Test
    void 過去の日付の販売終了は断り何も保存しない() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 登録した = 登録.登録する(加工品(), new 単価(new 金額(1200)));
        商品コード 対象 = 登録した.商品コード();
        LocalDate 昨日 = 今日.minusDays(1);

        assertThatThrownBy(() -> 更新.販売終了にする(対象, 昨日))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("過去");

        assertThat(照会.商品コードで探す(対象).orElseThrow().販売終了日()).isNull();
    }

    @Test
    void 存在しない商品は更新できない() {
        商品コード なし = new 商品コード("PD999999");
        LocalDate 今日 = LocalDate.now(時計);

        assertThatThrownBy(() -> 更新.販売終了にする(なし, 今日)).isInstanceOf(業務ルール違反.class);
    }

    private int 件数(String sql) {
        Integer 件数 = jdbc.queryForObject(sql, Integer.class);
        return 件数 == null ? 0 : 件数;
    }

    private static 商品の内容 加工品() {
        return 加工品("更新のテスト-" + UUID.randomUUID());
    }

    private static 商品の内容 加工品(String 名称) {
        return new 商品の内容(
                new 商品名(名称, "よみ"),
                new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
    }
}
