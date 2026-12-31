package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.取込の記録;
import com.example.accounting.journal.domain.取込の記録一覧;
import com.example.accounting.journal.domain.取込の重複;
import com.example.accounting.journal.domain.取込リポジトリ;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.journal.domain.新しい取込;
import com.example.accounting.shared.操作者;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 取り込みの記録のデータソース。
 */
@Repository
public class 取込データソース implements 取込リポジトリ {

    private final 取込Mapper mapper;
    private final Clock clock;

    public 取込データソース(取込Mapper mapper, Clock clock) {
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public Optional<取込番号> 取込済の番号(String ハッシュ) {
        return Optional.ofNullable(mapper.取込済の番号(ハッシュ)).map(取込番号::new);
    }

    @Override
    public 取込番号 取込を残す(新しい取込 取込, 操作者 操作者) {
        LocalDateTime 日時 = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        String 番号 = 次の番号(日時.format(DateTimeFormatter.ofPattern("uuuuMM")), 操作者);
        try {
            mapper.取込を足す(new 取込の行データ(番号, 取込.種別().name(), 取込.ファイル名(), 取込.ハッシュ(), 日時,
                    取込.件数(), 取込.合計金額().値(), 操作者.ログインID()));
        } catch (DuplicateKeyException e) {
            throw new 取込の重複(e);
        }
        return new 取込番号(番号);
    }

    @Override
    public void 下書きを結ぶ(仕訳ID 番号, 取込番号 取込, String 伝票番号) {
        mapper.下書きを結ぶ(番号.値(), 取込.値(), 伝票番号);
    }

    @Override
    public 取込の記録一覧 一覧() {
        return new 取込の記録一覧(mapper.一覧().stream().map(取込の記録の行::記録にする).toList());
    }

    @Override
    public Optional<取込の記録> 取込を押さえる(取込番号 番号) {
        if (mapper.取込を押さえる(番号.値()) == null) {
            return Optional.empty();
        }
        mapper.仕訳を押さえる(番号.値());
        return Optional.of(mapper.一件(番号.値()).記録にする());
    }

    @Override
    public void 取り消しを残す(取込番号 番号, 操作者 操作者) {
        mapper.下書きの明細を消す(番号.値());
        mapper.下書きを消す(番号.値());
        mapper.取消にする(番号.値(), LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS), 操作者.ログインID());
    }

    private String 次の番号(String 年月, 操作者 操作者) {
        採番の形 形 = mapper.取込の採番を押さえる();
        mapper.番号を進める(年月, 操作者.ログインID());
        return "%s-%s-%s".formatted(形.prefix(), 年月, ("%0" + 形.digits() + "d").formatted(mapper.最終番号(年月)));
    }
}
