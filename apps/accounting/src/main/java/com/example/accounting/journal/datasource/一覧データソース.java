package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.訂正の印;
import com.example.accounting.journal.domain.一覧の仕訳;
import com.example.accounting.journal.domain.一覧の明細一覧;
import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳区分;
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
        return 読む(条件, 0, null);
    }

    @Override
    public 仕訳一覧 一覧(一覧の条件 条件, int 飛ばす数, int 件数) {
        return 読む(条件, 飛ばす数, 件数);
    }

    @Override
    public int 件数(一覧の条件 条件) {
        return mapper.件数(一覧の抽出条件.条件から作る(条件));
    }

    @Override
    public 一覧の明細一覧 明細(一覧の条件 条件) {
        return new 一覧の明細一覧(mapper.明細(一覧の抽出条件.条件から作る(条件)).stream().map(出力の行::明細にする).toList());
    }

    private 仕訳一覧 読む(一覧の条件 条件, int 飛ばす数, Integer 件数) {
        return new 仕訳一覧(mapper.一覧(一覧の抽出条件.条件から作る(条件), 飛ばす数, 件数)
                .stream().map(一覧データソース::仕訳にする).toList());
    }

    private static 一覧の仕訳 仕訳にする(一覧の行 行) {
        return new 一覧の仕訳(new 仕訳ID(行.id()), Optional.ofNullable(行.journalNumber()), 行.entryDate(),
                行.description(), 仕訳区分.valueOf(行.category()), 行.debit(), 行.credit(),
                new 訂正の印(行.red(), 行.black(), 行.corrected()));
    }
}
