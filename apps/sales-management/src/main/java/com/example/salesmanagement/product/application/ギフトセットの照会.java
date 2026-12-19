package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.ギフトセット構成;
import com.example.salesmanagement.product.domain.原価の一覧;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.構成の原価;
import com.example.salesmanagement.product.domain.構成の履歴;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
                .map(商品 -> new ギフトセットの表示(商品, 内訳(商品一覧.今の構成を探す(商品.商品コード()).orElseThrow())))
                .toList();
    }

    private List<String> 内訳(ギフトセット構成 構成) {
        return 構成.内訳().明細().stream()
                .map(明細 -> 商品一覧.商品名を探す(明細.構成商品コード()).orElseThrow() + " × " + 明細.数量())
                .toList();
    }

    /** ギフトセットでない商品コードには、答えない。 */
    public Optional<ギフトセットの詳細> 詳細(商品コード ギフト商品コード) {
        構成の履歴 履歴 = 商品一覧.構成の履歴を探す(ギフト商品コード);
        return 履歴.今の構成().map(今 -> {
            List<ギフトセットの中身> 中身 = 中身(今);
            return new ギフトセットの詳細(
                    商品一覧.商品コードで探す(ギフト商品コード).orElseThrow(), 今.版(), 中身, 参考原価(中身),
                    履歴.版の一覧().stream().map(版 -> new ギフトセットの版(版.版(), 内訳(版))).toList());
        });
    }

    private List<ギフトセットの中身> 中身(ギフトセット構成 構成) {
        LocalDate 今日 = LocalDate.now(時計);
        return 構成.内訳().明細().stream()
                .map(明細 -> {
                    商品 構成商品 = 商品一覧.商品コードで探す(明細.構成商品コード()).orElseThrow();
                    return new ギフトセットの中身(構成商品, 明細.数量(), 構成商品.販売終了した(今日));
                })
                .toList();
    }

    private static 金額 参考原価(List<ギフトセットの中身> 中身) {
        return new 原価の一覧(中身.stream()
                        .map(行 -> new 構成の原価(行.構成商品().内容().規格と原価().原価(), 行.数量()))
                        .toList())
                .参考原価()
                .orElse(null);
    }

    public 商品の一覧 構成商品の候補() {
        return 商品一覧.構成商品の候補を探す(LocalDate.now(時計));
    }
}
