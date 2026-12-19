package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.shared.金額;
import java.util.List;

/**
 * ギフトセットの詳細。参考原価は、原価が未登録の構成商品があると null。
 */
public record ギフトセットの詳細(
        商品 ギフト, int 版, List<ギフトセットの中身> 中身, 金額 参考原価, List<ギフトセットの版> 版の一覧) {

    public ギフトセットの詳細 {
        中身 = List.copyOf(中身);
        版の一覧 = List.copyOf(版の一覧);
    }
}
