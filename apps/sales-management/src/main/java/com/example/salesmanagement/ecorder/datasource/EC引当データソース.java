package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.引当番号の一覧;
import org.springframework.stereotype.Repository;

/** EC 注文の引当のデータソース。追記だけを行う。 */
@Repository
public class EC引当データソース implements EC引当リポジトリ {

    private static final String 引当 = "引当";
    private static final String 取消 = "取消";

    private final EC引当Mapper mapper;
    private final 操作者の提供 操作者;

    public EC引当データソース(EC引当Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 記録する(EC注文番号 番号, 引当番号の一覧 引当番号) {
        引当番号.番号の並び().forEach(行 -> mapper.追記する(番号.値(), 行, 引当, 操作者.ログインID()));
    }

    @Override
    public 引当番号の一覧 持っている引当(EC注文番号 番号) {
        return new 引当番号の一覧(mapper.持っている引当(番号.値()));
    }

    @Override
    public void 戻した(EC注文番号 番号, 引当番号の一覧 引当番号) {
        引当番号.番号の並び().forEach(行 -> mapper.追記する(番号.値(), 行, 取消, 操作者.ログインID()));
    }
}
