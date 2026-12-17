package com.example.salesmanagement.proposal.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 案内の下書きの置き場。破棄は削除ではなく、破棄の日時を入れる。破棄した下書きは、探しても一覧にも出ない。 */
@Repository
public interface 案内下書きリポジトリ {

    void 登録する(案内の下書き 下書き, LocalDateTime 日時);

    /** 件名・本文・除外を直す。その番号の、破棄していない下書きがなければ false。 */
    boolean 更新する(案内の下書き 下書き, LocalDateTime 日時);

    /** 破棄していない下書き。 */
    Optional<案内の下書き> 探す(案内下書き番号 番号);

    /** 破棄していない下書きの概要。更新の新しい順。 */
    案内の下書きの概要の一覧 一覧();

    /** 破棄する。その番号の、破棄していない下書きがなければ false。 */
    boolean 破棄する(案内下書き番号 番号, LocalDateTime 日時);
}
