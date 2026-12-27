package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.訂正の記録;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.shared.操作者;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 仕訳訂正データの行。
 */
public record 訂正の行(
        int originalId, int redId, Integer blackId, String reason, String correctedBy, LocalDateTime correctedAt,
        String requestId) {

    static 訂正の行 訂正から作る(仕訳訂正 訂正) {
        訂正の記録 記録 = 訂正.記録();
        return new 訂正の行(訂正.元().値(), 訂正.赤伝().値(), 訂正.黒伝().map(仕訳ID::値).orElse(null), 記録.理由().値(),
                記録.訂正者().ログインID(), 記録.日時(), 記録.要求().値());
    }

    仕訳訂正 訂正にする() {
        return new 仕訳訂正(new 仕訳ID(originalId), new 仕訳ID(redId), Optional.ofNullable(blackId).map(仕訳ID::new),
                new 訂正の記録(new 訂正理由(reason), new 操作者(correctedBy), correctedAt, new 訂正要求ID(requestId)));
    }
}
