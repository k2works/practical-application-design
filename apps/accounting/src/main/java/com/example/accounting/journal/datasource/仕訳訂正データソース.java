package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.新しい赤伝;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.journal.domain.訂正要求の重複;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 仕訳訂正のデータソース。
 */
@Repository
public class 仕訳訂正データソース implements 仕訳訂正リポジトリ {

    private final 訂正Mapper mapper;

    public 仕訳訂正データソース(訂正Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<仕訳訂正> 要求で探す(訂正要求ID 要求) {
        return mapper.要求で探す(要求.値()).map(訂正の行::訂正にする);
    }

    @Override
    public Optional<仕訳訂正> 元で探す(仕訳ID 元) {
        return mapper.元で探す(元.値()).map(訂正の行::訂正にする);
    }

    @Override
    public Optional<仕訳訂正> 作った訂正を探す(仕訳ID 番号) {
        return mapper.作った訂正を探す(番号.値()).map(訂正の行::訂正にする);
    }

    @Override
    public void 黒伝の下書きにする(仕訳ID 黒伝, 仕訳ID 元) {
        mapper.黒伝にする(黒伝.値(), 元.値());
    }

    @Override
    public boolean 赤伝である(仕訳ID 番号) {
        return mapper.赤伝の件数(番号.値()) > 0;
    }

    @Override
    public 仕訳ID 赤伝の下書きを残す(新しい赤伝 赤伝, 操作者 操作者) {
        // 保存の要求は画面からは来ないので、足した行を見分ける値をここで付ける。
        String 要求 = UUID.randomUUID().toString();
        int 元 = 赤伝.元().値();
        mapper.赤伝を足す(元, 新しい仕訳の行.赤伝から作る(赤伝, 要求, 操作者));
        int 番号 = mapper.保存要求の仕訳ID(要求);
        mapper.明細を写す(元, 番号, 操作者.ログインID());
        mapper.貸借を逆にして写す(元, 番号, 操作者.ログインID());
        return new 仕訳ID(番号);
    }

    @Override
    public void 残す(仕訳訂正 訂正) {
        try {
            mapper.残す(訂正の行.訂正から作る(訂正));
        } catch (DuplicateKeyException e) {
            throw new 訂正要求の重複(e);
        }
    }
}
