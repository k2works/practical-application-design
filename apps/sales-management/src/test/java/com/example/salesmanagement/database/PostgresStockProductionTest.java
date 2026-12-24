package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.完成入庫の入力;
import com.example.salesmanagement.stock.application.完成入庫の記録;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.domain.原料の使用;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、補充入庫（完成入庫）を確かめる（US-31）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockProductionTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private 完成入庫の記録 完成入庫記録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockproduction");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US31_9a_9c_製品ロットが引当可で作られ_原料は先入先出で製造使用として残る() {
        商品コード 原料 = 商品を登録する(商品区分.食肉);
        商品コード 製品 = 商品を登録する(商品区分.加工品);
        入荷する(原料, "LOT-RAW-1", 10, 3);
        入荷する(原料, "LOT-RAW-2", 10, 9);

        var 結果 = 完成入庫記録.記録する(入力(製品, 12, "LOT-P1", new 原料の使用(原料, 14)));

        assertThat(引当一覧.候補を探す(製品).候補()).singleElement().satisfies(候補 -> {
            assertThat(候補.ロット().値()).isEqualTo("LOT-P1");
            assertThat(候補.残数().値()).isEqualTo(12);
        });
        assertThat(引当一覧.候補を探す(原料).候補()).singleElement().satisfies(候補 -> {
            assertThat(候補.ロット().値()).isEqualTo("LOT-RAW-2");
            assertThat(候補.残数().値()).isEqualTo(6);
        });
        assertThat(履歴(原料, "製造使用")).containsExactly(
                Map.of("ロット番号", "LOT-RAW-1", "移動数量", 10), Map.of("ロット番号", "LOT-RAW-2", "移動数量", 4));
        assertThat(jdbc.queryForObject("SELECT \"伝票番号\" FROM \"入出庫履歴データ\" WHERE \"移動区分\" = '製造使用' "
                + "AND \"移動数量\" = 4", String.class)).isEqualTo(結果.番号().値());
        Map<String, Object> ロット = jdbc.queryForMap("SELECT \"在庫区分\", \"由来の伝票種別\", \"由来の伝票番号\" "
                + "FROM \"在庫ロット\" WHERE \"商品コード\" = ? AND \"ロット番号\" = 'LOT-P1'", 製品.値());
        assertThat(ロット).containsEntry("在庫区分", "製品").containsEntry("由来の伝票種別", "完成入庫")
                .containsEntry("由来の伝票番号", 結果.番号().値());
        assertThat(履歴(製品, "製造入庫")).singleElement().satisfies(行 -> assertThat(行).containsEntry("移動数量", 12));
    }

    @Test
    void US31_9b_使う原料が無くても_製造指示なしで記録できる() {
        商品コード 製品 = 商品を登録する(商品区分.加工品);

        完成入庫記録.記録する(入力(製品, 5, "LOT-P2"));

        assertThat(引当一覧.候補を探す(製品).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(5));
    }

    @Test
    void US31_9d_原料が足りないときは_何も記録しない() {
        商品コード 原料 = 商品を登録する(商品区分.食肉);
        商品コード 製品 = 商品を登録する(商品区分.加工品);
        入荷する(原料, "LOT-RAW-3", 5, 3);

        完成入庫の入力 足りない入力 = 入力(製品, 2, "LOT-P3", new 原料の使用(原料, 9));
        assertThatThrownBy(() -> 完成入庫記録.記録する(足りない入力))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("不足は 4");

        assertThat(引当一覧.候補を探す(製品).候補()).isEmpty();
        assertThat(引当一覧.候補を探す(原料).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(5));
    }

    @Test
    void US31_9e_同じ商品の同じロット番号は断り_使った原料も巻き戻す() {
        商品コード 原料 = 商品を登録する(商品区分.食肉);
        商品コード 製品 = 商品を登録する(商品区分.加工品);
        入荷する(原料, "LOT-RAW-4", 20, 3);
        完成入庫記録.記録する(入力(製品, 1, "LOT-P4", new 原料の使用(原料, 3)));

        完成入庫の入力 重複の入力 = 入力(製品, 1, "LOT-P4", new 原料の使用(原料, 3));
        assertThatThrownBy(() -> 完成入庫記録.記録する(重複の入力))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("同じロット番号");

        assertThat(引当一覧.候補を探す(原料).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(17));
    }

    @Test
    void US31_9f_在庫を管理しない商品_保管場所_ロット番号の自動採番_監査() {
        商品コード 総菜 = 商品を登録する(商品区分.総菜);
        商品コード 製品 = 商品を登録する(商品区分.加工品);

        完成入庫の入力 総菜の入力 = 入力(総菜, 1, "LOT-P5");
        assertThatThrownBy(() -> 完成入庫記録.記録する(総菜の入力))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("在庫を管理");
        完成入庫の入力 場所違いの入力 = new 完成入庫の入力(製品, 1, 今日, "", "NO-SUCH", 原料なし(), 再送防止の識別子.なし());
        assertThatThrownBy(() -> 完成入庫記録.記録する(場所違いの入力))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("保管場所");
        var 結果 = 完成入庫記録.記録する(new 完成入庫の入力(製品, 1, 今日, "", "FACTORY-COLD", 原料なし(), 再送防止の識別子.なし()));

        assertThat(結果.ロット().値()).startsWith("LOT-");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"テーブル名\" = '完成入庫データ' "
                + "AND \"レコードID\" = ?", Integer.class, 結果.番号().値())).isEqualTo(1);
    }

    @Test
    void 在庫ロットの入荷IDは無くなり_由来の伝票が代わりに残る() {
        assertThat(jdbc.queryForList("SELECT column_name FROM information_schema.columns "
                + "WHERE table_name = '在庫ロット'", String.class))
                .contains("由来の伝票種別", "由来の伝票番号").doesNotContain("入荷ID");
    }

    @Test
    void US31_同じ原料を使う補充入庫が同時に2件来ても_原料の残数は0未満にならず_足りない側は断られる() throws Exception {
        商品コード 原料 = 商品を登録する(商品区分.食肉);
        商品コード 製品 = 商品を登録する(商品区分.加工品);
        入荷する(原料, "LOT-RAW-C", 10, 3);
        完成入庫の入力 一つ目 = 入力(製品, 1, "LOT-PC-1", new 原料の使用(原料, 8));
        完成入庫の入力 二つ目 = 入力(製品, 1, "LOT-PC-2", new 原料の使用(原料, 8));
        var 認証 = SecurityContextHolder.getContext();

        CompletableFuture<Boolean> 一 = CompletableFuture.supplyAsync(() -> 成功したか(認証, 一つ目));
        CompletableFuture<Boolean> 二 = CompletableFuture.supplyAsync(() -> 成功したか(認証, 二つ目));

        assertThat(List.of(一.get(30, TimeUnit.SECONDS), 二.get(30, TimeUnit.SECONDS)))
                .as("原料は 1 件分しか無いので、成功は 1 件だけ").containsExactlyInAnyOrder(true, false);
        assertThat(引当一覧.候補を探す(原料).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(2));
        assertThat(引当一覧.候補を探す(製品).候補()).hasSize(1);
    }

    @Test
    void 同じ再送防止の識別子の補充入庫は_二重に届いても1回分だけ記録し_先の結果を返す() {
        商品コード 原料 = 商品を登録する(商品区分.食肉);
        商品コード 製品 = 商品を登録する(商品区分.加工品);
        入荷する(原料, "LOT-RAW-D", 20, 3);
        完成入庫の入力 元の入力 = 入力(製品, 2, "LOT-PD", new 原料の使用(原料, 5));
        完成入庫の入力 入力 = new 完成入庫の入力(
                元の入力.商品コード(), 元の入力.数量(), 元の入力.期限(), 元の入力.ロット番号(), 元の入力.保管場所コード(),
                元の入力.原料(), 再送防止の識別子.新しく作る());

        var 一回目 = 完成入庫記録.記録する(入力);
        var 二回目 = 完成入庫記録.記録する(入力);

        assertThat(二回目.番号()).isEqualTo(一回目.番号());
        assertThat(二回目.ロット().値()).isEqualTo("LOT-PD");
        assertThat(二回目.使った原料()).isEqualTo(一回目.使った原料());
        assertThat(引当一覧.候補を探す(原料).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(15));
        assertThat(引当一覧.候補を探す(製品).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(2));
    }

    private boolean 成功したか(SecurityContext 認証, 完成入庫の入力 入力) {
        SecurityContextHolder.setContext(認証);
        try {
            完成入庫記録.記録する(入力);
            return true;
        } catch (業務ルール違反 _) {
            return false;
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static 原料の使用の一覧 原料なし() {
        return new 原料の使用の一覧(List.of());
    }

    private List<Map<String, Object>> 履歴(商品コード 商品, String 区分) {
        return jdbc.queryForList("SELECT l.\"ロット番号\" AS \"ロット番号\", h.\"移動数量\" AS \"移動数量\" "
                + "FROM \"入出庫履歴データ\" h JOIN \"在庫ロット\" l ON l.\"ID\" = h.\"在庫ロットID\" "
                + "WHERE l.\"商品コード\" = ? AND h.\"移動区分\" = ? ORDER BY h.\"履歴ID\"", 商品.値(), 区分);
    }

    private 完成入庫の入力 入力(商品コード 製品, int 数量, String ロット, 原料の使用... 原料) {
        return new 完成入庫の入力(製品, 数量, 今日.plusDays(30), ロット, "FACTORY-COLD", new 原料の使用の一覧(List.of(原料)),
                再送防止の識別子.なし());
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '補充入庫テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private 商品コード 商品を登録する(商品区分 区分) {
        温度帯 温度 = 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵;
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("補充入庫-" + UUID.randomUUID(), "よみ"), new 取扱区分(区分, 販売単位.個数売り, 温度), 税),
                new 単価(new 金額(800))).商品コード();
    }
}
