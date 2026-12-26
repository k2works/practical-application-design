package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 検査リポジトリ。 */
@Repository
public interface 検査リポジトリ {

    検査番号 検査番号を採番する(LocalDate 検査日);

    void 登録する(検査 検査);

    /** その要求で登録した検査。 */
    Optional<検査> 要求の検査(確定要求ID 要求);

    /** そのロットの、最後の検査。 */
    void 処置を登録する(不合格の処置 処置);

    Optional<検査> ロットの検査(ロット番号 ロット);
}
