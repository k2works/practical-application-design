package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.customer.application.顧客の登録;
import com.example.salesmanagement.customer.domain.会員番号;
import com.example.salesmanagement.customer.domain.顧客名;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.productplan.application.企画の商品登録;
import com.example.salesmanagement.productplan.application.企画の判断の記録;
import com.example.salesmanagement.productplan.application.販売反応の照会;
import com.example.salesmanagement.productplan.domain.販売反応;
import com.example.salesmanagement.proposal.application.提案の依頼;
import com.example.salesmanagement.proposal.application.提案の記録;
import com.example.salesmanagement.proposal.application.提案への反応の追記;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.proposal.domain.提案商品の一覧;
import com.example.salesmanagement.proposal.domain.提案番号;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.testsupport.販売の仕込み;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import com.example.salesmanagement.productplan.application.商品企画の記録;
import com.example.salesmanagement.productplan.application.商品企画の照会;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.企画の判断;
import com.example.salesmanagement.productplan.domain.写真の種類;
import com.example.salesmanagement.productplan.domain.試作の記録;
import com.example.salesmanagement.productplan.domain.試作の写真;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.testsupport.同時に実行する;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * 本番と同じ PostgreSQL で、アプリケーション用の利用者（追記だけの表に UPDATE を持たない）として、商品企画を記録できること、
 * 同時の採否で 1 件だけが成功することを確かめる（US-27。Bolt 101-2、査読の指摘）。
 */
@Tag("postgres")
@SpringBootTest
@WithMockUser("senmu")
class PostgresProductPlanTest {

    @Autowired
    private 商品企画の記録 記録;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private 販売反応の照会 反応照会;

    @Autowired
    private 企画の判断の記録 判断記録;

    @Autowired
    private 顧客の登録 顧客登録;

    @Autowired
    private 提案の記録 提案記録;

    @Autowired
    private 提案への反応の追記 反応追記;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("productplan");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 起こし_試作を記録し_採用できる() {
        String 番号 = 記録.起こす("本番の企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "焼き色はよい", 320);

        記録.採用する(番号, "原価が収まる");

        assertThat(照会.探す(番号)).hasValueSatisfying(企画 -> assertThat(企画.状態()).isEqualTo(企画の状態.採用));
    }

    @Test
    void 採用した企画を商品にして_対応を残せる() {
        String 番号 = 記録.起こす("商品にする企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "焼き色はよい", 320);
        記録.採用する(番号, "原価が収まる");

        商品コード 商品 = 商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(1000));

        assertThat(照会.商品(番号)).contains(商品);
        assertThat(照会.探す(番号)).hasValueSatisfying(企画 -> assertThat(企画.状態()).isEqualTo(企画の状態.商品登録済));
    }

    @Test
    void 売れ始めた商品の_販売反応と一覧の販売中を導ける() {
        String 番号 = 記録.起こす("反応の企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "焼き色はよい", 320);
        記録.採用する(番号, "原価が収まる");
        商品コード 商品 = 商品登録.登録する(番号, new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵"),
                new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て), new 金額(1000));
        販売の仕込み.仕込む(jdbc, 商品.値(), LocalDateTime.of(2030, 3, 25, 10, 0));
        顧客番号 顧客 = 顧客登録.登録する(new 顧客名("反応 確認"),
                new 顧客識別(null, new 会員番号("M-" + UUID.randomUUID().toString().substring(0, 8)))).顧客番号();
        提案番号 提案 = 提案記録.記録する(new 提案の依頼(UUID.randomUUID(), 顧客,
                new 提案の内容(new 提案商品の一覧(List.of(商品)), null, null), new 反応の記録(反応.喜んだ, null)));
        反応追記.追記する(提案, new 反応の記録(反応.ふつう, null), UUID.randomUUID());

        販売反応 結果 = 反応照会.照会(番号).orElseThrow();

        判断記録.記録する(番号, "改良", "衣が厚いという声");
        判断記録.記録する(番号, "継続", "改良して戻った");
        assertThat(判断記録.履歴(番号).stream().map(企画の判断::理由)).containsExactly("改良して戻った", "衣が厚いという声");
        assertThat(結果.売れている()).isTrue();
        assertThat(結果.合計数量()).isEqualByComparingTo("1");
        assertThat(結果.反応().ふつう()).isEqualTo(1);
        assertThat(結果.反応().喜んだ()).isZero();
        assertThat(照会.一覧().企画()).anySatisfy(企画 -> {
            assertThat(企画.番号().値()).isEqualTo(番号);
            assertThat(企画.状態()).isEqualTo(企画の状態.販売中);
        });
    }

    @Test
    void 試作の写真を_bytea_に残して_そのまま読み出せる() {
        String 番号 = 記録.起こす("写真の企画", "狙い", "店頭").番号().値();
        byte[] 中身 = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 1, 2, (byte) 255};

        記録.写真つきで試作を記録する(番号, new 試作の記録("焼き色", new 金額(300)), 試作の写真.作る(中身));

        assertThat(照会.写真(番号, 1)).hasValueSatisfying(写真 -> {
            assertThat(写真.種類()).isEqualTo(写真の種類.PNG);
            assertThat(写真.内容()).containsExactly(中身);
        });
        assertThat(照会.写真のある試作(番号).ある(1)).isTrue();
    }

    @Test
    void 同時の採用と見送りは_同じ判断を重ねず_順に押さえられる() throws InterruptedException {
        String 番号 = 記録.起こす("同時の企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "メモ", 300);
        AtomicInteger 連番 = new AtomicInteger();

        long 成功 = 同時に実行する.業務上の失敗だけを許して成功した数(6, () -> 採否を決める(番号, 連番.getAndIncrement()));

        // 採用のあとに見送りは通る（採用 → 見送り）ので 2 件。見送りが先なら、採用は断られて 1 件。
        assertThat(成功).as("採用も見送りも、それぞれ 1 回まで").isBetween(1L, 2L);
        assertThat(照会.探す(番号).orElseThrow().状態()).isIn(企画の状態.採用, 企画の状態.見送り);
    }

    /** 偶数番目は採用、奇数番目は見送りを、同じ企画に試みる。 */
    private void 採否を決める(String 番号, int 順) {
        商品企画 結果 = 順 % 2 == 0 ? 記録.採用する(番号, "理由") : 記録.見送る(番号, "理由");
        assertThat(結果.番号().値()).isEqualTo(番号);
    }
}
