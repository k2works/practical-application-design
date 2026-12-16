package com.example.salesmanagement.architecture.sample.direction.retail.domain;

import com.example.salesmanagement.architecture.sample.direction.product.domain.商品;

/** 店頭販売が商品の domain を直接使う。決めた向きなので、違反にならない。 */
public class 店頭販売 {
    public 商品 商品;
}
