package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.stock.domain.期限の通知;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 期限の閾値と通知の履歴のデータソース。通知は追記だけ。
 */
@Repository
public class 期限通知データソース implements 期限通知リポジトリ {

    private final 期限通知Mapper mapper;
    private final 操作者の提供 操作者;

    public 期限通知データソース(期限通知Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 期限の閾値の設定 閾値を読む() {
        Map<温度帯, Integer> 日数 = new EnumMap<>(温度帯.class);
        mapper.閾値を読む().forEach(行 -> 日数.put(温度帯.valueOf(行.温度帯()), 行.閾値日数()));
        return new 期限の閾値の設定(日数);
    }

    @Override
    public boolean 追記する(期限の通知 通知) {
        try {
            return mapper.通知を追記する(new 通知の行(
                    通知.ロット().商品().値(), 通知.ロット().ロット().値(), 通知.状態().name(), 通知.通知日()),
                    操作者.ログインID()) == 1;
        } catch (DuplicateKeyException _) {
            // 同時に流れた別のジョブが、先に同じ通知を書いた。通知は 1 件に保たれている。
            return false;
        }
    }
}
