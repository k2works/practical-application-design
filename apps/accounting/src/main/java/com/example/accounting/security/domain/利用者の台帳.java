package com.example.accounting.security.domain;

import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 利用者の台帳。
 */
@Repository
public interface 利用者の台帳 {

    利用者の一覧 すべての利用者();

    /** 変え終わるまで、ほかの処理を待たせる。 */
    Optional<登録利用者> 変えるために読む(ログインID ログインID);

    /** 画面を開いた後の更新を見つけるための版。 */
    Optional<Integer> 版を読む(ログインID ログインID);

    /** 同時に外し合っても 1 人は残るように、変え終わるまで、ほかの処理を待たせる。 */
    有効な責任者 有効な責任者を押さえる();

    void 新しい利用者を残す(利用者の情報 情報, パスワードハッシュ 仮のハッシュ, 操作者 操作者);

    /** ロックも解く。本人は、もう一度パスワードを決める。 */
    void 仮のパスワードに戻す(ログインID ログインID, パスワードハッシュ ハッシュ, 操作者 操作者);

    void 本人のパスワードを残す(ログインID ログインID, パスワードハッシュ ハッシュ);

    void 役割を残す(ログインID ログインID, 役割 役割, 操作者 操作者);

    /** ロックも解き、仮のパスワードにする。 */
    void 利用の再開を残す(ログインID ログインID, パスワードハッシュ 仮のハッシュ, 操作者 操作者);

    void 氏名と連絡先を残す(利用者の情報 情報, 操作者 操作者);

    void 停止を残す(ログインID ログインID, 操作者 操作者);
}
