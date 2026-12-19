package com.example.salesmanagement.product.application;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品をまとめて登録する（US-06）。規則と監査は、1 件ずつの登録と同じ。
 */
@Service
public class 商品の一括登録 {

    private final 商品の登録 登録;

    public 商品の一括登録(商品の登録 登録) {
        this.登録 = 登録;
    }

    /** 全部の行を 1 つの取引で登録し、件数を返す。1 行でも誤りがあれば、何も登録しない。 */
    @Transactional
    public int 登録する(List<取込の商品> 商品一覧) {
        商品一覧.forEach(this::一件を登録する);
        return 商品一覧.size();
    }

    private void 一件を登録する(取込の商品 商品) {
        try {
            登録.登録する(商品.内容(), 商品.店頭の単価());
        } catch (業務ルール違反 e) {
            業務ルール違反 違反 = new 業務ルール違反(商品.行番号() + " 行目: " + e.getMessage());
            違反.initCause(e);
            throw 違反;
        }
    }
}
