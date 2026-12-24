package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.sales.domain.売上;
import com.example.salesmanagement.sales.domain.売上の伝票;
import com.example.salesmanagement.sales.domain.売上の品;
import com.example.salesmanagement.sales.domain.売上明細;
import com.example.salesmanagement.sales.domain.売上明細の集まり;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.販路;
import java.util.ArrayList;
import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 店頭販売から売上を起こす（US-19）。店頭の計上日は、販売した日。
 */
@GuidedTour(rank = 80,
        description = "店頭販売から、別の集約である売上を作る。計上日は販売した日。")
@Service
public class 売上を起こす {

    public 売上 店頭販売から(店頭販売 販売, 店頭販売の記録先 記録先) {
        売上の伝票 伝票 = new 売上の伝票(
                販路.直営小売,
                販売.記録().販売日時().toLocalDate(),
                発生元の伝票.店頭販売(販売.番号().値()),
                販売.記録().担当者コード(),
                販売.付帯().顧客().orElse(null));
        List<売上明細> 明細 = new ArrayList<>();
        for (販売明細 一件 : 販売.明細()) {
            明細.add(売上の明細(明細.size() + 1, 記録先.明細().行のID(明細.size() + 1), 一件));
        }
        return new 売上(伝票, new 売上明細の集まり(明細));
    }

    private static 売上明細 売上の明細(int 行番号, long 元の明細ID, 販売明細 明細) {
        売上の品 品 = new 売上の品(
                明細.品().商品コード(), 明細.品().名称(), 明細.品().販売単位(), 明細.値付け().単価().金額());
        return new 売上明細(
                行番号, 元の明細ID, 品, 明細.個数(), 明細.金額(), 明細.値付け().税区分(), 明細.値付け().税率(), 明細.消費税額());
    }
}
