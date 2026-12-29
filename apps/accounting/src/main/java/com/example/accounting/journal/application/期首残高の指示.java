package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.科目の残高;
import java.util.List;
import java.util.Optional;

/**
 * 期首残高の指示。
 * 打ち消す仕訳があれば、今の期首残高を打ち消して登録し直す。
 */
public record 期首残高の指示(
        保存要求ID 要求, 仕訳明細の集まり 明細, List<科目の残高> 内訳を持つ科目の残高, Optional<仕訳ID> 打ち消す仕訳) {

    public 期首残高の指示 {
        内訳を持つ科目の残高 = List.copyOf(内訳を持つ科目の残高);
    }
}
