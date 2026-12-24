package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.shared.仕入先の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.保管場所;
import org.springframework.stereotype.Service;

/**
 * 入荷の入力が、登録されている仕入先・入荷できる商品・選べる保管場所を指しているかを確かめる。
 */
@Service
public class 入荷の検査 {

    private final 商品リポジトリ 商品一覧;
    private final 入荷リポジトリ 入荷一覧;
    private final 仕入先の照会 仕入先一覧;

    public 入荷の検査(商品リポジトリ 商品一覧, 入荷リポジトリ 入荷一覧, 仕入先の照会 仕入先一覧) {
        this.商品一覧 = 商品一覧;
        this.入荷一覧 = 入荷一覧;
        this.仕入先一覧 = 仕入先一覧;
    }

    /** 入荷できる商品を返す。仕入先・商品・保管場所のどれかが違えば、業務ルール違反。 */
    public 入荷できる商品 確かめる(入荷の入力 入力) {
        if (!仕入先一覧.登録されている(入力.仕入先コード())) {
            throw new 業務ルール違反("仕入先を選んでください");
        }
        入荷できる商品 商品 = 商品一覧.入荷できる商品を探す(入力.商品コード())
                .orElseThrow(() -> new 業務ルール違反("商品が無いか、在庫を管理しない商品は入荷できません"));
        if (!入荷一覧.保管場所がある(new 保管場所(入力.保管場所コード()))) {
            throw new 業務ルール違反("保管場所を選んでください");
        }
        return 商品;
    }
}
