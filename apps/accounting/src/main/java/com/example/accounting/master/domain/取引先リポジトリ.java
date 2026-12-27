package com.example.accounting.master.domain;

import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 取引先リポジトリ。
 */
@Repository
public interface 取引先リポジトリ {

    取引先の一覧 すべての取引先();

    /**
     * @throws 取引先コードの重複 同じコードの取引先がすでにあるとき
     */
    void 新しい取引先を残す(取引先 相手, 操作者 操作者);

    Optional<Integer> 版を読む(取引先コード コード);

    /**
     * 読んだときの版と違えば、残さずに競合にする。
     *
     * @throws 更新の競合 ほかの人が先に変えたとき
     */
    void 変更を残す(取引先 対象, int 版, 操作者 操作者);
}
