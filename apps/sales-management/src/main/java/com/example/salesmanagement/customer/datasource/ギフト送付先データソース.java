package com.example.salesmanagement.customer.datasource;

import com.example.salesmanagement.customer.domain.ギフト送付先;
import com.example.salesmanagement.customer.domain.ギフト送付先の集まり;
import com.example.salesmanagement.customer.domain.ギフト送付先リポジトリ;
import com.example.salesmanagement.customer.domain.住所;
import com.example.salesmanagement.customer.domain.宛名;
import com.example.salesmanagement.customer.domain.電話番号;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Repository;

/** ギフト送付先を、出荷先マスタに持つ。 */
@Repository
public class ギフト送付先データソース implements ギフト送付先リポジトリ {

    private final 出荷先Mapper mapper;
    private final 操作者の提供 操作者;

    public ギフト送付先データソース(出荷先Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public ギフト送付先の集まり 顧客の送付先(顧客番号 顧客) {
        return new ギフト送付先の集まり(mapper.顧客の送付先(顧客.値()).stream()
                .map(行 -> new ギフト送付先(行.番号(), new 宛名(行.宛名()), new 住所(行.住所()),
                        new 電話番号(行.電話番号()), 行.有効()))
                .toList());
    }

    @Override
    public boolean 足す(顧客番号 顧客, 宛名 宛名, 住所 住所, 電話番号 電話) {
        return mapper.足す(顧客.値(), new 出荷先の行(0, 宛名.値(), 住所.値(), 電話.値(), true), 操作者.ログインID(),
                ギフト送付先の集まり.上限) > 0;
    }

    @Override
    public boolean 直す(顧客番号 顧客, int 番号, ギフト送付先 内容) {
        出荷先の行 行 = new 出荷先の行(番号, 内容.宛名().値(), 内容.住所().値(), 内容.電話番号().値(), true);
        return mapper.直す(顧客.値(), 行, 操作者.ログインID()) > 0;
    }

    @Override
    public boolean 戻す(顧客番号 顧客, int 番号) {
        return mapper.戻す(顧客.値(), 番号, 操作者.ログインID(), ギフト送付先の集まり.上限) > 0;
    }

    @Override
    public boolean 無効にする(顧客番号 顧客, int 番号) {
        return mapper.無効にする(顧客.値(), 番号, 操作者.ログインID()) > 0;
    }
}
