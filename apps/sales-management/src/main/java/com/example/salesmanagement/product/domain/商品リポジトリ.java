package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 商品の保管庫。
 */
@Repository
public interface 商品リポジトリ {

    商品コード 商品コードを採番する();

    void 登録する(商品 商品);

    Optional<商品> 商品コードで探す(商品コード 商品コード);

    /** 指定日に店頭で販売できる商品を、名称か読みの一部で探す。 */
    商品の一覧 店頭で販売できる商品を探す(String 名称の一部, LocalDate 指定日);
}
