package com.example.accounting.security.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 有効な責任者。
 */
@ValueObject
public record 有効な責任者(List<ログインID> 値) {

    public 有効な責任者 {
        値 = List.copyOf(値);
    }

    /** 責任者が 1 人もいなくなると、利用者を管理できる人がいなくなる。 */
    public void 外せることを確かめる(ログインID 対象) {
        if (値.contains(対象) && 値.size() == 1) {
            throw new 業務ルール違反("最後の管理部門の責任者は、無効化、役割の変更、仮のパスワードの作り直しができません");
        }
    }
}
