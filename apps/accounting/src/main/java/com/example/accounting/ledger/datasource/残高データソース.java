package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.残高の増減;
import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.決算期;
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
    public 科目の増減の一覧 期間の増減(照会する期間 期間) {
        return 合計する(期間.年度(), 期間.最初().値(), 期間.最後().値());
    }

    @Override
    public 科目の増減の一覧 期間より前の増減(照会する期間 期間) {
        return 合計する(期間.年度(), 1, 期間.最初().値() - 1);
    }

    @Override
    public void 増減を足す(残高の増減 増減, 操作者 操作者) {
        増減の行.増減から作る(増減).forEach(行 -> mapper.足す(行, 操作者.ログインID()));
    }

    private 科目の増減の一覧 合計する(決算期 年度, int 最初の月度, int 最後の月度) {
        return new 科目の増減の一覧(mapper.合計する(年度.値(), 最初の月度, 最後の月度).stream()
                .map(科目の合計の行::増減にする).toList());
    }
}
