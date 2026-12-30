package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 下書きの登録。
 * 1 回の保存を 1 つのトランザクションで行う。
 */
@Service
public class 下書きの登録 {

    private final 下書きリポジトリ 下書きの記録;
    private final 仕訳内容の受け入れ 受け入れ;
    private final Clock clock;

    public 下書きの登録(下書きリポジトリ 下書きの記録, 仕訳内容の受け入れ 受け入れ, Clock clock) {
        this.下書きの記録 = 下書きの記録;
        this.受け入れ = 受け入れ;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<版のある下書き> 保存済みの下書き(保存要求ID 要求) {
        return 下書きの記録.保存済みの下書き(要求).map(this::版を添える);
    }

    @Transactional
    public 版のある下書き 登録する(保存要求ID 要求, 仕訳の内容 内容, 操作者 操作者) {
        会計期間ID 期間 = 受け入れ.受け入れる(内容);
        return 版を添える(下書きの記録.新しい下書きを残す(new 新しい下書き(要求, 内容, 期間, LocalDate.now(clock)), 操作者));
    }

    /** 区分を付け替えた下書きを読み直す。 */
    @Transactional(readOnly = true)
    public 下書き仕訳 読み直す(仕訳ID 番号) {
        return 下書きの記録.確定前の下書き(番号).orElseThrow(仕訳の不在::new);
    }

    private 版のある下書き 版を添える(下書き仕訳 下書き) {
        return new 版のある下書き(下書き, 下書きの記録.版を読む(下書き.番号()).orElseThrow(仕訳の不在::new));
    }
}
