package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.inventory.domain.引き当てられる在庫;
import com.example.productionmanagement.inventory.domain.引当の割り当て一覧;
import com.example.productionmanagement.inventory.domain.引当の希望;
import com.example.productionmanagement.inventory.domain.引当の希望一覧;
import com.example.productionmanagement.inventory.domain.引当先;
import com.example.productionmanagement.inventory.domain.引当数一覧;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注残;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの製品の、まだ納品していない受注明細と在庫の突き合わせ。納期の早い順に並ぶ。 */
@ValueObject
public record 突合の明細一覧(List<突合の明細> 値) {

    public 突合の明細一覧 {
        値 = List.copyOf(値);
    }

    /** まだロットを作っていない受注明細に、納期の早い順に、古いロットから割り当てたときの候補を添える。 */
    public static 突合の明細一覧 作る(受注残 残り, 引当数一覧 引当, 引き当てられる在庫 在庫) {
        引当の割り当て一覧 候補 = 在庫.割り当てる(new 引当の希望一覧(残り.計画していない明細().値().stream()
                .map(明細 -> new 引当の希望(引当先(明細), 明細.引当の残り(引当.数(引当先(明細))))).toList()));
        return new 突合の明細一覧(残り.値().stream()
                .map(明細 -> 突合の明細.作る(明細, 引当.数(引当先(明細)), 候補.先の割り当て(引当先(明細)))).toList());
    }

    private static 引当先 引当先(受注明細 明細) {
        return new 引当先(明細.番号().受注番号().値(), 明細.番号().行番号());
    }
}
