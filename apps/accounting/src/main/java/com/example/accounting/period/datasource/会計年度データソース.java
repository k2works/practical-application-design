package com.example.accounting.period.datasource;

import com.example.accounting.period.domain.会計年度;
import com.example.accounting.period.domain.会計年度の一覧;
import com.example.accounting.period.domain.会計年度の重複;
import com.example.accounting.period.domain.会計年度リポジトリ;
import com.example.accounting.period.domain.会計年度状態;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.決算期;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 会計年度のデータソース。
 */
@Repository
public class 会計年度データソース implements 会計年度リポジトリ {

    private final 会計カレンダーMapper mapper;

    public 会計年度データソース(会計カレンダーMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 会計年度の一覧 すべての年度() {
        return new 会計年度の一覧(mapper.すべての年度().stream().map(会計年度データソース::年度にする).toList());
    }

    @Override
    public void 新しい年度を残す(会計年度 年度, 操作者 操作者) {
        try {
            mapper.年度を足す(new 会計年度の行(年度.番号().値(),
                    年度.範囲().開始日(), 年度.範囲().終了日(), 年度.状態().name()), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 会計年度の重複(年度.番号(), e);
        }
    }

    private static 会計年度 年度にする(会計年度の行 行) {
        return new 会計年度(new 決算期(行.決算期()),
                new 期間(行.開始日(), 行.終了日()), 会計年度状態.valueOf(行.会計年度状態()));
    }
}
