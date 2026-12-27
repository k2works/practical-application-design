package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 在庫を移せる製品。登録済みで、在庫の記録がまだない製品に限る。二重の移行を防ぐ。 */
@ValueObject
public record 移行先(製品の集まり 登録済み, 製品の集まり 在庫の記録あり) {

    public void 確かめる(製品コード 製品) {
        if (!登録済み.含む(製品)) {
            throw new 業務ルール違反("登録されていない製品コードです: " + 製品.値());
        }
        if (在庫の記録あり.含む(製品)) {
            throw new 業務ルール違反("在庫の記録がある製品です。数の違いは棚卸で直してください: " + 製品.値());
        }
    }
}
