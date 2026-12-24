package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.ギフトセットの内容;
import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の見込み;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.引当の状態;
import com.example.salesmanagement.stock.domain.引当番号;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.在庫の動き;
import com.example.salesmanagement.stock.domain.在庫の残数;
import com.example.salesmanagement.stock.domain.移動区分;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、引当・出庫・取消の窓口を通して確かめる（US-32）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockAllocationFlowTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final 呼び出し元 元 = new 呼び出し元("出庫指示", "SHIP-1");
    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private ギフトセットの登録 ギフト登録;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockallocflow");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US32_2a_8b_引当は確定し_監査ログに残り_備考に個人情報は入らない() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F1", 10, 3);

        引当 結果 = 引当記録.引き当てる(new 引当の依頼(商品, 4, 元));

        assertThat(結果.状態()).isEqualTo(引当の状態.引当済み);
        String 備考 = jdbc.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '引当データ' AND \"レコードID\" = ?",
                String.class, 結果.番号().値());
        assertThat(備考).contains("引当").contains("4").doesNotContain("SHIP");
    }

    @Test
    void US32_4a_見込みは不足数量を返し_確定しない() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F2", 3, 3);

        引当の見込み 見込み = 引当記録.見込む(商品, 8);

        assertThat(見込み.確定できる()).isFalse();
        assertThat(見込み.不足数量()).isEqualTo(5);
        引当の依頼 大きすぎる依頼 = new 引当の依頼(商品, 8, 元);
        assertThatThrownBy(() -> 引当記録.引き当てる(大きすぎる依頼))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("不足は 5");
        assertThat(引当一覧.候補を探す(商品).候補()).singleElement().satisfies(c -> assertThat(c.残数().値()).isEqualTo(3));
    }

    @Test
    void US32_6a_ギフトセットは構成ごとに引き当て_1つでも不足なら全体を確定しない() {
        商品コード 中身A = 商品を登録する(商品区分.加工品);
        商品コード 中身B = 商品を登録する(商品区分.加工品);
        入荷する(中身A, "LOT-GA", 20, 5);
        入荷する(中身B, "LOT-GB", 5, 5);
        商品コード ギフト = ギフトを登録する(new 構成明細(中身A, 2), new 構成明細(中身B, 3));

        List<引当> 引当 = 引当記録.ギフトセットを引き当てる(ギフト, 1, 元).引当();
        assertThat(引当).hasSize(2);
        assertThat(引当一覧.候補を探す(中身A).候補().get(0).残数().値()).isEqualTo(18);
        assertThat(引当一覧.候補を探す(中身B).候補().get(0).残数().値()).isEqualTo(2);

        assertThatThrownBy(() -> 引当記録.ギフトセットを引き当てる(ギフト, 1, 元))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("不足");
        assertThat(引当一覧.候補を探す(中身A).候補().get(0).残数().値()).isEqualTo(18);
    }

    @Test
    void US32_3a_5a_5b_出庫と取消_出庫済は取り消せない() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F3", 10, 3);
        引当 出す = 引当記録.引き当てる(new 引当の依頼(商品, 4, 元));
        引当 戻す = 引当記録.引き当てる(new 引当の依頼(商品, 2, 元));

        assertThat(引当記録.出庫する(出す.番号()).状態()).isEqualTo(引当の状態.出庫済);
        assertThat(引当記録.取り消す(戻す.番号()).状態()).isEqualTo(引当の状態.取消);

        引当番号 出した番号 = 出す.番号();
        assertThatThrownBy(() -> 引当記録.取り消す(出した番号))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("出庫済");
        assertThat(引当一覧.候補を探す(商品).候補().get(0).残数().値()).isEqualTo(6);
    }

    @Test
    void US32_8c_存在しない商品_引当番号_在庫を管理しない商品は断る() {
        商品コード 総菜 = 商品を登録する(商品区分.総菜);

        引当の依頼 無い商品 = new 引当の依頼(new 商品コード("NO-SUCH"), 1, 元);
        引当の依頼 総菜の依頼 = new 引当の依頼(総菜, 1, 元);
        引当番号 無い番号 = new 引当番号("ALLOC-NONE");
        assertThatThrownBy(() -> 引当記録.引き当てる(無い商品))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("商品");
        assertThatThrownBy(() -> 引当記録.引き当てる(総菜の依頼))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("在庫を管理");
        assertThatThrownBy(() -> 引当記録.出庫する(無い番号))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("引当");
        assertThatThrownBy(() -> 引当記録.取り消す(無い番号))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("引当");
    }

    @Test
    void US32_6a_引当を求めると_ギフトセットは構成ごと_単品は1つの引当になる() {
        商品コード 中身 = 商品を登録する(商品区分.加工品);
        商品コード 単品 = 商品を登録する(商品区分.食肉);
        入荷する(中身, "LOT-RQ1", 20, 5);
        入荷する(単品, "LOT-RQ2", 20, 5);
        商品コード ギフト = ギフトを登録する(new 構成明細(中身, 2));

        assertThat(引当記録.引当を求める(new 引当の依頼(ギフト, 3, 元)).引当()).singleElement()
                .satisfies(一つ -> assertThat(一つ.明細().合計()).isEqualTo(6));
        assertThat(引当記録.引当を求める(new 引当の依頼(単品, 4, 元)).引当()).singleElement()
                .satisfies(一つ -> assertThat(一つ.商品コード()).isEqualTo(単品));
        assertThat(引当記録.見込みを作る(ギフト, 20).見込み()).singleElement()
                .satisfies(一つ -> assertThat(一つ.不足数量()).isEqualTo(40 - 14));
    }

    @Test
    void 同じ再送防止の識別子の引当は_二重に届いても1件で_先の結果を返す() {
        商品コード 単品 = 商品を登録する(商品区分.食肉);
        入荷する(単品, "LOT-RQ3", 20, 5);
        引当の依頼 依頼 = new 引当の依頼(単品, 4, 元, 再送防止の識別子.新しく作る());

        var 一回目 = 引当記録.引当を求める(依頼);
        var 二回目 = 引当記録.引当を求める(依頼);

        assertThat(二回目.引当()).extracting(一つ -> 一つ.番号().値())
                .containsExactlyElementsOf(一回目.引当().stream().map(一つ -> 一つ.番号().値()).toList());
        assertThat(引当一覧.候補を探す(単品).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(16));
        assertThat(引当記録.引当を求める(new 引当の依頼(単品, 4, 元, 再送防止の識別子.新しく作る())).引当())
                .as("別の識別子は、新しい引当").hasSize(1);
        assertThat(引当一覧.候補を探す(単品).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(12));
    }

    @Test
    void 同じ再送防止の識別子のギフトセットの引当は_二重に届いても構成ごとに1件ずつ() {
        商品コード 中身 = 商品を登録する(商品区分.加工品);
        入荷する(中身, "LOT-RQ4", 30, 5);
        商品コード ギフト = ギフトを登録する(new 構成明細(中身, 2));
        引当の依頼 依頼 = new 引当の依頼(ギフト, 3, 元, 再送防止の識別子.新しく作る());

        var 一回目 = 引当記録.引当を求める(依頼);
        var 二回目 = 引当記録.引当を求める(依頼);

        assertThat(二回目.引当()).extracting(一つ -> 一つ.番号().値())
                .containsExactlyElementsOf(一回目.引当().stream().map(一つ -> 一つ.番号().値()).toList());
        assertThat(引当一覧.候補を探す(中身).候補()).singleElement()
                .satisfies(候補 -> assertThat(候補.残数().値()).isEqualTo(24));
    }

    @Test
    void US32_数量が0や負なら断る() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F4", 5, 3);

        引当の依頼 数量0の依頼 = new 引当の依頼(商品, 0, 元);
        assertThatThrownBy(() -> 引当記録.引き当てる(数量0の依頼)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 引当記録.見込む(商品, -1)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void US32_7_出庫のあとに古い引当で取消を記録しても_同じ引当に両方は残らない() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F5", 10, 3);
        引当 確定 = 引当記録.引き当てる(new 引当の依頼(商品, 4, 元));
        引当 古い = 引当一覧.探す(確定.番号()).orElseThrow();

        引当記録.出庫する(確定.番号());

        LocalDateTime 日時 = LocalDateTime.now();
        assertThatThrownBy(() -> 引当一覧.取消を記録する(古い, 日時))
                .isInstanceOf(同時の更新.class);
        assertThat(引当一覧.探す(確定.番号()).orElseThrow().状態()).isEqualTo(引当の状態.出庫済);
        assertThat(引当一覧.候補を探す(商品).候補().get(0).残数().値()).isEqualTo(6);
    }

    @Test
    void US32_8b_出庫と取消も監査ログに残る() {
        商品コード 商品 = 商品を登録する(商品区分.食肉);
        入荷する(商品, "LOT-F6", 10, 3);
        引当 出す = 引当記録.引き当てる(new 引当の依頼(商品, 4, 元));
        引当 戻す = 引当記録.引き当てる(new 引当の依頼(商品, 2, 元));

        引当記録.出庫する(出す.番号());
        引当記録.取り消す(戻す.番号());

        assertThat(監査の備考(出す.番号())).contains("出庫: 4");
        assertThat(監査の備考(戻す.番号())).contains("引当の取消: 2");
    }

    @Test
    void 残数の式は_SQL_とドメインで_全ての移動区分について一致する() {
        for (移動区分 区分 : 移動区分.values()) {
            商品コード 商品 = 商品を登録する(商品区分.食肉);
            入荷する(商品, "LOT-EQ-" + 区分.ordinal(), 10, 3);
            jdbc.update("INSERT INTO \"入出庫履歴データ\" (\"在庫ロットID\", \"移動区分\", \"移動数量\", \"移動日時\", \"伝票番号\", "
                    + "\"ロット内連番\", \"作成者\", \"更新者\") SELECT \"ID\", ?, 3, ?, 'EQ', 2, 't', 't' "
                    + "FROM \"在庫ロット\" WHERE \"商品コード\" = ?", 区分.name(), LocalDateTime.now(), 商品.値());

            int sqlの残数 = 引当一覧.候補を探す(商品).候補().get(0).残数().値();

            assertThat(sqlの残数).as(区分.name())
                    .isEqualTo(在庫の残数.導く(List.of(new 在庫の動き(移動区分.入荷入庫, 10), new 在庫の動き(区分, 3))).値());
        }
    }

    private String 監査の備考(引当番号 番号) {
        return jdbc.queryForObject(
                "SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = '引当データ' AND \"レコードID\" = ? "
                        + "ORDER BY \"ID\" DESC LIMIT 1", String.class, 番号.値());
    }

    private 商品コード ギフトを登録する(構成明細... 構成) {
        return ギフト登録.登録する(new ギフトセットの内容(
                new 商品名("セット-" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(構成)))).商品コード();
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, "FACTORY-COLD"));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '引当テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private 商品コード 商品を登録する(商品区分 区分) {
        温度帯 温度 = 区分 == 商品区分.総菜 ? 温度帯.常温 : 温度帯.冷蔵;
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("引当フロー-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(区分, 販売単位.個数売り, 温度), 税),
                new 単価(new 金額(800))).商品コード();
    }
}
