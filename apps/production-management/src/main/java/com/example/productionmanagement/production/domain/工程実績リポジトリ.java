package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.planning.domain.ロット番号;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.Repository;

/** 工程実績リポジトリ。 */
@Repository
public interface 工程実績リポジトリ {

    実績番号 実績番号を採番する(LocalDate 作業日);

    void 登録する(工程実績 実績);

    /** 渡したロットの、完了の実績。 */
    工程実績一覧 完了の実績(List<ロット番号> ロット);
}
