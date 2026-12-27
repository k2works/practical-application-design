package com.example.productionmanagement.planning.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.Repository;

/** 生産計画リポジトリ。 */
@Repository
public interface 生産計画リポジトリ {

    版一覧 すべての版(対象週 週);

    void 登録する(計画の版 版);

    /** その日時より後に確定した版があるか。 */
    boolean 確定がある(LocalDateTime 以後);
}
