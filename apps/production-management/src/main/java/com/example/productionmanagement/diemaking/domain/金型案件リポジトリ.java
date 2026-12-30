package com.example.productionmanagement.diemaking.domain;

import java.util.Optional;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型コード;
import org.jmolecules.ddd.annotation.Repository;

/** 金型製作案件のリポジトリ。 */
@Repository
public interface 金型案件リポジトリ {

    金型案件一覧 すべての案件();

    Optional<金型案件> 探す(案件番号 番号);

    案件の記録一覧 記録(案件番号 番号);

    void 受け付ける(金型案件 案件);

    /** 開いたときの版のままなら保存する。先に変えられていれば false を返す。 */
    boolean 保存する(金型案件 案件);

    void 記録する(案件番号 番号, 案件の記録 記録);

    void 金型を台帳に登録する(新しい金型 金型);

    /** 製品の標準工程が、この金型を使う設定になっている。 */
    boolean 金型を使う(製品コード 製品, 金型コード 金型);
}
