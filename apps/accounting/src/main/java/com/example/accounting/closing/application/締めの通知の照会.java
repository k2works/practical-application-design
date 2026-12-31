package com.example.accounting.closing.application;

import com.example.accounting.period.domain.会計期間;
import com.example.accounting.period.domain.会計期間の一覧;
import com.example.accounting.period.domain.会計期間リポジトリ;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 締めの通知（US-17、US-18）。
 * 既読は持たず、締めの状態と履歴から、対応が要る期間を毎回導く。
 * 決算月の次の月は、繰越ができるまで締められないので、決算月の承認は日数で知らせるのをやめる。
 */
@Service
@Transactional(readOnly = true)
public class 締めの通知の照会 {

    private static final int 決算月の知らせの日数 = 30;

    private final 会計期間リポジトリ 期間の記録;

    private final Clock clock;

    public 締めの通知の照会(会計期間リポジトリ 期間の記録, Clock clock) {
        this.期間の記録 = 期間の記録;
        this.clock = clock;
    }

    /** 承認する役割に知らせる、締め申請中の期間。 */
    public List<締めの通知> 承認待ち() {
        return 通知にする(期間の記録.すべての期間().値().stream().filter(会計期間::締めの申請中である));
    }

    /** 申請する役割に知らせる、差し戻されたままの期間。 */
    public List<締めの通知> 差し戻し() {
        return 通知にする(期間の記録.差し戻されたままの期間().値().stream());
    }

    /** 申請する役割に知らせる、直近の締めの承認。次の期間の締めに手を付けたら、知らせない。決算月は 30 日まで。 */
    public List<締めの通知> 承認() {
        会計期間の一覧 一覧 = 期間の記録.すべての期間();
        return 通知にする(一覧.直近の締めた期間()
                .filter(期間 -> 一覧.次の期間(期間)
                        .flatMap(次 -> 期間の記録.最後の締めの操作(次.番号())).isEmpty())
                .stream()).stream().filter(this::知らせる期限の内である).toList();
    }

    private boolean 知らせる期限の内である(締めの通知 通知) {
        return !通知.期間().決算月である()
                || 通知.操作().操作日時().isAfter(LocalDateTime.now(clock).minusDays(決算月の知らせの日数));
    }

    private List<締めの通知> 通知にする(Stream<会計期間> 期間) {
        return 期間.flatMap(一つ -> 期間の記録.最後の締めの操作(一つ.番号()).stream()
                .map(操作 -> new 締めの通知(一つ, 操作))).toList();
    }
}
