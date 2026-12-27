package com.example.accounting.journal.domain;

import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.製品コード;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 内訳。
 * 明細の金額を、どの取引先と製品のものかで分ける。どちらも指定しないことがある。
 */
@ValueObject
public record 内訳(Optional<取引先コード> 取引先, Optional<製品コード> 製品) {

    public static 内訳 なし() {
        return new 内訳(Optional.empty(), Optional.empty());
    }
}
