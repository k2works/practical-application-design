package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の存在の照会;
import com.example.salesmanagement.shared.顧客の販売の照会;
import org.springframework.stereotype.Component;

/** 提案の依頼が指す、顧客・商品・販売が実在し、販売がその顧客のものかを確かめる。他のコンテキストへは、窓口だけで問い合わせる。 */
@Component
public class 提案の依頼の確認 {

    private final 商品リポジトリ 商品一覧;
    private final 顧客の存在の照会 顧客の存在;
    private final 顧客の販売の照会 顧客の販売;

    public 提案の依頼の確認(商品リポジトリ 商品一覧, 顧客の存在の照会 顧客の存在, 顧客の販売の照会 顧客の販売) {
        this.商品一覧 = 商品一覧;
        this.顧客の存在 = 顧客の存在;
        this.顧客の販売 = 顧客の販売;
    }

    void 確かめる(提案の依頼 依頼) {
        if (!顧客の存在.存在する(依頼.顧客())) {
            throw new 業務ルール違反("顧客が見つかりません");
        }
        依頼.内容().商品().forEach(コード -> {
            if (商品一覧.商品名を探す(コード).isEmpty()) {
                throw new 業務ルール違反("商品 " + コード.値() + " が見つかりません");
            }
        });
        依頼.内容().販売番号().filter(番号 -> !顧客の販売.顧客の販売である(番号, 依頼.顧客())).ifPresent(番号 -> {
            throw new 業務ルール違反("その販売は、この顧客の販売ではありません");
        });
    }
}
