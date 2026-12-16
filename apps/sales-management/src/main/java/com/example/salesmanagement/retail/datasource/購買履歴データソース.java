package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.購買の記録;
import com.example.salesmanagement.shared.購買履歴;
import com.example.salesmanagement.shared.購買履歴の照会;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Repository;

/** 店頭販売の明細から、顧客の購買履歴を作る。 */
@Repository
public class 購買履歴データソース implements 購買履歴の照会 {

    private final 店頭販売Mapper mapper;

    public 購買履歴データソース(店頭販売Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 購買履歴 照会する(顧客番号 顧客番号, int 件数) {
        return new 購買履歴(mapper.購買履歴(顧客番号.値(), 件数).stream()
                .map(行 -> new 購買の記録(行.販売日(), 行.商品名(), 数量の表示(行), 行.金額(), 行.取消()))
                .toList());
    }

    @Override
    public boolean 初回である(顧客番号 顧客番号) {
        return !mapper.有効な購買がある(顧客番号.値());
    }

    private static String 数量の表示(購買の行 行) {
        return 行.数量().stripTrailingZeros().toPlainString() + " " + 行.単位();
    }
}
