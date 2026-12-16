package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.retail.domain.取消の対象;
import com.example.salesmanagement.retail.domain.取消の記録;
import com.example.salesmanagement.retail.domain.販売の取消;
import com.example.salesmanagement.shared.操作者の提供;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 確定した販売を取り消す。販売は削除せず、取消を追記して、売上は赤伝で打ち消す（US-14、US-19）。
 */
@Service
public class 店頭販売の取消 {

    private final 取消の許可 許可;
    private final 取消の記録先 記録先;
    private final 操作者の提供 操作者;
    private final Clock 時計;

    public 店頭販売の取消(取消の許可 許可, 取消の記録先 記録先, 操作者の提供 操作者, Clock 時計) {
        this.許可 = 許可;
        this.記録先 = 記録先;
        this.操作者 = 操作者;
        this.時計 = 時計;
    }

    @Transactional
    public void 取り消す(String 販売番号, 販売の取消 内容) {
        取消の対象 対象 = 許可.確かめる(販売番号);
        記録先.記録する(new 取消の記録(対象.販売ID(), 内容, LocalDateTime.now(時計), 操作者.社員コード()), 販売番号);
    }
}
