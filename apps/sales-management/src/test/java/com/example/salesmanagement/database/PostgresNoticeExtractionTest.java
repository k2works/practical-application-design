package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.案内可否の変更;
import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.案内可否;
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
import com.example.salesmanagement.retail.application.店頭販売の確定;
import com.example.salesmanagement.retail.application.店頭販売の取消;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.取消の理由;
import com.example.salesmanagement.retail.domain.記録した販売;
import com.example.salesmanagement.retail.domain.販売の取消;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.最終購入日の範囲;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.購買の実績;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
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

/**
 * 本番と同じ PostgreSQL で、案内の抽出の窓口 2 つの SQL が動く（US-17、ADR-017）。
 * 購買の条件（商品分類・最終購入日・ギフト・来店回数）と、案内可の絞り込み。取り消した販売は数えない。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("staff")
class PostgresNoticeExtractionTest {

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 案内可否の変更 案内可否変更;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private 店頭販売の確定 確定;

    @Autowired
    private 店頭販売の取消 取消;

    @Autowired
    private 購買の条件に合う顧客の照会 購買の照会;

    @Autowired
    private 案内可の顧客の照会 案内可の照会;

    @Autowired
    private 分類の商品の照会 商品の窓口;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("notice");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 商品分類で絞り_下位の分類の商品も含む() {
        顧客番号 食肉 = 顧客を登録する("食肉");
        顧客番号 牛肉 = 顧客を登録する("牛肉");
        顧客番号 加工品 = 顧客を登録する("加工品");
        販売を記録する(食肉, 分類の商品("MEAT"), LocalDate.now());
        販売を記録する(牛肉, 分類の商品("BEEF"), LocalDate.now());
        販売を記録する(加工品, 分類の商品("PROC"), LocalDate.now());

        List<顧客番号> 食肉の条件 = 合う顧客(条件("MEAT", 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.なし()));
        List<顧客番号> 加工品の条件 = 合う顧客(条件("PROC", 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.なし()));

        assertThat(食肉の条件).contains(食肉, 牛肉).doesNotContain(加工品);
        assertThat(加工品の条件).contains(加工品).doesNotContain(食肉, 牛肉);
    }

    @Test
    void ギフトセットを買った実績の有無で絞る() {
        顧客番号 ギフトあり = 顧客を登録する("ギフトあり");
        顧客番号 ギフトなし = 顧客を登録する("ギフトなし");
        販売を記録する(ギフトあり, 分類の商品("GIFT"), LocalDate.now());
        販売を記録する(ギフトなし, 分類の商品("MEAT"), LocalDate.now());

        List<顧客番号> あり = 合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.あり, 来店回数の範囲.なし()));
        List<顧客番号> なし = 合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.なし, 来店回数の範囲.なし()));

        assertThat(あり).contains(ギフトあり).doesNotContain(ギフトなし);
        assertThat(なし).contains(ギフトなし).doesNotContain(ギフトあり);
    }

    @Test
    void 来店回数は購買のある日の数で数え_同じ日の複数の販売は1回() {
        顧客番号 三回 = 顧客を登録する("三回");
        顧客番号 同日二件 = 顧客を登録する("同日二件");
        String 商品 = 分類の商品("MEAT");
        販売を記録する(三回, 商品, LocalDate.now());
        販売を記録する(三回, 商品, LocalDate.now().minusDays(1));
        販売を記録する(三回, 商品, LocalDate.now().minusDays(2));
        販売を記録する(同日二件, 商品, LocalDate.now());
        販売を記録する(同日二件, 商品, LocalDate.now());

        List<顧客番号> 二回以上 = 合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.of(2, null)));
        List<顧客番号> 一回以下 = 合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.of(null, 1)));

        assertThat(二回以上).contains(三回).doesNotContain(同日二件);
        assertThat(一回以下).contains(同日二件).doesNotContain(三回);
    }

    @Test
    void 購買の実績は_取り消していない販売の最後の日と来店の日の数を返す() {
        顧客番号 顧客 = 顧客を登録する("実績");
        String 商品 = 分類の商品("MEAT");
        LocalDate 今日 = LocalDate.now();
        販売を記録する(顧客, 商品, 今日.minusDays(40));
        販売を記録する(顧客, 商品, 今日.minusDays(10));
        販売を記録する(顧客, 商品, 今日.minusDays(10));
        記録した販売 最近の取消 = 確定する(商品, 顧客);
        取消.取り消す(最近の取消.番号().値(), new 販売の取消(取消の理由.入力の誤り, null));

        購買の実績 実績 = 購買の照会.照会する(条件("MEAT", 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.なし()))
                .実績().stream().filter(行 -> 行.顧客番号().equals(顧客)).findFirst().orElseThrow();

        // 取り消した今日の販売は数えない。同じ日の 2 件は 1 回
        assertThat(実績.最終購入日()).isEqualTo(今日.minusDays(10));
        assertThat(実績.来店回数()).isEqualTo(2);
    }

    @Test
    void 来店回数の最小と最大が同じなら_その回数だけに合う() {
        顧客番号 二回 = 顧客を登録する("二回");
        顧客番号 三回 = 顧客を登録する("三回ちょうど");
        String 商品 = 分類の商品("MEAT");
        販売を記録する(二回, 商品, LocalDate.now());
        販売を記録する(二回, 商品, LocalDate.now().minusDays(1));
        販売を記録する(三回, 商品, LocalDate.now());
        販売を記録する(三回, 商品, LocalDate.now().minusDays(1));
        販売を記録する(三回, 商品, LocalDate.now().minusDays(2));

        List<顧客番号> ちょうど三回 = 合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.of(3, 3)));

        assertThat(ちょうど三回).contains(三回).doesNotContain(二回);
    }

    @Test
    void 取り消したギフトだけの顧客は_ギフトなしに合い_ありには合わない() {
        顧客番号 取消のギフトだけ = 顧客を登録する("取消のギフトだけ");
        String 商品 = 分類の商品("MEAT");
        記録した販売 販売 = 確定する(商品, 取消のギフトだけ);
        取消.取り消す(販売.番号().値(), new 販売の取消(取消の理由.客の都合, null));
        // ギフトセットは計量売りで確定できないので、取消のあとで分類を付け替える
        jdbc.update("UPDATE \"商品マスタ\" SET \"商品分類コード\" = 'GIFT' WHERE \"商品コード\" = ?", 商品);
        販売を記録する(取消のギフトだけ, 分類の商品("MEAT"), LocalDate.now());

        assertThat(合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.なし, 来店回数の範囲.なし())))
                .contains(取消のギフトだけ);
        assertThat(合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.あり, 来店回数の範囲.なし())))
                .doesNotContain(取消のギフトだけ);
    }

    @Test
    void 最終購入日の範囲は境界の日を含む() {
        顧客番号 最近 = 顧客を登録する("最近");
        顧客番号 九十日前 = 顧客を登録する("九十日前");
        顧客番号 百日前 = 顧客を登録する("百日前");
        String 商品 = 分類の商品("MEAT");
        LocalDate 今日 = LocalDate.now();
        販売を記録する(最近, 商品, 今日.minusDays(3));
        販売を記録する(九十日前, 商品, 今日.minusDays(90));
        販売を記録する(百日前, 商品, 今日.minusDays(100));

        List<顧客番号> 以上前 = 合う顧客(条件(null, new 最終購入日の範囲(null, 今日.minusDays(90)), ギフト実績の指定.問わない,
                来店回数の範囲.なし()));
        List<顧客番号> 以内 = 合う顧客(条件(null, new 最終購入日の範囲(今日.minusDays(90), null), ギフト実績の指定.問わない,
                来店回数の範囲.なし()));

        assertThat(以上前).contains(九十日前, 百日前).doesNotContain(最近);
        assertThat(以内).contains(最近, 九十日前).doesNotContain(百日前);
    }

    @Test
    void 最終購入日は取り消していない販売の最後の日で決める() {
        顧客番号 古いが最近取消 = 顧客を登録する("取消で古い");
        String 商品 = 分類の商品("MEAT");
        販売を記録する(古いが最近取消, 商品, LocalDate.now().minusDays(100));
        記録した販売 最近 = 確定する(商品, 古いが最近取消);
        取消.取り消す(最近.番号().値(), new 販売の取消(取消の理由.入力の誤り, null));

        List<顧客番号> 以上前 = 合う顧客(条件(null, new 最終購入日の範囲(null, LocalDate.now().minusDays(90)),
                ギフト実績の指定.問わない, 来店回数の範囲.なし()));

        assertThat(以上前).contains(古いが最近取消);
    }

    @Test
    void 取り消した販売は購入にも来店にも数えない() {
        顧客番号 取消だけ = 顧客を登録する("取消だけ");
        String 商品 = 分類の商品("MEAT");
        記録した販売 販売 = 確定する(商品, 取消だけ);
        取消.取り消す(販売.番号().値(), new 販売の取消(取消の理由.客の都合, null));

        assertThat(合う顧客(条件("MEAT", 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.なし())))
                .doesNotContain(取消だけ);
        // ギフトセットは計量売りで確定できないので、取消のあとで分類を付け替えて確かめる
        jdbc.update("UPDATE \"商品マスタ\" SET \"商品分類コード\" = 'GIFT' WHERE \"商品コード\" = ?", 商品);
        assertThat(合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.あり, 来店回数の範囲.なし())))
                .doesNotContain(取消だけ);
        assertThat(合う顧客(条件(null, 最終購入日の範囲.なし(), ギフト実績の指定.問わない, 来店回数の範囲.of(1, null))))
                .doesNotContain(取消だけ);
    }

    @Test
    void 複数の条件はすべてに合う顧客だけを返す() {
        顧客番号 すべて合う = 顧客を登録する("すべて合う");
        顧客番号 ギフトだけ合わない = 顧客を登録する("ギフトだけ合わない");
        販売を記録する(すべて合う, 分類の商品("MEAT"), LocalDate.now().minusDays(100));
        販売を記録する(すべて合う, 分類の商品("GIFT"), LocalDate.now().minusDays(95));
        販売を記録する(ギフトだけ合わない, 分類の商品("MEAT"), LocalDate.now().minusDays(100));

        List<顧客番号> 結果 = 合う顧客(条件("MEAT", new 最終購入日の範囲(null, LocalDate.now().minusDays(90)),
                ギフト実績の指定.あり, 来店回数の範囲.of(1, null)));

        assertThat(結果).contains(すべて合う).doesNotContain(ギフトだけ合わない);
    }

    @Test
    void 案内可の顧客だけに絞り_氏名を返す() {
        顧客番号 可 = 顧客を登録する("案内可の人");
        顧客番号 不可 = 顧客を登録する("案内不可の人");
        案内可否変更.変える(可, 案内可否.可);
        顧客番号 存在しない = new 顧客番号("CST999998");

        List<案内可の顧客> 結果 = 案内可の照会.絞る(List.of(可, 不可, 存在しない)).顧客();

        assertThat(結果).hasSize(1);
        assertThat(結果.getFirst().顧客番号()).isEqualTo(可);
        assertThat(結果.getFirst().氏名()).isEqualTo("案内可の人 PG");
        assertThat(案内可の照会.絞る(List.of()).件数()).isZero();
    }

    private List<顧客番号> 合う顧客(購買の条件 条件) {
        return 購買の照会.照会する(条件).番号().番号();
    }

    /** 分類は、案内の抽出（proposal）と同じように、商品の窓口で商品の一覧に展開してから渡す。 */
    private 購買の条件 条件(String 分類, 最終購入日の範囲 日, ギフト実績の指定 ギフト, 来店回数の範囲 来店) {
        商品コードの一覧 買った = 分類 == null ? null : 商品の窓口.商品(分類);
        商品コードの一覧 ギフトの商品 = ギフト == ギフト実績の指定.問わない ? new 商品コードの一覧(List.of()) : 商品の窓口.商品("GIFT");
        return new 購買の条件(買った, 日, ギフト, ギフトの商品, 来店);
    }

    private 顧客番号 顧客を登録する(String 氏名) {
        return 顧客登録.登録する(new 顧客名(氏名 + " PG"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
    }

    /** 食肉の商品を登録し、分類コードを指定したものに変える（下位の分類・ギフトを作るため）。 */
    private String 分類の商品(String 分類コード) {
        String コード = 商品登録.登録する(
                new 商品の内容(
                        new 商品名("案内の PG テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(899))).商品コード().値();
        jdbc.update("UPDATE \"商品マスタ\" SET \"商品分類コード\" = ? WHERE \"商品コード\" = ?", 分類コード, コード);
        return コード;
    }

    private 記録した販売 確定する(String 商品コード, 顧客番号 顧客) {
        下書き 内容 = new 下書き(List.of(new 下書きの行(new 商品コード(商品コード), 100)));
        return 確定.確定する(UUID.randomUUID(), 内容, new 会計の付帯(顧客, null));
    }

    /** 指定した日の販売を、直接 1 件記録する（過去の日付の販売を作るため）。 */
    private void 販売を記録する(顧客番号 顧客, String 商品コード, LocalDate 日) {
        String 販売番号 = "TP" + UUID.randomUUID().toString().substring(0, 12);
        jdbc.update("INSERT INTO \"店頭販売データ\" (\"店頭販売番号\", \"販売日\", \"販売日時\", \"担当者コード\", \"顧客コード\","
                + " \"顧客枝番\", \"販売金額\", \"消費税額\", \"販売合計\", \"確定要求ID\", \"作成者\", \"更新者\")"
                + " VALUES (?, CAST(? AS DATE), CAST(? AS TIMESTAMP), (SELECT MIN(\"社員コード\") FROM \"社員マスタ\"), ?,"
                + " '00', 100, 8, 108, ?, 't', 't')",
                販売番号, 日.toString(), 日 + " 10:00:00", 顧客.値(), UUID.randomUUID());
        jdbc.update("INSERT INTO \"店頭販売明細\" (\"店頭販売ID\", \"行番号\", \"商品コード\", \"商品名\", \"販売単位\","
                + " \"数量\", \"単位\", \"単価\", \"金額\", \"税区分\", \"消費税率\", \"消費税額\", \"作成者\", \"更新者\")"
                + " VALUES ((SELECT \"ID\" FROM \"店頭販売データ\" WHERE \"店頭販売番号\" = ?), 1, ?, '案内の商品',"
                + " CAST('計量売り' AS \"販売単位\"), 100, 'g', 100, 100, CAST('外税' AS \"税区分\"), 8, 8, 't', 't')",
                販売番号, 商品コード);
    }
}
