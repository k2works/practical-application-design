package com.example.salesmanagement.retail.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.salesmanagement.retail.domain.消費税率リポジトリ;
import com.example.salesmanagement.sales.domain.売上;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.売上明細;
import com.example.salesmanagement.sales.domain.発生元の伝票種別;
import com.example.salesmanagement.shared.EC売上の行;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.売上に使う商品;
import com.example.salesmanagement.shared.売上に使う商品の照会;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** EC 注文の売上の起こし方（H23 の仮の決め：EC の金額は税込の行合計）。 */
class EC売上の起票Test {

    private static final LocalDate 計上日 = LocalDate.of(2030, 4, 1);

    private final 売上に使う商品の照会 商品一覧 = mock(売上に使う商品の照会.class);
    private final 消費税率リポジトリ 税率一覧 = mock(消費税率リポジトリ.class);
    private final 売上リポジトリ 売上一覧 = mock(売上リポジトリ.class);
    private final 操作者の提供 操作者 = mock(操作者の提供.class);
    private final EC売上の起票 起票 = new EC売上の起票(商品一覧, 税率一覧, 売上一覧, 操作者);

    private void 商品がある(String コード, String 名称, 税区分 区分, 税率区分 率区分) {
        when(商品一覧.商品(new 商品コード(コード))).thenReturn(Optional.of(
                new 売上に使う商品(名称, 販売単位.個数売り, 区分, 率区分, 円未満の丸め方.切り捨て)));
    }

    private 売上 計上された売上() {
        ArgumentCaptor<売上> 取った = ArgumentCaptor.forClass(売上.class);
        verify(売上一覧).計上する(取った.capture());
        return 取った.getValue();
    }

    private void 計上する(EC売上の行... 行) {
        when(操作者.社員コード()).thenReturn("EMP-002");
        起票.出荷から計上する("EC-1001", 計上日, new EC売上の行の一覧(List.of(行)));
    }

    @Test
    void 軽減税率の商品は_税込の行合計から消費税を逆算し_ECの販路で出荷として計上する() {
        商品がある("PD000001", "菓子", 税区分.内税, 税率区分.軽減税率);
        when(税率一覧.税率(税率区分.軽減税率, 計上日)).thenReturn(new BigDecimal("0.08"));

        計上する(new EC売上の行(new 商品コード("PD000001"), 2, new 金額(2160)));

        売上 売上 = 計上された売上();
        assertThat(売上.伝票().販路()).isEqualTo(販路.EC);
        assertThat(売上.伝票().発生元().種別()).isEqualTo(発生元の伝票種別.出荷);
        assertThat(売上.伝票().発生元().番号()).isEqualTo("EC-1001");
        assertThat(売上.伝票().計上日()).isEqualTo(計上日);
        assertThat(売上.伝票().顧客()).isEmpty();
        売上明細 明細 = 売上.明細().明細().get(0);
        assertThat(明細.元の明細ID()).isNull();
        assertThat(明細.税区分()).isEqualTo(税区分.内税);
        assertThat(明細.金額().円()).isEqualTo(2160);
        assertThat(明細.消費税額().円()).isEqualTo(160);
        assertThat(明細.品().単価().円()).isEqualTo(1080);
        assertThat(売上.明細().税込の合計().円()).isEqualTo(2160);
    }

    @Test
    void 標準税率と軽減税率の商品が混ざる注文は_行ごとに消費税を計算して足す() {
        商品がある("PD000001", "菓子", 税区分.内税, 税率区分.軽減税率);
        商品がある("PD000002", "雑貨", 税区分.内税, 税率区分.標準税率);
        when(税率一覧.税率(税率区分.軽減税率, 計上日)).thenReturn(new BigDecimal("0.08"));
        when(税率一覧.税率(税率区分.標準税率, 計上日)).thenReturn(new BigDecimal("0.10"));

        計上する(new EC売上の行(new 商品コード("PD000001"), 2, new 金額(2160)),
                new EC売上の行(new 商品コード("PD000002"), 1, new 金額(1100)));

        売上 売上 = 計上された売上();
        assertThat(売上.明細().消費税の合計().円()).isEqualTo(260);
        assertThat(売上.明細().税込の合計().円()).isEqualTo(3260);
        assertThat(売上.明細().金額の合計().円()).isEqualTo(3260);
    }

    @Test
    void 非課税の商品は_消費税を0にする() {
        商品がある("PD000003", "切手", 税区分.非課税, 税率区分.非課税);
        when(税率一覧.税率(any(税率区分.class), any(LocalDate.class))).thenReturn(BigDecimal.ZERO);

        計上する(new EC売上の行(new 商品コード("PD000003"), 1, new 金額(500)));

        売上 売上 = 計上された売上();
        assertThat(売上.明細().明細().get(0).税区分()).isEqualTo(税区分.非課税);
        assertThat(売上.明細().消費税の合計().円()).isZero();
    }

    @Test
    void 割り切れない単価は四捨五入し_行の金額を正とする() {
        商品がある("PD000001", "菓子", 税区分.内税, 税率区分.軽減税率);
        when(税率一覧.税率(税率区分.軽減税率, 計上日)).thenReturn(new BigDecimal("0.08"));

        計上する(new EC売上の行(new 商品コード("PD000001"), 3, new 金額(1000)));

        売上明細 明細 = 計上された売上().明細().明細().get(0);
        assertThat(明細.品().単価().円()).isEqualTo(333);
        assertThat(明細.金額().円()).isEqualTo(1000);
    }
}
