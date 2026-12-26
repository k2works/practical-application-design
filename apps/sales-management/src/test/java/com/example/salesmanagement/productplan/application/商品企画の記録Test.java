package com.example.salesmanagement.productplan.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** US-27 商品企画を起こし、試作を記録し、採用か見送りかを決める。記録は追記だけで、状態は導く。 */
@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class 商品企画の記録Test {

    @Autowired
    private 商品企画の記録 記録;

    @Autowired
    private 商品企画の照会 照会;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void 企画を起こすと_番号がつき_企画中で一覧と詳細に出る() {
        商品企画 企画 = 記録.起こす("冷凍ハンバーグの惣菜化", "在庫の冷凍肉を使い切る", "店頭・ギフト");

        assertThat(企画.番号().値()).startsWith("PLAN");
        assertThat(照会.探す(企画.番号().値())).hasValueSatisfying(見つけた -> {
            assertThat(見つけた.状態()).isEqualTo(企画の状態.企画中);
            assertThat(見つけた.名称()).isEqualTo("冷凍ハンバーグの惣菜化");
        });
        assertThat(照会.一覧().企画()).extracting(商品企画::番号).contains(企画.番号());
    }

    @Test
    void 試作を記録し_採用すると_試作と理由が残り_状態は試作評価から採用に導かれる() {
        String 番号 = 記録.起こす("燻製の試作", "新しい味", "店頭").番号().値();

        記録.試作を記録する(番号, "燻製の香りが強い", 380);
        記録.試作を記録する(番号, "香りを弱めた", 350);
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.試作評価);

        記録.採用する(番号, "原価 350 円で、店舗の評価もよい");
        商品企画 採用 = 照会.探す(番号).orElseThrow();
        assertThat(採用.状態()).isEqualTo(企画の状態.採用);
        assertThat(採用.理由()).isEqualTo("原価 350 円で、店舗の評価もよい");
        assertThat(採用.試作().件数()).isEqualTo(2);
        assertThat(採用.試作().記録().get(1).原価見込み().円()).isEqualTo(350);
    }

    @Test
    void 見送ると_理由が残り_以後の試作と採用は断られる() {
        String 番号 = 記録.起こす("見送る企画", "狙い", "店頭").番号().値();

        記録.見送る(番号, "原料が足りない");

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.見送り);
        assertThat(照会.探す(番号).orElseThrow().理由()).isEqualTo("原料が足りない");
        assertThatThrownBy(() -> 記録.試作を記録する(番号, "もう一度", 100)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 記録.採用する(番号, "やはり")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 採用した後でも_商品にする前なら見送れ_状態と理由は見送りのものになる() {
        String 番号 = 記録.起こす("採用後に見送る企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "メモ", 300);
        記録.採用する(番号, "原価が収まる");

        記録.見送る(番号, "原料が値上がりした");

        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.見送り);
        assertThat(照会.探す(番号).orElseThrow().理由()).isEqualTo("原料が値上がりした");
        assertThat(件数("企画状態履歴データ", 番号)).as("採用と見送りが、追記で並ぶ").isEqualTo(2);
        assertThatThrownBy(() -> 記録.採用する(番号, "やはり")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 試作の前の採用や_存在しない企画は断られ_何も書かれない() {
        String 番号 = 記録.起こす("試作がまだ", "狙い", "店頭").番号().値();

        assertThatThrownBy(() -> 記録.採用する(番号, "理由")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 記録.採用する("PLAN-NONE", "理由"))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("がありません");

        assertThat(件数("企画状態履歴データ", 番号)).isZero();
        assertThat(照会.探す(番号).orElseThrow().状態()).isEqualTo(企画の状態.企画中);
    }

    @Test
    void 起こす_試作_採用は_監査ログに残る() {
        String 番号 = 記録.起こす("監査の企画", "狙い", "店頭").番号().値();
        記録.試作を記録する(番号, "メモ", 100);
        記録.採用する(番号, "採用の理由");

        Integer 件数 = jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"監査ログデータ\" WHERE \"レコードID\" = ? AND \"テーブル名\" = '商品企画データ'",
                Integer.class, 番号);
        assertThat(Objects.requireNonNull(件数)).as("起こす・試作・採用の 3 件").isEqualTo(3);
    }

    private int 件数(String 表, String 番号) {
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT COUNT(*) FROM \"" + 表 + "\" t JOIN \"商品企画データ\" p ON p.\"ID\" = t.\"企画ID\" "
                        + "WHERE p.\"企画番号\" = ?", Integer.class, 番号));
    }
}
