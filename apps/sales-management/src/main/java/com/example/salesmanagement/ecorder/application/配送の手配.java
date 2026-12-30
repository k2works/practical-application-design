package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC出荷;
import com.example.salesmanagement.ecorder.domain.EC出荷リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.配送方法;
import com.example.salesmanagement.ecorder.domain.配送方法の表;
import com.example.salesmanagement.ecorder.domain.配送番号;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.商品の温度帯の照会;
import com.example.salesmanagement.shared.売上の計上の窓口;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** EC 注文の配送の手配。商品の温度帯から配送方法を決め、出荷を記録する。取引は、呼ぶ側が持つ。 */
@Component
public class 配送の手配 {

    private final 商品の温度帯の照会 温度帯;
    private final EC出荷リポジトリ 出荷一覧;
    private final 売上の計上の窓口 売上;
    private final Clock 時計;
    private final 配送方法の表 表 = 配送方法の表.仮の表();

    public 配送の手配(商品の温度帯の照会 温度帯, EC出荷リポジトリ 出荷一覧, 売上の計上の窓口 売上, Clock 時計) {
        this.温度帯 = 温度帯;
        this.出荷一覧 = 出荷一覧;
        this.売上 = 売上;
        this.時計 = 時計;
    }

    public 配送方法 決める(EC引当の行の一覧 行) {
        return 表.決める(行, 温度帯);
    }

    /** 引当の段で、冷蔵と冷凍が混ざる注文を断る（G10 案 B。仮）。温度帯が分からない商品は、ここでは断らない。 */
    public void 混在を断る(EC引当の行の一覧 行) {
        表.混在を断る(行, 温度帯);
    }

    /** 出荷を記録し、同じ日付で売上を EC の販路で計上する（取引は呼ぶ側）。 */
    public void 出荷する(EC注文番号 注文, 配送方法 方法, 配送番号 番号, EC売上の行の一覧 売上の行) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        出荷一覧.記録する(new EC出荷(注文, 方法, 番号, 今));
        売上.出荷から計上する(注文.値(), 今.toLocalDate(), 売上の行);
    }
}
