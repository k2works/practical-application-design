package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.proposal.application.提案の依頼;
import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.application.提案への反応の追記;
import com.example.salesmanagement.proposal.application.顧客の提案履歴の照会;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の概要;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.proposal.domain.提案商品の一覧;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、提案が追記だけで残り、追記で現在の反応が変わっても履歴が残る（US-16）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresProposalTest {

    /** 競合の順序は毎回同じではないので、何度も競わせる。 */
    private static final int 追記の競わせる回数 = 30;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 提案の記録 記録;

    @Autowired
    private 提案への反応の追記 追記;

    @Autowired
    private 顧客の提案履歴の照会 履歴;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("proposal");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 追記すると現在の反応が変わり_履歴の行は残る() {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.未確認));

        追記.追記する(番号, new 反応の記録(反応.喜んだ, "また買う"), UUID.randomUUID());
        追記.追記する(番号, new 反応の記録(反応.ふつう, null), UUID.randomUUID());

        List<提案の概要> 提案 = 履歴.照会する(顧客).stream().toList();
        assertThat(提案).hasSize(1);
        assertThat(提案.get(0).現在の反応().反応()).isEqualTo(反応.ふつう);
        assertThat(提案.get(0).反応の回数()).isEqualTo(3);
        assertThat(jdbc.queryForList(
                "SELECT r.\"反応\" FROM \"提案反応データ\" r JOIN \"提案履歴データ\" h ON h.\"ID\" = r.\"提案ID\""
                        + " WHERE h.\"提案番号\" = ? ORDER BY r.\"反応連番\"", String.class, 番号.値()))
                .containsExactly("未確認", "喜んだ", "ふつう");
    }

    @Test
    void 同じ記録要求は二重に記録されない() {
        顧客番号 顧客 = 顧客を登録する();
        提案の依頼 依頼 = 依頼(顧客, 商品を登録する(), 反応.ふつう);

        提案番号 最初 = 記録.記録する(依頼);
        提案番号 再送 = 記録.記録する(依頼);

        assertThat(再送).isEqualTo(最初);
        assertThat(履歴.照会する(顧客).stream().count()).isEqualTo(1);
    }

    @Test
    void 同じ記録要求を同時に送っても_1件だけ記録され_もう一方は記録済みを返すか業務ルール違反になる()
            throws InterruptedException {
        顧客番号 顧客 = 顧客を登録する();
        提案の依頼 依頼 = 依頼(顧客, 商品を登録する(), 反応.ふつう);

        同時に実行する.業務上の失敗だけを許して成功した数(2, () -> 記録.記録する(依頼));

        assertThat(履歴.照会する(顧客).stream().count()).isEqualTo(1);
    }

    @Test
    void 同じ追記要求は二重に追記されない() {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.未確認));
        UUID 要求 = UUID.randomUUID();

        追記.追記する(番号, new 反応の記録(反応.喜んだ, null), 要求);
        追記.追記する(番号, new 反応の記録(反応.喜んだ, null), 要求);

        assertThat(反応の数(番号)).isEqualTo(2);
    }

    @Test
    void 同じ追記要求を同時に送ると_両方成功して_1件だけ追記される() throws InterruptedException {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.未確認));

        for (int 回 = 1; 回 <= 追記の競わせる回数; 回++) {
            UUID 要求 = UUID.randomUUID();

            long 成功 = 同時に実行する.成功した数(
                    2, () -> 追記.追記する(番号, new 反応の記録(反応.喜んだ, null), 要求));

            assertThat(成功).as("%d 回目", 回).isEqualTo(2);
            assertThat(反応の数(番号)).as("%d 回目", 回).isEqualTo(1 + 回);
            assertThat(追記の監査の数(番号)).as("%d 回目", 回).isEqualTo(回);
        }
    }

    @Test
    void 別々の追記要求を同時に送ると_連番が競合した方は業務ルール違反になり_成功した数だけ追記される()
            throws InterruptedException {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.未確認));

        for (int 回 = 1; 回 <= 追記の競わせる回数; 回++) {
            int 前 = 反応の数(番号);

            long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(
                    2, () -> 追記.追記する(番号, new 反応の記録(反応.喜んだ, null), UUID.randomUUID()));

            assertThat(成功).as("%d 回目", 回).isBetween(1L, 2L);
            assertThat(反応の数(番号)).as("%d 回目", 回).isEqualTo(前 + (int) 成功);
        }
    }

    @Test
    void 追記要求はデータベースの一意制約でも二重にならない() {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.未確認));
        UUID 要求 = UUID.randomUUID();
        追記.追記する(番号, new 反応の記録(反応.喜んだ, null), 要求);

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO \"提案反応データ\" (\"提案ID\", \"反応連番\", \"反応\", \"反応日時\", \"追記要求ID\","
                        + " \"作成者\", \"更新者\") SELECT \"ID\", 99, '喜んだ', CURRENT_TIMESTAMP, CAST(? AS UUID), 't', 't'"
                        + " FROM \"提案履歴データ\" WHERE \"提案番号\" = ?", 要求.toString(), 番号.値()))
                .hasMessageContaining("duplicate");
    }

    private int 追記の監査の数(提案番号 番号) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '提案反応データ'"
                        + " AND \"レコードID\" = ? AND \"備考\" = '提案への反応を追記'", Integer.class, 番号.値()));
    }

    private int 反応の数(提案番号 番号) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"提案反応データ\" r JOIN \"提案履歴データ\" h ON h.\"ID\" = r.\"提案ID\""
                        + " WHERE h.\"提案番号\" = ?", Integer.class, 番号.値()));
    }

    @Test
    void 提案と反応の連番はデータベースの一意制約でも二重にならない() {
        顧客番号 顧客 = 顧客を登録する();
        提案番号 番号 = 記録.記録する(依頼(顧客, 商品を登録する(), 反応.ふつう));

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO \"提案反応データ\" (\"提案ID\", \"反応連番\", \"反応\", \"反応日時\", \"作成者\", \"更新者\")"
                        + " SELECT \"ID\", 1, '喜んだ', CURRENT_TIMESTAMP, 't', 't' FROM \"提案履歴データ\""
                        + " WHERE \"提案番号\" = ?", 番号.値()))
                .hasMessageContaining("duplicate");
    }

    private 提案の依頼 依頼(顧客番号 顧客, String 商品, 反応 最初) {
        return new 提案の依頼(
                UUID.randomUUID(), 顧客,
                new 提案の内容(new 提案商品の一覧(List.of(new 商品コード(商品))), "焼く", null),
                new 反応の記録(最初, null));
    }

    private 顧客番号 顧客を登録する() {
        return 顧客登録.登録する(
                new 顧客名("提案 PG"), new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8))))
                .顧客番号();
    }

    private String 商品を登録する() {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("提案の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード().値();
    }
}
