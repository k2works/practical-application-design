package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.一覧の仕訳;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の状態;
import com.example.accounting.journal.domain.仕訳一覧;
import com.example.accounting.journal.domain.仕訳一覧の参照;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 仕訳一覧のデータソース。
 */
@Repository
public class 一覧データソース implements 仕訳一覧の参照 {

    private final 一覧Mapper mapper;

    public 一覧データソース(一覧Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 仕訳一覧 一覧(一覧の条件 条件) {
        return new 仕訳一覧(mapper.一覧(条件.開始日().orElse(null), 条件.終了日().orElse(null),
                        条件.状態().map(仕訳の状態::name).orElse(null))
                .stream().map(一覧データソース::仕訳にする).toList());
    }

    private static 一覧の仕訳 仕訳にする(一覧の行 行) {
        return new 一覧の仕訳(new 仕訳ID(行.id()), Optional.ofNullable(行.journalNumber()), 行.entryDate(),
                行.description(), 行.debit(), 行.credit());
    }
}
