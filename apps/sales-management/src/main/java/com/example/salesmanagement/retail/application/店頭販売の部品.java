package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.retail.domain.消費税率リポジトリ;
import com.example.salesmanagement.retail.domain.販売の組み立て;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ドメインのサービスは、フレームワークの印を持たないため、ここで組み立てる。
 */
@MustSee(topic = MustSee.題材.アーキテクチャ,
        description = "ドメインのサービスはフレームワークを知らない。組み立てる役は、外の層が持つ。")
@Configuration
public class 店頭販売の部品 {

    @Bean
    販売の組み立て 販売の組み立て(商品リポジトリ 商品一覧, 消費税率リポジトリ 税率一覧) {
        return new 販売の組み立て(商品一覧, 税率一覧);
    }
}
