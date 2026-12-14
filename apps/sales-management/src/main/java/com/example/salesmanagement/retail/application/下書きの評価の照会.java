package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの評価;
import com.example.salesmanagement.retail.domain.消費税率リポジトリ;
import com.example.salesmanagement.retail.domain.販売の組み立て;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 下書きを評価する。何も記録しない。
 */
@Service
@Transactional(readOnly = true)
public class 下書きの評価の照会 {

    private final 販売の組み立て 組み立て;
    private final Clock 時計;

    public 下書きの評価の照会(商品リポジトリ 商品一覧, 消費税率リポジトリ 税率一覧, Clock 時計) {
        this.組み立て = new 販売の組み立て(商品一覧, 税率一覧);
        this.時計 = 時計;
    }

    public 下書きの評価 評価する(下書き 下書き) {
        return 組み立て.評価する(下書き, LocalDate.now(時計));
    }
}
