package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限の通知。あるロットが、ある状態（期限間近・期限切れ）になったことを、ある日に知らせた事実。期限内は通知しない。
 */
@ValueObject
public record 期限の通知(ロットの鍵 ロット, 期限の状態 状態, LocalDate 通知日) {

    public 期限の通知 {
        if (!状態.通知の対象()) {
            throw new 業務ルール違反("期限内は通知しません");
        }
    }
}
