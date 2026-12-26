package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.顧客コード;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫一覧の絞り込み。指定のない項目では、絞らない。 */
@ValueObject
public record 在庫の条件(String 製品名, Optional<製品区分> 区分, Optional<顧客コード> 顧客) {

    public boolean 製品が合う(製品 対象) {
        return 対象.内容().名称().値().contains(製品名.strip())
                && 区分.map(指定 -> 対象.内容().区分() == 指定).orElse(true);
    }
}
