package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.一覧の条件;
import com.example.accounting.journal.domain.仕訳一覧;
import com.example.accounting.journal.domain.仕訳一覧の参照;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 仕訳一覧の照会。
 * 下書きと確定した仕訳を、条件で絞って見る（US-10・12）。
 */
@Service
public class 仕訳一覧の照会 {

    private final 仕訳一覧の参照 参照;
    private final Clock clock;

    public 仕訳一覧の照会(仕訳一覧の参照 参照, Clock clock) {
        this.参照 = 参照;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public 仕訳一覧 一覧を見る(一覧の条件 条件) {
        return 参照.一覧(条件);
    }

    @Transactional(readOnly = true)
    public 仕訳一覧 一覧を見る(一覧の条件 条件, int 飛ばす数, int 件数) {
        return 参照.一覧(条件, 飛ばす数, 件数);
    }

    @Transactional(readOnly = true)
    public int 件数を見る(一覧の条件 条件) {
        return 参照.件数(条件);
    }

    public LocalDate 今日() {
        return LocalDate.now(clock);
    }
}
