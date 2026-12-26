package com.example.productionmanagement.planning.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 生産ロットリポジトリ。 */
@Repository
public interface 生産ロットリポジトリ {

    ロット番号 ロット番号を採番する(LocalDate 作成日);

    void 登録する(生産ロット ロット);

    /** 完成していないロットが、受注に充てている数。 */
    製品ごとの数量 未完成ロットの対応数量();
}
