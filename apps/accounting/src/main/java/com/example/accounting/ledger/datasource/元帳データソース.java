package com.example.accounting.ledger.datasource;

import com.example.accounting.ledger.domain.元帳の参照;
import com.example.accounting.ledger.domain.元帳の動きの一覧;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.科目の増減;
import org.springframework.stereotype.Repository;

/**
 * 総勘定元帳のデータソース。
 */
@Repository
public class 元帳データソース implements 元帳の参照 {

    private final 元帳Mapper mapper;

    public 元帳データソース(元帳Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 科目の増減 期間より前の増減(照会する期間 期間, 元帳の条件 条件) {
        return mapper.前の合計(元帳の抽出条件.条件から作る(期間, 条件)).増減にする();
    }

    @Override
    public 元帳の動きの一覧 期間の動き(照会する期間 期間, 元帳の条件 条件) {
        return new 元帳の動きの一覧(mapper.動き(元帳の抽出条件.条件から作る(期間, 条件)).stream().map(元帳の動きの行::動きにする).toList());
    }
}
