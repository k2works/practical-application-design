package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.shared.顧客番号の一覧;
import java.util.List;
import org.springframework.stereotype.Repository;

/**
 * 店頭販売の記録から、購買の条件に合う顧客を 1 本の SQL で調べる（ADR-017）。
 * 商品分類の条件は、product の窓口で商品の一覧に展開して SQL へ渡す（product の表は読まない）。
 */
@Repository
public class 購買の条件データソース implements 購買の条件に合う顧客の照会 {

    /** ギフト実績の対象の商品分類。ギフトセット（IT10 Q26）。 */
    static final String ギフトの分類 = "GIFT";

    private final 店頭販売Mapper mapper;
    private final 分類の商品の照会 分類の商品;

    public 購買の条件データソース(店頭販売Mapper mapper, 分類の商品の照会 分類の商品) {
        this.mapper = mapper;
        this.分類の商品 = 分類の商品;
    }

    @Override
    public 顧客番号の一覧 照会する(購買の条件 条件) {
        List<String> 分類 = 条件.商品分類コード() == null ? null : 商品(条件.商品分類コード());
        List<String> ギフト = 条件.ギフト実績() == ギフト実績の指定.問わない ? List.of() : 商品(ギフトの分類);
        if (分類 != null && 分類.isEmpty() || 条件.ギフト実績() == ギフト実績の指定.あり && ギフト.isEmpty()) {
            return 顧客番号の一覧.空();
        }
        return new 顧客番号の一覧(mapper.購買の条件に合う顧客(条件, 分類, ギフト).stream().map(顧客番号::new).toList());
    }

    private List<String> 商品(String 分類コード) {
        return 分類の商品.商品(分類コード).コード().stream().map(商品コード::値).toList();
    }
}
