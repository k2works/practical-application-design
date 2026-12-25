package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.保存要求の重複;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 下書きのデータソース。
 */
@Repository
public class 下書きデータソース implements 下書きリポジトリ {

    private final 下書きMapper mapper;

    public 下書きデータソース(下書きMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<下書き仕訳> 保存済みの下書き(保存要求ID 要求) {
        return mapper.要求で探す(要求.値()).map(this::下書きにする);
    }

    @Override
    public 下書き仕訳 新しい下書きを残す(新しい下書き 下書き, 操作者 操作者) {
        try {
            mapper.仕訳を足す(新しい仕訳の行.下書きから作る(下書き, 操作者));
        } catch (DuplicateKeyException e) {
            throw new 保存要求の重複(e);
        }
        int 番号 = mapper.要求で探す(下書き.要求().値()).orElseThrow().id();
        List<仕訳明細> 明細 = 下書き.内容().明細().値();
        mapper.明細を足す(番号, 明細.stream().map(行 -> 行.番号().値()).toList(), 操作者.ログインID());
        明細.stream().flatMap(貸借明細の行::明細から作る)
                .forEach(行 -> mapper.貸借明細を足す(番号, 行, 操作者.ログインID()));
        return new 下書き仕訳(new 仕訳ID(番号), 下書き.期間(), 下書き.内容(), 操作者);
    }

    private 下書き仕訳 下書きにする(仕訳の行 行) {
        List<仕訳明細> 明細 = mapper.貸借明細(行.id()).stream()
                .collect(Collectors.groupingBy(貸借明細の行::line, TreeMap::new, Collectors.toList()))
                .values().stream().map(下書きデータソース::明細にする).toList();
        return new 下書き仕訳(new 仕訳ID(行.id()), new 会計期間ID(new 決算期(行.year()), new 月度(行.month())),
                new 仕訳の内容(new 起票日(行.entryDate()), new 摘要(行.description()), new 仕訳明細の集まり(明細)),
                new 操作者(行.inputBy()));
    }

    private static 仕訳明細 明細にする(List<貸借明細の行> 同じ行) {
        行番号 番号 = 同じ行.getFirst().番号();
        return new 仕訳明細(番号, 側の明細(同じ行, 貸借区分.借方), 側の明細(同じ行, 貸借区分.貸方));
    }

    private static Optional<仕訳貸借明細> 側の明細(List<貸借明細の行> 同じ行, 貸借区分 側) {
        return 同じ行.stream().map(貸借明細の行::貸借明細にする).filter(明細 -> 明細.側() == 側).findFirst();
    }
}
