package com.example.accounting.closing.application;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間リポジトリ;
import com.example.accounting.period.domain.差し戻しの理由;
import com.example.accounting.period.domain.締めの操作;
import com.example.accounting.period.domain.締め操作;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 締めの操作に共通する、期間のロックと、履歴と監査の記録。 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 締めの記録 {

    private final 会計期間リポジトリ 期間の記録;
    private final 監査ログ 監査;
    private final Clock clock;

    public 締めの記録(会計期間リポジトリ 期間の記録, 監査ログ 監査, Clock clock) {
        this.期間の記録 = 期間の記録;
        this.監査 = 監査;
        this.clock = clock;
    }

    会計期間 押さえる(会計期間ID 番号) {
        return 期間の記録.番号の期間を押さえる(番号)
                .orElseThrow(() -> new 業務ルール違反("その会計期間はありません。"));
    }

    void 残す(会計期間 期間, 締め操作 操作, Optional<差し戻しの理由> 理由, 操作者 操作者) {
        期間の記録.締めを残す(期間, new 締めの操作(操作, 操作者.ログインID(), LocalDateTime.now(clock), 理由));
        監査.残す(監査の記録.操作だけ(操作者, 監査する操作(操作), new 監査の対象("会計期間",
                "%d-%02d".formatted(期間.番号().決算期().値(), 期間.番号().月度().値()))));
    }

    private static 監査操作 監査する操作(締め操作 操作) {
        return switch (操作) {
            case 申請 -> 監査操作.締め申請;
            case 取り下げ -> 監査操作.締め取り下げ;
            case 承認 -> 監査操作.締め承認;
            case 差し戻し -> 監査操作.締め差し戻し;
        };
    }
}
