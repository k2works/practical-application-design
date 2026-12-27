package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 仕訳訂正リポジトリ。
 */
@Repository
public interface 仕訳訂正リポジトリ {

    Optional<仕訳訂正> 要求で探す(訂正要求ID 要求);

    Optional<仕訳訂正> 元で探す(仕訳ID 元);

    /** 赤伝か黒伝として、この仕訳を作った訂正。 */
    Optional<仕訳訂正> 作った訂正を探す(仕訳ID 番号);

    boolean 赤伝である(仕訳ID 番号);

    /** 下書きを、訂正の黒伝にする。決算仕訳かどうかは、元の仕訳を引き継ぐ。 */
    void 黒伝の下書きにする(仕訳ID 黒伝, 仕訳ID 元);

    /**
     * 元の仕訳の貸借を逆にした下書きを残す。摘要、行の内容、税率、決算仕訳かどうかは、元の仕訳を引き継ぐ。
     * 税区分の設定が変わっていても、打ち消す金額と税率は元と同じになる。
     */
    仕訳ID 赤伝の下書きを残す(新しい赤伝 赤伝, 操作者 操作者);

    /**
     * 訂正の関係を足す。
     *
     * @throws 訂正要求の重複 同じ要求で、ほかの仕訳を訂正していたとき
     */
    void 残す(仕訳訂正 訂正);
}
