package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC注文番号の一覧;
import com.example.salesmanagement.ecorder.domain.名寄せの履歴;
import com.example.salesmanagement.ecorder.domain.解除の理由;
import com.example.salesmanagement.ecorder.domain.名寄せの種類;
import com.example.salesmanagement.ecorder.domain.名寄せの行;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.ecorder.domain.顧客番号の一覧;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 名寄せのデータソース。追記だけを行い、いまの統合先は履歴の最後の行から導く。 */
@Repository
public class 名寄せデータソース implements 名寄せリポジトリ {

    private final 名寄せMapper mapper;
    private final 操作者の提供 操作者;

    public 名寄せデータソース(名寄せMapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 名寄せの履歴 履歴(EC注文番号 注文) {
        return new 名寄せの履歴(mapper.履歴を探す(注文.値()).stream()
                .map(行 -> new 名寄せの行(new EC注文番号(行.注文番号()), new 顧客番号(行.顧客番号()), 名寄せの種類.valueOf(行.種類()),
                        Optional.ofNullable(行.理由()).map(解除の理由::new)))
                .toList());
    }

    @Override
    public void 追記する(名寄せの行 行) {
        mapper.追記する(new 名寄せの追記(行.注文().値(), 行.顧客().値(), 行.種類().name(),
                行.理由().map(解除の理由::値).orElse(null), 操作者.ログインID()));
    }

    @Override
    public EC注文番号の一覧 統合している注文(顧客番号 顧客) {
        return new EC注文番号の一覧(mapper.統合している注文番号(顧客.値()).stream().map(EC注文番号::new).toList());
    }

    @Override
    public 顧客番号の一覧 メールが一致する統合済みの顧客(String メール) {
        return new 顧客番号の一覧(mapper.メールが一致する統合済みの顧客(メール).stream().map(顧客番号::new).toList());
    }
}
