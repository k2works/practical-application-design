package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.購買の実績;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 店頭販売の記録から、購買の条件に合う顧客を 1 本の SQL で調べる（ADR-017）。
 * 商品は、商品コードの一覧で受け取る。分類の展開は、商品を持つ側の窓口を使う proposal が済ませている。
 */
@Repository
public class 購買の条件データソース implements 購買の条件に合う顧客の照会 {

    private final 店頭販売Mapper mapper;

    public 購買の条件データソース(店頭販売Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 購買の実績の集まり 照会する(購買の条件 条件) {
        List<String> 買った = 条件.買った商品() == null ? null : 値(条件.買った商品());
        List<String> ギフト = 値(条件.ギフトの商品());
        // 商品が 1 つも無い条件は、合う顧客がいない（SQL の IN は空にできない）
        if (買った != null && 買った.isEmpty() || 条件.ギフト実績() == ギフト実績の指定.あり && ギフト.isEmpty()) {
            return 購買の実績の集まり.空();
        }
        return new 購買の実績の集まり(mapper.購買の条件に合う顧客(条件, 買った, ギフト).stream()
                .map(行 -> new 購買の実績(new 顧客番号(行.顧客コード()), 行.最終購入日(), 行.来店回数()))
                .toList());
    }

    private static List<String> 値(商品コードの一覧 一覧) {
        return 一覧.コード().stream().map(商品コード::値).toList();
    }
}
