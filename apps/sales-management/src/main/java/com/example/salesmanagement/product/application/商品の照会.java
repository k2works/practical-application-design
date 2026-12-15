package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品を参照する。
 */
@Service
@Transactional(readOnly = true)
public class 商品の照会 {

    private final 商品リポジトリ 商品一覧;

    public 商品の照会(商品リポジトリ 商品一覧) {
        this.商品一覧 = 商品一覧;
    }

    /** 指定日に店頭で販売できる商品。「今日」は呼び出し側が 1 回だけ求めて渡す。 */
    public 商品の一覧 店頭で販売できる商品を探す(String 名称の一部, LocalDate 指定日) {
        return 商品一覧.店頭で販売できる商品を探す(名称の一部, 指定日);
    }

    /** 管理の一覧。販売終了の商品も含む。 */
    public 商品の一覧 一覧する(String 名称の一部) {
        return 商品一覧.名称で探す(名称の一部);
    }

    public Optional<商品> 商品コードで探す(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード);
    }
}
