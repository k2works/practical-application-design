package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.残高の増減;
import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.shared.操作者;
import org.springframework.stereotype.Repository;

/**
 * 月次の残高のデータソース。
 */
@Repository
public class 残高データソース implements 残高リポジトリ {

    private final 残高Mapper mapper;

    public 残高データソース(残高Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void 増減を足す(残高の増減 増減, 操作者 操作者) {
        増減の行.増減から作る(増減).forEach(行 -> mapper.足す(行, 操作者.ログインID()));
    }
}
