package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.period.domain.会計期間リポジトリ;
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
    private final 会計期間リポジトリ 期間の記録;
    private final 仕訳に使う科目の照会 科目;
    private final Clock clock;

    public 下書きの登録(下書きリポジトリ 下書きの記録, 会計期間リポジトリ 期間の記録,
            仕訳に使う科目の照会 科目, Clock clock) {
        this.下書きの記録 = 下書きの記録;
        this.期間の記録 = 期間の記録;
        this.科目 = 科目;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Optional<下書き仕訳> 保存済みの下書き(保存要求ID 要求) {
        return 下書きの記録.保存済みの下書き(要求);
    }

    @Transactional
    public 下書き仕訳 登録する(保存要求ID 要求, 仕訳の内容 内容, 操作者 操作者) {
        会計期間ID 期間 = 内容.日付().属する期間(期間の記録.日付を含む期間(内容.日付().値()));
        科目.今の科目で確認する().確かめる(内容);
        return 下書きの記録.新しい下書きを残す(new 新しい下書き(要求, 内容, 期間, LocalDate.now(clock)), 操作者);
    }
}
