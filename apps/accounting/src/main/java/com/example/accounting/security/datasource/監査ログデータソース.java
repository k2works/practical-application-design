package com.example.accounting.security.datasource;

import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.function.Function;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 監査ログのデータソース。
 */
@Repository
public class 監査ログデータソース implements 監査ログ {

    private final 監査ログMapper mapper;
    private final Clock clock;

    public 監査ログデータソース(監査ログMapper mapper, Clock clock) {
        this.mapper = mapper;
        this.clock = clock;
    }

    /** 業務のトランザクションがなければ、記録だけが残ることになるため失敗させる。 */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void 残す(監査の記録 記録) {
        LocalDateTime 日時 = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        mapper.監査を足す(new 監査ログの行(
                記録.操作者().ログインID(), 記録.操作().name(), 対象の(記録, 監査の対象::種類), 対象の(記録, 監査の対象::キー),
                変更を残す(記録, 日時), 日時,
                記録.結果().成功した() ? "成功" : "失敗", 記録.結果().失敗の理由().or(() -> 記録.対象().flatMap(監査の対象::指定)).orElse(null)));
    }

    /** 対象のない操作では null を返す。 */
    private static String 対象の(監査の記録 記録, Function<監査の対象, String> 項目) {
        return 記録.対象().map(項目).orElse(null);
    }

    /** 変更のない操作では null を返す。 */
    private Integer 変更を残す(監査の記録 記録, LocalDateTime 日時) {
        return 記録.対象().flatMap(対象 -> 記録.変更().map(変更 -> {
            変更ログの行 行 = new 変更ログの行(対象, 変更, 日時, 記録.操作者().ログインID());
            mapper.変更を足す(行);
            return 行.getId();
        })).orElse(null);
    }
}
