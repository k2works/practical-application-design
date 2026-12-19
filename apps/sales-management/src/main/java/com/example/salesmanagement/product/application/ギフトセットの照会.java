package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ギフトセットの一覧と、構成商品の候補を答える（US-05）。
 */
@Service
@Transactional(readOnly = true)
public class ギフトセットの照会 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;

    public ギフトセットの照会(商品リポジトリ 商品一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
    }

    public List<ギフトセットの表示> 一覧する() {
        return 商品一覧.ギフトセットを探す().商品().stream()
                .map(商品 -> new ギフトセットの表示(商品, 内訳(商品.商品コード())))
                .toList();
    }

    private List<String> 内訳(商品コード ギフト商品コード) {
        return 商品一覧.今の構成を探す(ギフト商品コード).orElseThrow().内訳().明細().stream()
                .map(明細 -> 商品一覧.商品名を探す(明細.構成商品コード()).orElseThrow() + " × " + 明細.数量())
                .toList();
    }

    public 商品の一覧 構成商品の候補() {
        return 商品一覧.構成商品の候補を探す(LocalDate.now(時計));
    }
}
