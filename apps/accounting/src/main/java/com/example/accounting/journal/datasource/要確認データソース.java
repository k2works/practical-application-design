package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.要確認の仕訳;
import com.example.accounting.journal.domain.要確認の仕訳の一覧;
import com.example.accounting.journal.domain.要確認の仕訳の参照;
import com.example.accounting.journal.domain.要確認の区分;
import com.example.accounting.period.domain.期間;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 要確認の仕訳のデータソース。 */
@Repository
public class 要確認データソース implements 要確認の仕訳の参照 {

    private final 要確認Mapper mapper;

    public 要確認データソース(要確認Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 要確認の仕訳の一覧 要確認の仕訳(期間 起票日の範囲) {
        return new 要確認の仕訳の一覧(mapper.要確認の仕訳(起票日の範囲.開始日(), 起票日の範囲.終了日()).stream()
                .map(行 -> new 要確認の仕訳(要確認の区分.valueOf(行.kind()), new 仕訳ID(行.journalId()),
                        行.journalNumber(), 行.entryDate(), 行.amount(),
                        Optional.ofNullable(行.correctedAmount()), 行.note()))
                .toList());
    }
}
