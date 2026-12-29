package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳番号の採番;
import com.example.accounting.journal.domain.確定の記録;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定仕訳リポジトリ;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.操作者;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 確定の記帳。
 * 番号を付け、仕訳を確定に変え、残高と監査に反映する。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 確定の記帳 {

    private final 仕訳番号の採番 採番;
    private final 確定仕訳リポジトリ 確定の記録先;
    private final 確定の反映 反映;
    private final Clock clock;

    public 確定の記帳(仕訳番号の採番 採番, 確定仕訳リポジトリ 確定の記録先, 確定の反映 反映, Clock clock) {
        this.採番 = 採番;
        this.確定の記録先 = 確定の記録先;
        this.反映 = 反映;
        this.clock = clock;
    }

    /** 日時は、DB に残る細かさにそろえる。再送の応答を、最初の応答と同じにするため。 */
    public 確定仕訳 記帳する(下書き仕訳 下書き, 確定要求ID 要求, 操作者 操作者) {
        確定仕訳 仕訳 = 確定を残す(下書き, 要求, 操作者);
        反映.反映する(仕訳, 操作者);
        return 仕訳;
    }

    /** 期首残高は、月の増減ではなく、月初の残高に入れる。 */
    public 確定仕訳 期首残高を記帳する(下書き仕訳 下書き, 確定要求ID 要求, 操作者 操作者) {
        確定仕訳 仕訳 = 確定を残す(下書き, 要求, 操作者);
        反映.期首残高を反映する(仕訳, 操作者);
        return 仕訳;
    }

    private 確定仕訳 確定を残す(下書き仕訳 下書き, 確定要求ID 要求, 操作者 操作者) {
        LocalDateTime 日時 = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        確定仕訳 仕訳 = 下書き.確定する(
                採番.次の番号(下書き.期間().決算期(), 操作者), new 確定の記録(要求, 操作者, 日時));
        確定の記録先.確定を残す(仕訳);
        return 仕訳;
    }
}
