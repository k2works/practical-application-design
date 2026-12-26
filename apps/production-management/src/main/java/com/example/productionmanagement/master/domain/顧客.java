package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 顧客と、その発注条件、納品先。既定の番号は、受注で最初に選ぶ納品先を指し、未定なら 0。版は、変えるたびに 1 つ進む。 */
@AggregateRoot
public record 顧客(@Identity 顧客コード コード, 顧客の内容 内容, 納品先一覧 納品先, int 既定の番号, int 版) {

    private static final int 最初の番号 = 1;

    /** 最初の納品先を、既定にする。 */
    public static 顧客 新しく作る(顧客コード コード, 顧客の内容 内容, 納品先の内容 最初の納品先) {
        return new 顧客(コード, 内容, new 納品先一覧(List.of(new 納品先(最初の番号, 最初の納品先))), 最初の番号, 1);
    }

    public String 名称() {
        return 内容.名称();
    }

    public 納品先 既定の納品先() {
        return 納品先.既定にする(既定の番号);
    }
}
