package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 出荷リポジトリ。 */
@Repository
public interface 出荷リポジトリ {

    出荷番号 出荷番号を採番する(LocalDate 指示日);

    /** 出荷の指示を待っている受注明細を、納期の早い順に読む。 */
    出荷待ち一覧 出荷待ちの一覧();

    Optional<出荷待ち> 出荷待ちを読む(受注明細番号 番号);

    void 登録する(出荷 出荷);

    Optional<出荷> 指示の出荷(確定要求ID 要求);
}
