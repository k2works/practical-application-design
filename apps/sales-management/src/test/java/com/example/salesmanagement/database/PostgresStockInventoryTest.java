package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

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
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.stock.application.入荷の入力;
import com.example.salesmanagement.stock.application.入荷の記録;
import com.example.salesmanagement.stock.application.完成入庫の入力;
import com.example.salesmanagement.stock.application.完成入庫の記録;
import com.example.salesmanagement.stock.application.引当の依頼;
import com.example.salesmanagement.stock.application.引当の記録;
import com.example.salesmanagement.stock.domain.原料の使用の一覧;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.在庫の絞り込み;
import com.example.salesmanagement.stock.domain.在庫の行;
import com.example.salesmanagement.stock.domain.在庫区分;
import com.example.salesmanagement.stock.domain.在庫照会リポジトリ;
import com.example.salesmanagement.stock.domain.冷凍在庫の推移;
import com.example.salesmanagement.stock.domain.週末の残数;
import com.example.salesmanagement.stock.domain.期限の区分;
import com.example.salesmanagement.stock.domain.期限別の内訳;
import com.example.salesmanagement.stock.domain.差異理由;
import com.example.salesmanagement.stock.domain.帳簿の一覧;
import com.example.salesmanagement.stock.domain.数えた結果;
import com.example.salesmanagement.stock.domain.数えた結果の一覧;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.棚卸;
import com.example.salesmanagement.stock.domain.棚卸リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸の確定;
import java.time.Duration;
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
import org.springframework.transaction.support.TransactionTemplate;

/** 本番と同じ PostgreSQL で、在庫照会が、絞り込みを組み合わせ、引当の候補と同じ残数を返すことを確かめる（US-34。Bolt 97-1）。 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresStockInventoryTest {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final int ロット数 = 1_000;

    @Autowired
    private 在庫照会リポジトリ 照会;

    @Autowired
    private 引当リポジトリ 引当一覧;

    @Autowired
    private 棚卸リポジトリ 棚卸一覧;

    @Autowired
    private 入荷の記録 入荷記録;

    @Autowired
    private 引当の記録 引当記録;

    @Autowired
    private 完成入庫の記録 完成入庫記録;

    @Autowired
    private 商品の登録 商品登録;

    @Autowired
    private TransactionTemplate 取引;

    @Autowired
    private JdbcTemplate jdbc;

    private static JdbcTemplate owner;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("stockinventory");
        owner = SalesDatabase.所有者のJdbc(url);
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void US34_6b_6c_絞り込みなしは_残数が1以上のロットを_期限の早い順に返す() {
        String 場所 = 場所を作る();
        商品コード 肉 = 商品(温度帯.冷蔵);
        商品コード 別 = 商品(温度帯.冷蔵);
        入荷する(肉, "LOT-I1", 5, 9, 場所);
        入荷する(肉, "LOT-I2", 5, 2, 場所);
        入荷する(別, "LOT-I3", 3, 4, 場所);
        引当記録.引当を求める(new 引当の依頼(別, 3, new 呼び出し元("出庫指示", "SHIP-I3")));

        assertThat(照会.探す(場所だけ(場所), 今日).行()).extracting(行 -> 行.ロット().ロット().値() + ":" + 行.残数())
                .as("残数 0 のロットは出ず、期限の早い順に並ぶ").containsExactly("LOT-I2:5", "LOT-I1:5");
    }

    @Test
    void US34_6a_温度帯と在庫区分で絞り込める() {
        String 場所 = 場所を作る();
        商品コード 冷蔵 = 商品(温度帯.冷蔵);
        商品コード 冷凍 = 商品(温度帯.冷凍);
        入荷する(冷蔵, "LOT-T1", 5, 5, 場所);
        入荷する(冷凍, "LOT-T2", 5, 5, 場所);
        完成入庫記録.記録する(new 完成入庫の入力(
                冷蔵, 4, 今日.plusDays(6), "LOT-T3", 場所, new 原料の使用の一覧(List.of()), 再送防止の識別子.なし()));

        assertThat(ロット(new 在庫の絞り込み(温度帯.冷凍, null, null, new 保管場所(場所), null))).containsExactly("LOT-T2");
        assertThat(ロット(new 在庫の絞り込み(null, 在庫区分.製品, null, new 保管場所(場所), null))).containsExactly("LOT-T3");
        assertThat(ロット(new 在庫の絞り込み(温度帯.冷蔵, 在庫区分.原料, null, new 保管場所(場所), null)))
                .as("条件は AND").containsExactly("LOT-T1");
    }

    @Test
    void US34_6a_商品と残日数で絞り込める_期限切れも残日数の条件に入る() {
        String 場所 = 場所を作る();
        商品コード 肉 = 商品(温度帯.冷蔵);
        商品コード 別 = 商品(温度帯.冷蔵);
        入荷する(肉, "LOT-D1", 5, 3, 場所);
        入荷する(肉, "LOT-D2", 5, 40, 場所);
        入荷する(別, "LOT-D3", 5, 2, 場所);

        assertThat(ロット(new 在庫の絞り込み(null, null, 肉, new 保管場所(場所), 7))).containsExactly("LOT-D1");
        assertThat(ロット(new 在庫の絞り込み(null, null, null, new 保管場所(場所), 7))).containsExactly("LOT-D3", "LOT-D1");
        assertThat(ロット(new 在庫の絞り込み(null, null, 肉, new 保管場所(場所), null))).containsExactly("LOT-D1", "LOT-D2");
    }

    @Test
    void US34_残数は_引当の候補と同じ式で_棚卸の増減も含む() {
        String 場所 = 場所を作る();
        商品コード 肉 = 商品(温度帯.冷蔵);
        入荷する(肉, "LOT-F1", 10, 5, 場所);
        引当記録.引当を求める(new 引当の依頼(肉, 3, new 呼び出し元("出庫指示", "SHIP-F1")));
        棚卸で実数にする(場所, 5);

        assertThat(照会.探す(場所だけ(場所), 今日).行()).extracting(在庫の行::残数).containsExactly(5);
        assertThat(引当一覧.候補を探す(肉).候補()).extracting(候補 -> 候補.残数().値()).containsExactly(5);
    }

    @Test
    void 千ロットあっても_照会は上限の時間に収まる() {
        String 場所 = 場所を作る();
        商品コード 肉 = 商品(温度帯.冷蔵);
        for (int 日数 = 1; 日数 <= ロット数; 日数++) {
            入荷する(肉, "LOT-" + 日数, 3, 日数, 場所);
        }

        long 開始 = System.nanoTime();
        var 一覧 = 照会.探す(場所だけ(場所), 今日);
        Duration 所要 = Duration.ofNanos(System.nanoTime() - 開始);

        assertThat(一覧.行()).hasSize(ロット数);
        assertThat(所要).as("1,000 ロットの照会の所要時間").isLessThan(Duration.ofSeconds(1));
    }

    @Test
    void US34_7a_週次推移は_週末の24時までの履歴で残数を足す() {
        String 場所 = 場所を作る();
        商品コード 冷凍 = 商品(温度帯.冷凍);
        冷凍在庫の推移 前 = 照会.冷凍在庫の推移を求める(今日);
        入荷する(冷凍, "LOT-W1", 10, 60, 場所);
        入荷する(冷凍, "LOT-W2", 4, 60, 場所);
        履歴の日時を変える(冷凍, "LOT-W1", "入荷入庫", LocalDateTime.of(2030, 3, 20, 10, 0));
        履歴の日時を変える(冷凍, "LOT-W2", "入荷入庫", LocalDateTime.of(2030, 3, 3, 23, 59));
        引当記録.引当を求める(new 引当の依頼(冷凍, 3, new 呼び出し元("出庫指示", "SHIP-W1")));
        履歴の日時を変える(冷凍, "LOT-W1", "引当", LocalDateTime.of(2030, 3, 31, 12, 0));

        冷凍在庫の推移 後 = 照会.冷凍在庫の推移を求める(今日);

        assertThat(後.週()).extracting(週末の残数::週末).isEqualTo(前.週().stream().map(週末の残数::週末).toList());
        assertThat(増えた分(前, 後)).as("2/10〜3/31 の 8 週。3/3 の 24 時までに入った 4、3/20 に入った 10、3/31 の昼に引き当てた 3")
                .containsExactly(0, 0, 0, 4, 4, 4, 14, 11);
    }

    @Test
    void US34_7b_内訳は_引当で減った残数を数え_区分は境界で切り替わる() {
        String 場所 = 場所を作る();
        商品コード 冷凍 = 商品(温度帯.冷凍);
        入荷する(冷凍, "LOT-B1", 5, 1, 場所);
        入荷する(冷凍, "LOT-B2", 8, 7, 場所);
        入荷する(冷凍, "LOT-B3", 6, 8, 場所);
        入荷する(冷凍, "LOT-B4", 2, 91, 場所);
        引当記録.引当を求める(new 引当の依頼(冷凍, 3, new 呼び出し元("出庫指示", "SHIP-B1")));

        期限別の内訳 内訳 = 期限別の内訳.集計する(
                照会.探す(new 在庫の絞り込み(温度帯.冷凍, null, null, new 保管場所(場所), null), 今日), 今日);

        assertThat(内訳.残数(期限の区分.七日以内)).as("LOT-B1（5）と LOT-B2（8）から、先に切れる B1 の 3 を引いた 2 と 8").isEqualTo(10);
        assertThat(内訳.残数(期限の区分.三十日以内)).isEqualTo(6);
        assertThat(内訳.残数(期限の区分.それ以降)).isEqualTo(2);
        assertThat(内訳.合計()).isEqualTo(18);
    }

    private static List<Integer> 増えた分(冷凍在庫の推移 前, 冷凍在庫の推移 後) {
        return java.util.stream.IntStream.range(0, 前.週().size())
                .mapToObj(番 -> 後.週().get(番).残数() - 前.週().get(番).残数()).toList();
    }

    /** 履歴の時刻を、確かめたい日にする（追記のみの表なので、所有者の接続で、テストの準備としてだけ書き換える）。 */
    private void 履歴の日時を変える(商品コード 商品, String ロット, String 区分, LocalDateTime 日時) {
        owner.update("UPDATE \"入出庫履歴データ\" SET \"移動日時\" = ? WHERE \"移動区分\" = ? AND \"在庫ロットID\" = "
                + "(SELECT \"ID\" FROM \"在庫ロット\" WHERE \"商品コード\" = ? AND \"ロット番号\" = ?)",
                日時, 区分, 商品.値(), ロット);
    }

    private void 棚卸で実数にする(String 場所, int 実数) {
        棚卸 棚卸の始まり = 棚卸.開始する(棚卸一覧.棚卸番号を採番する(今日), new 保管場所(場所), 今日);
        取引.executeWithoutResult(s -> 棚卸一覧.開始を記録する(棚卸の始まり));
        帳簿の一覧 帳簿 = 棚卸一覧.帳簿を探す(new 保管場所(場所));
        数えた結果の一覧 数えた = new 数えた結果の一覧(帳簿.行().stream()
                .map(行 -> new 数えた結果(行.ロット(), 行.残数(), 実数, 差異理由.破損, null, false)).toList());
        棚卸の確定 確定 = 棚卸の始まり.確定する(帳簿, 数えた, 今日);
        取引.executeWithoutResult(s -> 棚卸一覧.確定を記録する(確定, LocalDateTime.now()));
    }

    private List<String> ロット(在庫の絞り込み 条件) {
        return 照会.探す(条件, 今日).行().stream().map(行 -> 行.ロット().ロット().値()).toList();
    }

    private static 在庫の絞り込み 場所だけ(String 場所) {
        return new 在庫の絞り込み(null, null, null, new 保管場所(場所), null);
    }

    private String 場所を作る() {
        String コード = "I-" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"ロケーションマスタ\" (\"ロケーションコード\", \"倉庫コード\", \"保管場所区分\", \"作成者\", \"更新者\") "
                + "SELECT ?, \"倉庫コード\", '冷蔵庫', 't', 't' FROM \"ロケーションマスタ\" "
                + "WHERE \"ロケーションコード\" = 'FACTORY-COLD'", コード);
        return コード;
    }

    private void 入荷する(商品コード 商品, String ロット, int 数量, int 期限までの日数, String 場所) {
        入荷記録.記録する(new 入荷の入力(
                仕入先(), 商品, 今日, 数量, 数量, 今日.plusDays(期限までの日数), null, ロット, 場所));
    }

    private String 仕入先() {
        String コード = "S" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO \"取引先マスタ\" (\"取引先コード\", \"取引先名\", \"取引先区分\", \"作成者\", \"更新者\") "
                + "VALUES (?, '在庫照会テストの仕入先', CAST('仕入先' AS \"取引先区分\"), 't', 't')", コード);
        return コード;
    }

    private 商品コード 商品(温度帯 温度) {
        return 商品登録.登録する(
                new 商品の内容(
                        new 商品名("在庫照会テスト-" + UUID.randomUUID(), "よみ"),
                        new 取扱区分(商品区分.食肉, 販売単位.個数売り, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 単価(new 金額(800))).商品コード();
    }
}
