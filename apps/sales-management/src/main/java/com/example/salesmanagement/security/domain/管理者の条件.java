package com.example.salesmanagement.security.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 変更の後も、有効な管理者が 1 人以上いる（US-23）。
 */
@ValueObject
public record 管理者の条件(ログインIDの一覧 有効な管理者) {

    /** 対象を管理者でなくしたり、停止したりする前に確かめる。 */
    public void 外してよいか確かめる(ログインID 対象) {
        if (有効な管理者.値().contains(対象) && 有効な管理者.値().size() == 1) {
            throw new 業務ルール違反("有効な管理者がいなくなるため、変更できません");
        }
    }
}
