package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.店頭販売番号;
import com.example.salesmanagement.retail.domain.販売の記録;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * 販売に付ける番号と、「誰が」「いつ」の記録。
 */
@Component
public class 販売の番号と人 {

    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 販売の番号と人(採番 発番, 操作者の提供 操作者) {
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    public 店頭販売番号 番号(LocalDate 販売日) {
        return new 店頭販売番号(発番.発番する("RETAIL_SALE", 販売日));
    }

    public 販売の記録 記録(UUID 確定要求ID, LocalDateTime 販売日時) {
        return new 販売の記録(確定要求ID, 販売日時, 操作者.社員コード());
    }
}
