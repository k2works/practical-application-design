package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.保存要求の重複;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.period.domain.期間;
import com.example.accounting.shared.操作者;
import java.util.List;
import java.util.Optional;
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
    public Optional<下書き仕訳> 確定前の下書き(仕訳ID 番号) {
        return mapper.確定前の下書き(番号.値()).map(this::下書きにする);
    }

    @Override
    public int 下書きの件数(期間 起票日の範囲) {
        return mapper.下書きの件数(起票日の範囲.開始日(), 起票日の範囲.終了日());
    }

    @Override
    public 下書き仕訳 新しい下書きを残す(新しい下書き 下書き, 操作者 操作者) {
        try {
            mapper.仕訳を足す(新しい仕訳の行.下書きから作る(下書き, 操作者));
        } catch (DuplicateKeyException e) {
            throw new 保存要求の重複(e);
        }
        int 番号 = mapper.要求で探す(下書き.要求().値()).orElseThrow().id();
        明細を残す(番号, 下書き.内容(), 操作者);
        return new 下書き仕訳(new 仕訳ID(番号), 下書き.期間(), 下書き.内容(), 操作者, 仕訳の分類.入力した仕訳(下書き.内容()));
    }

    @Override
    public void 押さえる(仕訳ID 番号) {
        mapper.押さえる(番号.値());
    }

    @Override
    public Optional<Integer> 版を読む(仕訳ID 番号) {
        return Optional.ofNullable(mapper.版を読む(番号.値()));
    }

    @Override
    public void 書き換える(下書き仕訳 下書き, 操作者 操作者) {
        int 番号 = 下書き.番号().値();
        mapper.見出しを変える(番号, 新しい仕訳の行.書き換える内容から作る(下書き, 操作者));
        mapper.明細を消す(番号);
        明細を残す(番号, 下書き.内容(), 操作者);
    }

    @Override
    public void 削除する(仕訳ID 番号) {
        mapper.明細を消す(番号.値());
        mapper.仕訳を消す(番号.値());
    }

    private void 明細を残す(int 番号, 仕訳の内容 内容, 操作者 操作者) {
        List<仕訳明細> 明細 = 内容.明細().値();
        mapper.明細を足す(番号, 明細.stream().map(行 -> 行.番号().値()).toList(), 操作者.ログインID());
        明細.stream().flatMap(貸借明細の行::明細から作る)
                .forEach(行 -> mapper.貸借明細を足す(番号, 行, 操作者.ログインID()));
    }

    private 下書き仕訳 下書きにする(仕訳の行 行) {
        return new 下書き仕訳(new 仕訳ID(行.id()), 行.期間(),
                仕訳の組み立て.内容にする(行, mapper.貸借明細(行.id())), new 操作者(行.inputBy()), 行.分類());
    }
}
