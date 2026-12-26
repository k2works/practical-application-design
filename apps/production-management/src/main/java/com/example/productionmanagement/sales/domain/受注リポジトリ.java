package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.顧客コード;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 受注リポジトリ。 */
@Repository
public interface 受注リポジトリ {

    受注番号 受注番号を採番する(LocalDate 受注日);

    void 登録する(受注 受注);

    /** 同じ顧客の、製品と納期がどれかの行と同じ受注明細。取り消したものは含めない。 */
    似た受注明細 似た受注明細(顧客コード 顧客コード, 明細の内容一覧 明細);

    受注残 受注残();

    /** 状態を変えるために読む。処理が終わるまで、ほかの人は同じ明細の状態を変えられない。 */
    Optional<受注明細> 押さえて読む(受注明細番号 番号);

    void 状態を保存する(受注明細 明細);

    割り当て済みの数 割り当て済みの数(受注明細番号 番号);

    /** 受注数量、納期、状態を保存する。 */
    void 変更を保存する(受注明細 明細);
}
