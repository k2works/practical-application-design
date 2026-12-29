package com.example.productionmanagement.production.domain;

import java.time.LocalDateTime;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 工程実績リポジトリ。 */
@Repository
public interface 工程実績リポジトリ {

    実績番号 実績番号を採番する(LocalDate 作業日);

    /** 実績の日時は作業した日時。後から入れたときは、入力日時より前になる。 */
    void 登録する(工程実績 実績, LocalDateTime 入力日時);

    void 訂正を登録する(工程実績 実績, 訂正の元 元, LocalDateTime 入力日時);

    実績の履歴一覧 履歴(ロット番号 ロット, int 工順);

    void 着手を登録する(工程の着手 着手);

    /** 着手の記録は消さず、取消の記録を足す。 */
    void 着手の取消を登録する(工程の着手 取消);

    /** その要求で登録した実績。 */
    Optional<工程実績> 要求の実績(確定要求ID 要求);

    /** 渡したロットの、完了の実績。 */
    工程実績一覧 完了の実績(List<ロット番号> ロット);
}
