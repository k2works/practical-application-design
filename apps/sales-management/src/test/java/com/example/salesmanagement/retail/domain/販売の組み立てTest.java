package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.取扱区分;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class 販売の組み立てTest {

    private final 商品リポジトリ 商品一覧 = mock(商品リポジトリ.class);
    private final 販売の組み立て 組み立て = new 販売の組み立て(商品一覧, mock(消費税率リポジトリ.class));

    @Test
    void 今日の価格がない商品は名称と次の操作を伝える() {
        LocalDate 今日 = LocalDate.of(2027, 2, 8);
        商品 明日から = new 商品(
                new 商品コード("PD000001"),
                new 商品の内容(
                        new 商品名("新しいハム", "はむ"),
                        new 取扱区分(商品区分.加工品, 販売単位.個数売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 販売条件の履歴(
                        new 販路別販売条件(販路.直営小売, new 単価(new 金額(1200)), 今日.plusDays(1))));
        when(商品一覧.店頭の商品を探す(any(), any())).thenReturn(明日から.店頭の商品(今日));
        when(商品一覧.商品名を探す(any())).thenReturn(Optional.of("新しいハム"));

        下書きの評価 評価 = 組み立て.評価する(
                new 下書き(List.of(new 下書きの行(new 商品コード("PD000001"), 1))), 今日);

        assertThat(評価.理由().理由()).containsExactly("「新しいハム」は今日は販売できません。明細から削除してください");
    }

    @Test
    void 計量売りはまだ販売できないと伝える() {
        LocalDate 今日 = LocalDate.of(2027, 2, 8);
        商品 量り売りの肉 = new 商品(
                new 商品コード("PD000002"),
                new 商品の内容(
                        new 商品名("豚肩ロース", "ぶたかたろーす"),
                        new 取扱区分(商品区分.食肉, 販売単位.計量売り, 温度帯.冷蔵),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 販売条件の履歴(new 販路別販売条件(販路.直営小売, new 単価(new 金額(250)), 今日)));
        when(商品一覧.店頭の商品を探す(any(), any())).thenReturn(量り売りの肉.店頭の商品(今日));
        when(商品一覧.商品名を探す(any())).thenReturn(Optional.of("豚肩ロース"));

        下書きの評価 評価 = 組み立て.評価する(
                new 下書き(List.of(new 下書きの行(new 商品コード("PD000002"), 1))), 今日);

        assertThat(評価.理由().理由()).containsExactly("「豚肩ロース」は計量売りのため、まだ販売できません。明細から削除してください");
        assertThat(評価.明細()).isEmpty();
    }
}
