package com.example.accounting.journal.domain;

import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** 取り込みの記録のリポジトリ。 */
@Repository
public interface 取込リポジトリ {

    /** 同じ内容のファイルを取り込んでいて、取り消していないときの番号。 */
    Optional<取込番号> 取込済の番号(String ハッシュ);

    /**
     * 取り込みの記録を残し、番号を付けて返す。
     *
     * @throws 取込の重複 同じ内容のファイルが、先に取り込まれたとき
     */
    取込番号 取込を残す(新しい取込 取込, 操作者 操作者);

    /** 下書きを「取込」の区分にして、取り込みの記録と伝票番号を結ぶ。 */
    void 下書きを結ぶ(仕訳ID 番号, 取込番号 取込, String 伝票番号);

    取込の記録一覧 一覧();

    /** 読んだ記録とその仕訳を、トランザクションが終わるまでほかから変えられないようにする。 */
    Optional<取込の記録> 取込を押さえる(取込番号 番号);

    /** 取り込みで作った下書きをすべて削除し、記録を取消にする。 */
    void 取り消しを残す(取込番号 番号, 操作者 操作者);
}
