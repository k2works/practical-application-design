package com.example.productionmanagement.demand.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/** 販売予測と需要計画のリポジトリ。 */
@Repository
public interface 需要計画リポジトリ {

    /** 同じ画面から 2 度届いたら、足さずに false を返す。 */
    boolean 予測を登録する(予測の版 版);

    /** 指定した月より後の、予測のある需要。 */
    需要一覧 需要(LocalDate 今月);

    /** 開いたときの版のままなら確定する。先に変えられていれば false を返す。 */
    boolean 確定する(需要 対象, int 数量);

    発注超過一覧 発注超過(LocalDate 今月);
}
