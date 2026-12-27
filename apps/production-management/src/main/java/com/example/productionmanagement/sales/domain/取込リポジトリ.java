package com.example.productionmanagement.sales.domain;

import java.time.LocalDateTime;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 発注ファイル取込のリポジトリ。 */
@Repository
public interface 取込リポジトリ {

    取込番号 取込番号を採番する(LocalDate 今日);

    /** 取引が終わるまで顧客の行を押さえ、同じ顧客の取込の確定を順に並べる。 */
    void 顧客を押さえる(顧客コード 顧客);

    Optional<取込の結果> 要求の取込(確定要求ID 要求);

    boolean 取込済み(顧客コード 顧客, String ハッシュ);

    boolean 発注日の取込がある(顧客コード 顧客, LocalDate 発注日);

    取込済みの行一覧 取込済みの行(顧客コード 顧客, LocalDate 発注日);

    /** 取込の記録と受注を登録する。明細は、受注の行と同じ順。同じファイルか要求が登録済みなら、false を返す。 */
    boolean 登録する(発注ファイル取込 取込, 受注 受注, List<取込の明細> 明細);

    取込の履歴一覧 履歴(顧客コード 顧客);

    /** その日時より後の取込があるか。 */
    boolean 取込がある(LocalDateTime 以後);
}
