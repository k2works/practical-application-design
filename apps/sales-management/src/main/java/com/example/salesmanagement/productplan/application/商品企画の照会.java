package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画の一覧;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.productplan.domain.紐づいたロットの一覧;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品企画の一覧と詳細（US-27）。読むだけ。
 */
@Service
public class 商品企画の照会 {

    private final 商品企画リポジトリ 企画一覧;
    private final 企画の紐づけリポジトリ 紐づけ;

    public 商品企画の照会(商品企画リポジトリ 企画一覧, 企画の紐づけリポジトリ 紐づけ) {
        this.企画一覧 = 企画一覧;
        this.紐づけ = 紐づけ;
    }

    /** 企画に紐づいたロット（残数と期限は、いまの値）。 */
    @Transactional(readOnly = true)
    public 紐づいたロットの一覧 ロット(String 番号) {
        return 紐づけ.紐づいたロット(new 企画番号(番号));
    }

    @Transactional(readOnly = true)
    public 商品企画の一覧 一覧() {
        return 企画一覧.一覧();
    }

    @Transactional(readOnly = true)
    public Optional<商品企画> 探す(String 番号) {
        return 企画一覧.探す(new 企画番号(番号));
    }
}
