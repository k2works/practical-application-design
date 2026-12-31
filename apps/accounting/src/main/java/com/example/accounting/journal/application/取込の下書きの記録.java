package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.取込の伝票;
import com.example.accounting.journal.domain.取込リポジトリ;
import com.example.accounting.journal.domain.取込番号;
import com.example.accounting.journal.domain.新しい下書き;
import com.example.accounting.journal.domain.新しい取込;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 取り込みの記録と、その下書きを残す。取り込みのトランザクションの中で呼ぶ。 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 取込の下書きの記録 {

    private final 取込リポジトリ 取込の記録;
    private final 下書きリポジトリ 下書きの記録;
    private final Clock clock;

    public 取込の下書きの記録(取込リポジトリ 取込の記録, 下書きリポジトリ 下書きの記録, Clock clock) {
        this.取込の記録 = 取込の記録;
        this.下書きの記録 = 下書きの記録;
        this.clock = clock;
    }

    public Optional<取込番号> 取込済の番号(String ハッシュ) {
        return 取込の記録.取込済の番号(ハッシュ);
    }

    public 取込番号 取込を残す(新しい取込 取込, 操作者 操作者) {
        return 取込の記録.取込を残す(取込, 操作者);
    }

    public void 下書きを残す(取込の伝票 伝票, 会計期間ID 期間, 取込番号 番号, 操作者 操作者) {
        仕訳ID 仕訳 = 下書きの記録.新しい下書きを残す(new 新しい下書き(
                new 保存要求ID(UUID.randomUUID().toString()), 伝票.内容(), 期間, LocalDate.now(clock)), 操作者).番号();
        取込の記録.下書きを結ぶ(仕訳, 番号, 伝票.伝票番号());
    }
}
