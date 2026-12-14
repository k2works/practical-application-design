package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.販路;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品を登録する。
 */
@Service
public class 商品の登録 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;

    public 商品の登録(商品リポジトリ 商品一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
    }

    /** 店頭の単価は、登録した日から適用する（US-02 の最小限）。 */
    @Transactional
    public 商品 登録する(商品の内容 内容, 単価 店頭の単価) {
        販路別販売条件 条件 = new 販路別販売条件(販路.直営小売, 店頭の単価, LocalDate.now(時計));
        商品 商品 = new 商品(商品一覧.商品コードを採番する(), 内容, new 販売条件の履歴(条件));
        商品一覧.登録する(商品);
        return 商品;
    }
}
