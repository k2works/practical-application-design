package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** 提案の記録に付ける、番号・時刻・人・監査。 */
@Component
public class 提案の記録の道具 {

    private final 採番 発番;
    private final 操作者の提供 操作者;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 提案の記録の道具(採番 発番, 操作者の提供 操作者, 監査の記録 監査, Clock 時計) {
        this.発番 = 発番;
        this.操作者 = 操作者;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    LocalDateTime 今() {
        return LocalDateTime.now(時計);
    }

    String 発番する(String 採番コード, LocalDate 日) {
        return 発番.発番する(採番コード, 日);
    }

    String 担当者コード() {
        return 操作者.社員コード();
    }

    void 記録した(監査操作 操作, 記録の対象 対象, String 備考) {
        監査.記録する(操作, 対象, 備考);
    }
}
