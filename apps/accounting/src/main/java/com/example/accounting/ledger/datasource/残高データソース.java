package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.残高の増減;
import com.example.accounting.ledger.domain.残高リポジトリ;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

/**
 * 月次の残高のデータソース。
 */
@Repository
public class 残高データソース implements 残高リポジトリ {

    /** 桁を超えたときの SQLSTATE。PostgreSQL は 22003、H2 は 22001 を返す。 */
    private static final Set<String> 桁あふれ = Set.of("22003", "22001");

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
        return 一覧にする(mapper.前の合計(期間.年度().値(), 期間.最初().値()));
    }

    @Override
    public void 増減を足す(残高の増減 増減, 操作者 操作者) {
        足す(増減, 行 -> mapper.足す(行, 操作者.ログインID()));
    }

    @Override
    public void 月初残高に足す(残高の増減 増減, 操作者 操作者) {
        足す(増減, 行 -> mapper.月初に足す(行, 操作者.ログインID()));
    }

    @Override
    public void 残高を確定する(会計期間ID 期間, 操作者 操作者) {
        int 年度 = 期間.決算期().値();
        int 月度 = 期間.月度().値();
        mapper.前の月の行を足す(年度, 月度, 操作者.ログインID());
        mapper.月初を確定する(年度, 月度, 操作者.ログインID());
        mapper.月末を確定する(年度, 月度);
    }

    private static void 足す(残高の増減 増減, Consumer<増減の行> 書き込み) {
        try {
            増減の行.増減から作る(増減).forEach(書き込み);
        } catch (DataIntegrityViolationException e) {
            if (桁を超えた(e)) {
                throw new 業務ルール違反("残高が、記録できる大きさ（15 桁）を超えます。金額を確かめてください。", e);
            }
            throw e;
        }
    }

    private static boolean 桁を超えた(DataIntegrityViolationException e) {
        return e.getMostSpecificCause() instanceof SQLException 原因 && 桁あふれ.contains(原因.getSQLState());
    }

    private 科目の増減の一覧 合計する(決算期 年度, int 最初の月度, int 最後の月度) {
        return 一覧にする(mapper.合計する(年度.値(), 最初の月度, 最後の月度));
    }

    private static 科目の増減の一覧 一覧にする(List<科目の合計の行> 行) {
        return new 科目の増減の一覧(行.stream().map(科目の合計の行::増減にする).toList());
    }
}
