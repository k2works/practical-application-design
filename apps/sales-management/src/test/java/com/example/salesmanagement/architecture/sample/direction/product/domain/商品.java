package com.example.salesmanagement.architecture.sample.direction.product.domain;

import com.example.salesmanagement.architecture.sample.direction.customer.domain.顧客;

/** 商品が顧客の domain を直接使う。決めていない向きなので、違反になる。 */
public class 商品 {
    public 顧客 顧客;
}
