package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.domain.商品区分;
import java.util.Arrays;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 商品登録の画面の選択肢 1 つ。選べる商品区分を、空白で区切って持つ。
 */
public record 選択肢(String 値, String 商品区分一覧) {

    static 選択肢 of(String 値, Predicate<商品区分> 扱える) {
        return new 選択肢(値, Arrays.stream(商品区分.values())
                .filter(商品区分::単品で登録する)
                .filter(扱える)
                .map(商品区分::name)
                .collect(Collectors.joining(" ")));
    }
}
