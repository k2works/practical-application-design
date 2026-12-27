package com.example.accounting.master.domain;

import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 製品リポジトリ。
 * 製品と製品系列の記録。
 */
@Repository
public interface 製品リポジトリ {

    /** コードの順。 */
    製品の一覧 すべての製品();

    /** コードの順。 */
    製品系列の一覧 すべての系列();

    /**
     * @throws com.example.accounting.shared.業務ルール違反 ほかの人が同時に系列を追加し、番号が重なったとき
     */
    void 新しい系列を残す(製品系列 系列, 操作者 操作者);

    /**
     * @throws 製品コードの重複 同じコードの製品がすでにあるとき
     */
    void 新しい製品を残す(製品 製品, 操作者 操作者);

    Optional<Integer> 版を読む(製品コード コード);

    /**
     * 読んだときの版と違えば、残さずに競合にする。
     *
     * @throws 更新の競合 ほかの人が先に変えたとき
     */
    void 変更を残す(製品 対象, int 版, 操作者 操作者);
}
