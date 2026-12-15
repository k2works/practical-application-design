package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.価格の追加;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、価格を追加でき、期間の重なりは DB の制約でも断る。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresPriceTest {

    @Autowired
    private 商品の登録 登録;

    @Autowired
    private 価格の追加 追加;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("price");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void アプリケーション用の利用者が価格を追加し前の価格を閉じ履歴を残せる() {
        LocalDate 今日 = LocalDate.now(時計);
        商品 商品 = 商品を登録する();

        追加.追加する(商品.商品コード(), 販路.直営小売, new 単価(new 金額(1300)), 今日.plusDays(30));

        assertThat(jdbc.queryForObject(
                        "SELECT \"適用終了日\" FROM \"販路別販売単価\" WHERE \"商品コード\" = ? AND \"適用開始日\" = ?",
                        LocalDate.class, 商品.商品コード().値(), 今日))
                .isEqualTo(今日.plusDays(29));
        assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM \"変更履歴データ\" WHERE \"レコードID\" LIKE ? AND \"変更後データ\" ->> '販売単価' = '1300'",
                        Integer.class, 商品.商品コード().値() + "%"))
                .isEqualTo(1);
    }

    @Test
    void 期間が重なる行は直接入れても制約が断る() {
        商品 商品 = 商品を登録する();
        LocalDate 今日 = LocalDate.now(時計);

        String 商品の番号 = 商品.商品コード().値();
        LocalDate 重なる開始日 = 今日.plusDays(10);

        assertThatThrownBy(() -> 重なる行を入れる(商品の番号, 重なる開始日))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void 重なる行を入れる(String 商品の番号, LocalDate 開始日) {
        jdbc.update(
                "INSERT INTO \"販路別販売単価\" (\"商品コード\", \"販路\", \"適用開始日\", \"販売単価\", \"作成者\", \"更新者\")"
                        + " VALUES (?, CAST('直営小売' AS \"販路\"), ?, 900, 'x', 'x')",
                商品の番号, 開始日);
    }

    private 商品 商品を登録する() {
        return 登録.登録する(
                new 商品の内容(
                        new 商品名("価格の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(1200)));
    }
}
