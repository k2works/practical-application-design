package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC注文番号の一覧;
import com.example.salesmanagement.ecorder.domain.配送依頼出力リポジトリ;
import com.example.salesmanagement.shared.操作者の提供;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Repository;

/** 配送依頼の出力のデータソース。追記だけを行う。 */
@Repository
public class 配送依頼出力データソース implements 配送依頼出力リポジトリ {

    private final 配送依頼出力Mapper mapper;
    private final 操作者の提供 操作者;
    private final Clock 時計;

    public 配送依頼出力データソース(配送依頼出力Mapper mapper, 操作者の提供 操作者, Clock 時計) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.時計 = 時計;
    }

    @Override
    public EC注文番号の一覧 出力済み(List<EC注文番号> 注文) {
        if (注文.isEmpty()) {
            return new EC注文番号の一覧(List.of());
        }
        return new EC注文番号の一覧(mapper.出力済み(注文.stream().map(EC注文番号::値).toList()).stream()
                .map(EC注文番号::new).toList());
    }

    @Override
    public void 記録する(List<EC注文番号> 注文) {
        String ログインID = 操作者.ログインID();
        LocalDateTime 出力日時 = LocalDateTime.now(時計);
        注文.forEach(番号 -> mapper.追記する(番号.値(), 出力日時, ログインID));
    }
}
