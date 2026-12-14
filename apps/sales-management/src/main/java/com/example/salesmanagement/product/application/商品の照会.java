package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import java.time.Clock;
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
    private final Clock 時計;

    public 商品の照会(商品リポジトリ 商品一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
    }

    public 商品の一覧 店頭で販売できる商品を探す(String 名称の一部) {
        return 商品一覧.店頭で販売できる商品を探す(名称の一部, LocalDate.now(時計));
    }

    public Optional<商品> 商品コードで探す(商品コード 商品コード) {
        return 商品一覧.商品コードで探す(商品コード);
    }
}
