package com.example.salesmanagement.productplan.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.application.ギフトセットの登録;
import com.example.salesmanagement.product.application.商品の照会;
import com.example.salesmanagement.product.application.商品の登録;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.testsupport.ギフトセットの仕込み;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** 採用した企画を商品として登録する（US-28）。名称と、試作の原価の見込みを引き継ぎ、状態は「商品登録済」になる。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 企画の商品登録Test {

    private static final 取扱の指定 加工品の冷蔵 = new 取扱の指定("加工品", 販売単位.個数売り, "冷蔵");
    private static final 課税の指定 外税の軽減 = new 課税の指定(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);
    private static final 金額 単価 = new 金額(1000);

    @Autowired
    private 商品企画の記録 記録;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private 企画の商品登録 商品登録;

    @Autowired
    private 商品の照会 商品照会;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private ギフトセットの登録 ギフトの登録;

    @Test
    void 採用した企画を商品にすると_名称と試作の原価が引き継がれ_商品登録済になる() {
        String 名称 = "引き継ぎの企画-" + UUID.randomUUID();
        String 番号 = 採用する(名称);

        商品コード 商品 = 商品登録.登録する(番号, 加工品の冷蔵, 外税の軽減, 単価);

        商品 登録された = 商品照会.商品コードで探す(商品).orElseThrow();
        assertThat(登録された.内容().名称().名称()).isEqualTo(名称);
        assertThat(登録された.内容().規格と原価().原価().円()).isEqualTo(320);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.商品登録済);
        assertThat(照会.商品(番号)).contains(商品);
    }

    @Test
    void 店舗評価の原価は使わず_最新の試作の原価を引き継ぐ() {
        String 番号 = 記録.起こす("原価の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "一回目", 500);
        記録.試作を記録する(番号, "二回目", 410);
        記録.店舗評価を記録する(番号, "評判がよい");
        記録.採用する(番号, "原価が収まる");

        商品コード 商品 = 商品登録.登録する(番号, 加工品の冷蔵, 外税の軽減, 単価);

        assertThat(商品照会.商品コードで探す(商品).orElseThrow().内容().規格と原価().原価().円()).isEqualTo(410);
    }

    @Test
    void 採用していない企画は_商品にできない() {
        String 番号 = 記録.起こす("未採用の企画-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "試作", 300);

        assertThatThrownBy(() -> 商品登録.登録する(番号, 加工品の冷蔵, 外税の軽減, 単価))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("採用した企画だけ");
        assertThat(照会.商品(番号)).isEmpty();
    }

    @Test
    void 同じ企画を二重には登録できない() {
        String 番号 = 採用する("二重の企画-" + UUID.randomUUID());
        商品登録.登録する(番号, 加工品の冷蔵, 外税の軽減, 単価);

        assertThatThrownBy(() -> 商品登録.登録する(番号, 加工品の冷蔵, 外税の軽減, 単価))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("採用した企画だけ");
    }

    @Test
    void 商品の規則に合わない取扱いは断り_企画は採用のまま() {
        String 番号 = 採用する("規則の企画-" + UUID.randomUUID());
        取扱の指定 合わない = new 取扱の指定("加工品", 販売単位.計量売り, "冷蔵");

        assertThatThrownBy(() -> 商品登録.登録する(番号, 合わない, 外税の軽減, 単価))
                .isInstanceOf(業務ルール違反.class);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.採用);
    }

    @Test
    void 総菜は_常温の個数売りで_企画から商品にできる() {
        String 番号 = 採用する("総菜の企画-" + UUID.randomUUID());

        商品コード 商品 = 商品登録.登録する(番号, new 取扱の指定("総菜", 販売単位.個数売り, "常温"), 外税の軽減, 単価);

        assertThat(商品照会.商品コードで探す(商品).orElseThrow().内容().扱い().区分()).isEqualTo(商品区分.総菜);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.商品登録済);
    }

    @Test
    void 総菜を冷蔵で登録しようとすると_商品の規則で断られ_企画は採用のまま() {
        String 番号 = 採用する("総菜の誤り-" + UUID.randomUUID());

        取扱の指定 冷蔵の総菜 = new 取扱の指定("総菜", 販売単位.個数売り, "冷蔵");
        assertThatThrownBy(() -> 商品登録.登録する(番号, 冷蔵の総菜, 外税の軽減, 単価))
                .isInstanceOf(業務ルール違反.class);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.採用);
    }

    @Test
    void 登録したギフトセットを紐づけると_商品登録済になり_商品が対応づく() {
        String 番号 = 採用する("ギフトの企画-" + UUID.randomUUID());
        商品コード ギフト = ギフトセットを登録する();

        商品コード 紐づいた = 商品登録.ギフトセットを紐づける(番号, ギフト.値());

        assertThat(紐づいた).isEqualTo(ギフト);
        assertThat(照会.商品(番号)).contains(ギフト);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.商品登録済);
    }

    @Test
    void ギフトセットでない商品や_存在しない商品は_紐づけられず_企画は採用のまま() {
        String 番号 = 採用する("紐づけの誤り-" + UUID.randomUUID());
        String 単品の元 = 採用する("単品の元-" + UUID.randomUUID());
        商品コード 単品 = 商品登録.登録する(単品の元, 加工品の冷蔵, 外税の軽減, 単価);

        String 単品の値 = 単品.値();
        assertThatThrownBy(() -> 商品登録.ギフトセットを紐づける(番号, 単品の値))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("ギフトセットではありません");
        assertThatThrownBy(() -> 商品登録.ギフトセットを紐づける(番号, "PD-NONE"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("ギフトセットではありません");
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.採用);
        assertThat(照会.商品(番号)).isEmpty();
    }

    @Test
    void 採用していない企画には_ギフトセットを紐づけられない() {
        String 番号 = 記録.起こす("未採用のギフト-" + UUID.randomUUID(), "狙い", "店頭").番号().値();
        商品コード ギフト = ギフトセットを登録する();

        String ギフトの値 = ギフト.値();
        assertThatThrownBy(() -> 商品登録.ギフトセットを紐づける(番号, ギフトの値))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("採用した企画だけ");
    }

    @Test
    void 別の企画に紐づいたギフトセットは_重ねて紐づけられない() {
        商品コード ギフト = ギフトセットを登録する();
        String 先の番号 = 採用する("先の企画-" + UUID.randomUUID());
        商品登録.ギフトセットを紐づける(先の番号, ギフト.値());
        String 後の番号 = 採用する("後の企画-" + UUID.randomUUID());

        String ギフトの値 = ギフト.値();
        assertThatThrownBy(() -> 商品登録.ギフトセットを紐づける(後の番号, ギフトの値))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("すでに別の企画");
        assertThat(照会.探す(後の番号).orElseThrow().状態()).isEqualTo(企画の状態.採用);
    }

    private 商品コード ギフトセットを登録する() {
        return ギフトセットの仕込み.仕込む(単品の登録, ギフトの登録);
    }

    private String 採用する(String 名称) {
        String 番号 = 記録.起こす(名称, "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "試作", 320);
        記録.採用する(番号, "原価が収まる");
        return 番号;
    }
}
