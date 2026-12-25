package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 受注のデータソース。 */
@Repository
public class 受注データソース implements 受注リポジトリ {

    private static final String 受注の採番コード = "ORDER";

    private final 受注Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 受注データソース(受注Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 受注番号 受注番号を採番する(LocalDate 受注日) {
        return new 受注番号(発番.発番する(受注の採番コード, 受注日));
    }

    @Override
    public void 登録する(受注 受注) {
        String 登録者 = 操作者.ログインID();
        mapper.受注を登録する(受注, 登録者);
        受注.明細().値().forEach(明細 -> mapper.明細を登録する(受注, 明細, 登録者));
    }
}
