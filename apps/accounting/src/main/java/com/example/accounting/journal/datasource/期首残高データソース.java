package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.期首残高リポジトリ;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 期首残高の仕訳のデータソース。
 */
@Repository
public class 期首残高データソース implements 期首残高リポジトリ {

    private final 期首残高Mapper mapper;

    public 期首残高データソース(期首残高Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<仕訳ID> 有効な仕訳() {
        return Optional.ofNullable(mapper.有効な仕訳()).map(仕訳ID::new);
    }

    @Override
    public Optional<仕訳ID> 要求で探す(保存要求ID 要求) {
        return Optional.ofNullable(mapper.要求で探す(要求.値())).map(仕訳ID::new);
    }

    @Override
    public boolean 期首残高である(仕訳ID 番号) {
        return mapper.件数(番号.値()) > 0;
    }

    @Override
    public void 期首残高の下書きにする(仕訳ID 番号) {
        mapper.期首残高にする(番号.値());
    }
}
