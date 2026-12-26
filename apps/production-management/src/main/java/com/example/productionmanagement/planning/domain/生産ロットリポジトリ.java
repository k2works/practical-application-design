package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 生産ロットリポジトリ。 */
@Repository
public interface 生産ロットリポジトリ {

    ロット番号 ロット番号を採番する(LocalDate 作成日);

    /** 同じ要求で 2 度は登録できない。 */
    void 登録する(生産ロット ロット, 確定要求ID 要求);

    /** 完成していないロットが、受注に充てている数。 */
    製品ごとの数量 未完成ロットの対応数量();

    /** 完成していないロットの、どの受注にも充てていない数。不足数からは引かない。 */
    int 見込で計画中の数(製品コード 製品);

    計画中の数一覧 受注明細ごとの計画中の数();

    /** 完成していないロットに対応する受注明細の、出荷期限。 */
    出荷期限一覧 未完成ロットの出荷期限();

    /** 完成していないロット。 */
    ロット一覧 未完成のロット();

    Optional<生産ロット> 読む(ロット番号 番号);

    /** 1 つでも工程が対象週に入るロット。 */
    ロット一覧 週のロット(対象週 週);

    /** 予定日が 1 つも決まっていないロット。 */
    ロット一覧 予定のないロット();

    /** すべての工程が終わり、検査を待っているロット。受注の納期の早い順に並ぶ。 */
    ロット一覧 仕上完了のロット();

    /** 処理が終わるまで、他の人の更新を待たせて読む。 */
    ロット一覧 週のロットを押さえて読む(対象週 週);

    /** 処理が終わるまで、他の人の更新を待たせて読む。 */
    Optional<生産ロット> 押さえて読む(ロット番号 番号);

    /** 同じ設備と日の、ほかのロットの最後の次の順番。 */
    int 次の段取順(ロット番号 番号, 工程の予定 予定);

    void 予定を保存する(生産ロット ロット);

    void 状態を保存する(生産ロット ロット);
}
