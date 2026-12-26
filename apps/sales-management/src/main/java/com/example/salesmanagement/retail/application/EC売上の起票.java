package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.消費税率リポジトリ;
import com.example.salesmanagement.sales.domain.売上;
import com.example.salesmanagement.sales.domain.売上の伝票;
import com.example.salesmanagement.sales.domain.売上の品;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.売上明細;
import com.example.salesmanagement.sales.domain.売上明細の集まり;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.sales.domain.発生元の伝票種別;
import com.example.salesmanagement.shared.EC売上の行;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.売上に使う商品;
import com.example.salesmanagement.shared.売上に使う商品の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.売上の計上の窓口;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * EC 注文の出荷から、売上を EC の販路で起こして計上する（US-39。店頭の売上の起こし方と同じ集約を使う）。
 * 売上は EC 基盤の製品に依存しない形で、自社の商品の税と円未満の丸め方で数える。顧客番号は書かない（G5）。
 * 呼ぶ側（EC 出荷の記録）の取引の中で行う。
 */
@Component
public class EC売上の起票 implements 売上の計上の窓口 {

    /** H23 の仮の決め。税抜に切り替えるときは、ここだけを変える。 */
    private static final ECの金額の定義 定義 = ECの金額の定義.税込;

    private final 売上に使う商品の照会 商品一覧;
    private final 消費税率リポジトリ 税率一覧;
    private final 売上リポジトリ 売上一覧;
    private final 操作者の提供 操作者;

    public EC売上の起票(売上に使う商品の照会 商品一覧, 消費税率リポジトリ 税率一覧, 売上リポジトリ 売上一覧, 操作者の提供 操作者) {
        this.商品一覧 = 商品一覧;
        this.税率一覧 = 税率一覧;
        this.売上一覧 = 売上一覧;
        this.操作者 = 操作者;
    }

    @Override
    public void 出荷から計上する(String 注文番号, LocalDate 計上日, EC売上の行の一覧 行) {
        List<売上明細> 明細 = new ArrayList<>();
        行.行().forEach(一行 -> 明細.add(明細にする(明細.size() + 1, 一行, 計上日)));
        売上の伝票 伝票 = new 売上の伝票(
                販路.EC, 計上日, new 発生元の伝票(発生元の伝票種別.出荷, 注文番号), 操作者.社員コード(), null);
        売上一覧.計上する(new 売上(伝票, new 売上明細の集まり(明細)));
    }

    private 売上明細 明細にする(int 行番号, EC売上の行 行, LocalDate 計上日) {
        売上に使う商品 商品 = 商品一覧.商品(行.商品())
                .orElseThrow(() -> new 業務ルール違反("商品コード " + 行.商品().値() + " が見つからないので、売上を計上できません"));
        税区分 区分 = 商品.税区分() == 税区分.非課税 ? 税区分.非課税 : 定義.課税の税区分();
        BigDecimal 税率 = 税率一覧.税率(商品.税率区分(), 計上日);
        売上の品 品 = new 売上の品(行.商品(), 商品.名称(), 商品.販売単位(), 単価(行));
        return new 売上明細(行番号, null, 品, 行.数量(), 行.金額(), 区分, 税率, 区分.消費税(行.金額(), 税率, 商品.丸め方()));
    }

    /** 行の金額 ÷ 数量。割り切れないときは四捨五入する（行の金額が正）。 */
    private static 金額 単価(EC売上の行 行) {
        return new 金額(BigDecimal.valueOf(行.金額().円())
                .divide(BigDecimal.valueOf(行.数量()), 0, RoundingMode.HALF_UP).longValueExact());
    }
}
