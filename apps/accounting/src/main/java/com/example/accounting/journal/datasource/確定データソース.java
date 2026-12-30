package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.journal.domain.確定要求の重複;
import com.example.accounting.journal.domain.起票日;
import java.util.Optional;
import com.example.accounting.shared.操作者;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 仕訳の確定のデータソース。
 */
@Repository
public class 確定データソース implements 確定仕訳リポジトリ {

    private static final int 一件 = 1;

    private final 確定Mapper mapper;
    private final 下書きMapper 明細mapper;

    public 確定データソース(確定Mapper mapper, 下書きMapper 明細mapper) {
        this.mapper = mapper;
        this.明細mapper = 明細mapper;
    }

    @Override
    public Optional<起票日> 仕訳の日付(仕訳ID 番号) {
        return mapper.仕訳の日付(番号.値()).map(起票日::new);
    }

    @Override
    public Optional<確定仕訳> 確定した仕訳(仕訳ID 番号) {
        return mapper.確定した仕訳(番号.値()).map(行 -> 仕訳にする(行, mapper.確定の記録(行.id())));
    }

    @Override
    public Optional<操作者> 入力者(仕訳ID 番号) {
        return mapper.確定した仕訳(番号.値()).map(行 -> new 操作者(行.inputBy()));
    }

    @Override
    public void 確定を残す(確定仕訳 仕訳) {
        try {
            if (mapper.確定にする(確定の行.仕訳から作る(仕訳)) != 一件) {
                throw new IllegalStateException("下書きを確定に変えられませんでした。仕訳 ID " + 仕訳.番号().値());
            }
        } catch (DuplicateKeyException e) {
            throw new 確定要求の重複(e);
        }
    }

    private 確定仕訳 仕訳にする(仕訳の行 行, 確定の行 確定) {
        return new 確定仕訳(new 仕訳ID(行.id()), new 仕訳番号(確定.journalNumber()), 行.期間(),
                仕訳の組み立て.内容にする(行, 明細mapper.貸借明細(行.id())), 確定.記録(), 行.分類());
    }
}
