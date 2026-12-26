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

    Optional<出荷> 読む(出荷番号 番号);

    /** 処理が終わるまで、他の人の登録を待たせて読む。 */
    Optional<出荷> 押さえて読む(出荷番号 番号);

    /** 押さえて読んだ出荷の、すべての明細を納品済にする。 */
    void 納品を記録する(納品 納品, 出荷明細の実績一覧 明細);

    void 遅れの理由を記録する(出荷番号 番号, String 理由);

    Optional<納品> 要求の納品(確定要求ID 要求);

    出荷の状況一覧 納品待ちの一覧();

    Optional<出荷の状況> 状況(出荷番号 番号);

    void 取消を記録する(出荷番号 番号);

    /** 納期が指定の日までで、まだ在庫を引き当てていない受注明細。 */
    出荷待ち一覧 未引当の明細(LocalDate 納期の上限);
}
