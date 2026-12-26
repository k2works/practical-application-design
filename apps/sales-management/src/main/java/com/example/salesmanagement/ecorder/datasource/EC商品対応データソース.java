package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC商品コード;
import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC商品対応の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** EC 商品対応のデータソース。追記だけを行い、EC 商品コードごとに新しい行を現在の対応にする。 */
@Repository
public class EC商品対応データソース implements EC商品対応リポジトリ {

    private final EC商品対応Mapper mapper;
    private final 操作者の提供 操作者;

    public EC商品対応データソース(EC商品対応Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public EC商品対応の一覧 現在の対応() {
        return new EC商品対応の一覧(mapper.現在の対応().stream().collect(Collectors.toMap(
                行 -> new EC商品コード(行.EC商品コード()), 行 -> new 商品コード(行.商品コード()))));
    }

    @Override
    public void 対応を登録する(EC商品コード EC商品, 商品コード 商品) {
        mapper.登録する(EC商品.値(), 商品.値(), 操作者.ログインID());
    }
}
