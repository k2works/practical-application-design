package com.example.salesmanagement.security.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 利用者の登録と変更の保管庫。社員は利用者と一緒に作る。
 */
@Repository
public interface 利用者管理リポジトリ {

    利用者の一覧 一覧();

    Optional<利用者の詳細> 探す(ログインID ログインID);

    部門一覧 部門一覧();

    /** 有効な管理者を、変更が終わるまで排他して読む。 */
    ログインIDの一覧 有効な管理者を排他して読む();

    /** ロックした日時が、指定の日時より後の利用者。 */
    ログインIDの一覧 ロックした利用者(LocalDateTime より後);

    void ロックを解除する(ログインID ログインID);

    void 登録する(String 社員コード, 利用者の内容 内容, パスワードハッシュ 初期ハッシュ);

    void 変更する(利用者の内容 内容);

    void 停止する(ログインID ログインID);
}
