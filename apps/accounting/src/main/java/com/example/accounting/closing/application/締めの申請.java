package com.example.accounting.closing.application;

import com.example.accounting.journal.domain.下書きリポジトリ;
import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 締めの申請と取り下げ（UC-14、US-17）。
 * 会計期間の行をロックしてから条件を読むので、下書きの保存や確定と同時に進まない。
 */
@Service
@Transactional
public class 締めの申請 {

    private final 会計期間リポジトリ 期間の記録;
    private final 下書きリポジトリ 下書きの記録;
    private final 監査ログ 監査;
    private final Clock clock;

    public 締めの申請(会計期間リポジトリ 期間の記録, 下書きリポジトリ 下書きの記録, 監査ログ 監査, Clock clock) {
        this.期間の記録 = 期間の記録;
        this.下書きの記録 = 下書きの記録;
        this.監査 = 監査;
        this.clock = clock;
    }

    public void 申請する(会計期間ID 番号, 操作者 操作者) {
        会計期間 対象 = 押さえる(番号);
        会計期間の一覧 一覧 = 期間の記録.すべての期間();
        締めを残す(対象.締めを申請する(締めの照会.条件(対象, 一覧, 下書きの記録)), 締め操作.申請, 監査操作.締め申請, 操作者);
    }

    public void 取り下げる(会計期間ID 番号, 操作者 操作者) {
        締めを残す(押さえる(番号).締めを取り下げる(), 締め操作.取り下げ, 監査操作.締め取り下げ, 操作者);
    }

    private 会計期間 押さえる(会計期間ID 番号) {
        return 期間の記録.番号の期間を押さえる(番号)
                .orElseThrow(() -> new 業務ルール違反("その会計期間はありません。"));
    }

    private void 締めを残す(会計期間 期間, 締め操作 操作, 監査操作 監査する操作, 操作者 操作者) {
        期間の記録.締めを残す(期間, new 締めの操作(操作, 操作者.ログインID(), LocalDateTime.now(clock)));
        監査.残す(監査の記録.操作だけ(操作者, 監査する操作, new 監査の対象("会計期間",
                "%d-%02d".formatted(期間.番号().決算期().値(), 期間.番号().月度().値()))));
    }
}
