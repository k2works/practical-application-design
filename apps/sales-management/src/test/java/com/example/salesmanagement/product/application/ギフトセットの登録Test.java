package com.example.salesmanagement.product.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.ギフトセット構成;
import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class ギフトセットの登録Test {

    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private ギフトセットの登録 登録;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Clock 時計;

    @Test
    void 構成と一緒に登録すると温度帯が決まり店頭で販売できる() {
        商品 ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        商品 漬け = 単品(商品区分.半調理品, 温度帯.冷凍);
        String 名称 = "冬の詰め合わせ" + UUID.randomUUID();

        商品 ギフト = 登録する(名称, new 構成明細(ハム.商品コード(), 2), new 構成明細(漬け.商品コード(), 1));

        assertThat(ギフト.内容().扱い()).isEqualTo(new 取扱区分(商品区分.ギフトセット, 販売単位.個数売り, 温度帯.冷凍));
        assertThat(商品一覧.店頭で販売できる商品を探す(名称, LocalDate.now(時計))).hasSize(1);
        ギフトセット構成 構成 = 商品一覧.今の構成を探す(ギフト.商品コード()).orElseThrow();
        assertThat(構成.版()).isEqualTo(1);
        assertThat(構成.内訳().明細())
                .containsExactly(new 構成明細(ハム.商品コード(), 2), new 構成明細(漬け.商品コード(), 1));
        assertThat(jdbc.queryForList("SELECT \"備考\" FROM \"監査ログデータ\" WHERE \"テーブル名\" = 'ギフトセット構成データ'",
                String.class)).contains("ギフトセット: " + 名称 + "、構成商品 2 件");
    }

    @Test
    void 構成にできない商品があると何も登録しない() {
        商品 コロッケ = 単品(商品区分.総菜, 温度帯.常温);
        String 名称 = "総菜の詰め合わせ" + UUID.randomUUID();
        構成明細 明細 = new 構成明細(コロッケ.商品コード(), 1);

        assertThatThrownBy(() -> 登録する(名称, 明細))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("総菜は構成商品にできません");
        assertThat(商品一覧.名称で探す(名称)).isEmpty();
    }

    @Test
    void 構成商品の候補は販売終了していない加工品と半調理品() {
        商品 ハム = 単品(商品区分.加工品, 温度帯.冷蔵);
        商品 コロッケ = 単品(商品区分.総菜, 温度帯.常温);
        商品 終了 = 単品(商品区分.加工品, 温度帯.冷蔵);
        LocalDate 今日 = LocalDate.now(時計);
        商品一覧.更新する(終了, 終了.販売終了にする(今日, 今日));

        assertThat(商品一覧.構成商品の候補を探す(今日)).extracting(商品::商品コード)
                .contains(ハム.商品コード(), 終了.商品コード())
                .doesNotContain(コロッケ.商品コード());
        assertThat(商品一覧.構成商品の候補を探す(今日.plusDays(1))).extracting(商品::商品コード)
                .doesNotContain(終了.商品コード());
    }


    private 商品 登録する(String 名称, 構成明細... 明細) {
        return 登録.登録する(new ギフトセットの内容(
                new 商品名(名称, "つめあわせ"), 税, new 単価(new 金額(3000)), 規格と原価.なし(),
                new 構成明細の一覧(List.of(明細))));
    }

    private 商品 単品(商品区分 区分, 温度帯 温度) {
        取扱区分 扱い = new 取扱区分(区分, 販売単位.個数売り, 温度);
        商品名 名称 = new 商品名("構成品" + UUID.randomUUID(), "こうせいひん");
        return 単品の登録.登録する(new 商品の内容(名称, 扱い, 税), new 単価(new 金額(500)));
    }
}
