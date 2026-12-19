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
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
@WithMockUser("senmu")
class ギフトセットの構成の変更Test {

    private static final 税の扱い 税 = new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て);

    @Autowired
    private ギフトセットの登録 登録;

    @Autowired
    private ギフトセットの構成の変更 変更;

    @Autowired
    private 商品の登録 単品の登録;

    @Autowired
    private 商品の更新 更新;

    @Autowired
    private 商品リポジトリ 商品一覧;

    @Test
    void 変更は新しい版になり前の版は残り温度帯が変わる() {
        商品 ハム = 単品(温度帯.冷蔵);
        商品 凍 = 単品(温度帯.冷凍);
        商品 ギフト = ギフト(new 構成明細(ハム.商品コード(), 1));

        変更.変更する(ギフト.商品コード(), 1, 明細(new 構成明細(凍.商品コード(), 2)));

        assertThat(版(ギフト)).extracting(ギフトセット構成::版).containsExactly(2, 1);
        assertThat(版(ギフト).get(1).内訳().明細()).containsExactly(new 構成明細(ハム.商品コード(), 1));
        assertThat(温度(ギフト)).isEqualTo(温度帯.冷凍);
    }

    @Test
    void 中身が同じなら版を足さない() {
        商品 ハム = 単品(温度帯.冷蔵);
        商品 ギフト = ギフト(new 構成明細(ハム.商品コード(), 1));
        構成明細の一覧 同じ = 明細(new 構成明細(ハム.商品コード(), 1));
        商品コード コード = ギフト.商品コード();

        assertThatThrownBy(() -> 変更.変更する(コード, 1, 同じ))
                .isInstanceOf(業務ルール違反.class).hasMessage("構成が変わっていません");
        assertThat(版(ギフト)).hasSize(1);
    }

    @Test
    void 開いたあとに版が増えていたら上書きしない() {
        商品 ハム = 単品(温度帯.冷蔵);
        商品 ギフト = ギフト(new 構成明細(ハム.商品コード(), 1));
        変更.変更する(ギフト.商品コード(), 1, 明細(new 構成明細(ハム.商品コード(), 2)));
        構成明細の一覧 古い画面から = 明細(new 構成明細(ハム.商品コード(), 3));
        商品コード コード = ギフト.商品コード();

        assertThatThrownBy(() -> 変更.変更する(コード, 1, 古い画面から))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("ほかの人が構成を変えました");
        assertThat(版(ギフト)).hasSize(2);
    }

    @Test
    void 構成商品の温度帯を変えるとギフトセットの温度帯も変わる() {
        商品 ハム = 単品(温度帯.冷蔵);
        商品 ギフト = ギフト(new 構成明細(ハム.商品コード(), 1));

        更新.更新する(ハム.商品コード(), ハム.内容().名称(), 規格と原価.なし(), 温度帯.冷凍);

        assertThat(温度(ギフト)).isEqualTo(温度帯.冷凍);
    }

    @Test
    void 温度帯は下がる向きにも追随し同じ商品を詰めるセットはすべて変わる() {
        商品 ハム = 単品(温度帯.冷凍);
        商品 一つ目 = ギフト(new 構成明細(ハム.商品コード(), 1));
        商品 二つ目 = ギフト(new 構成明細(ハム.商品コード(), 2));

        更新.更新する(ハム.商品コード(), ハム.内容().名称(), 規格と原価.なし(), 温度帯.冷蔵);

        assertThat(温度(一つ目)).isEqualTo(温度帯.冷蔵);
        assertThat(温度(二つ目)).isEqualTo(温度帯.冷蔵);
    }

    @Test
    void 前の版だけに入っている商品の温度帯を変えても変わらない() {
        商品 ハム = 単品(温度帯.冷蔵);
        商品 ベーコン = 単品(温度帯.冷蔵);
        商品 ギフト = ギフト(new 構成明細(ハム.商品コード(), 1));
        変更.変更する(ギフト.商品コード(), 1, 明細(new 構成明細(ベーコン.商品コード(), 1)));

        更新.更新する(ハム.商品コード(), ハム.内容().名称(), 規格と原価.なし(), 温度帯.冷凍);

        assertThat(温度(ギフト)).isEqualTo(温度帯.冷蔵);
    }

    private List<ギフトセット構成> 版(商品 ギフト) {
        return 商品一覧.構成の履歴を探す(ギフト.商品コード()).版の一覧();
    }

    private 温度帯 温度(商品 商品) {
        return 商品一覧.商品コードで探す(商品.商品コード()).orElseThrow().内容().扱い().温度帯();
    }

    private static 構成明細の一覧 明細(構成明細... 明細) {
        return new 構成明細の一覧(List.of(明細));
    }

    private 商品 ギフト(構成明細... 構成) {
        return 登録.登録する(new ギフトセットの内容(
                new 商品名("変更セット" + UUID.randomUUID(), "せっと"), 税, new 単価(new 金額(3000)), 規格と原価.なし(), 明細(構成)));
    }

    private 商品 単品(温度帯 温度) {
        return 単品の登録.登録する(
                new 商品の内容(
                        new 商品名("中身" + UUID.randomUUID(), "なかみ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度), 税),
                new 単価(new 金額(500)));
    }
}
