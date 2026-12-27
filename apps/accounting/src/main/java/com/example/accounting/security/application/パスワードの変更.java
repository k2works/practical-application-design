package com.example.accounting.security.application;

import com.example.accounting.security.domain.パスワードの暗号化;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインの失敗;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者リポジトリ;
import com.example.accounting.security.domain.本人のパスワード;
import com.example.accounting.shared.業務ルール違反;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 本人のパスワードの変更。
 * 離席した端末から変えられないように、今のパスワードを確かめる。誤りはログインの失敗と同じに数える。
 */
@Service
public class パスワードの変更 {

    private final 利用者リポジトリ 利用者の記録;
    private final パスワードの暗号化 暗号化;
    private final ログインの受付 受付;
    private final パスワードの設定 設定;

    public パスワードの変更(利用者リポジトリ 利用者の記録, パスワードの暗号化 暗号化, ログインの受付 受付, パスワードの設定 設定) {
        this.利用者の記録 = 利用者の記録;
        this.暗号化 = 暗号化;
        this.受付 = 受付;
        this.設定 = 設定;
    }

    /**
     * 本人のパスワードを変える。
     *
     * @return 新しいハッシュ。今のパスワードが違えば空（失敗の回数は残す）
     */
    @Transactional
    public Optional<パスワードハッシュ> 変える(ログインID ログインID, String 今の値, String 新しい値) {
        利用者 対象 = 利用者の記録.変えるために探す(ログインID)
                .filter(利用者 -> 利用者.状態().操作できる())
                .orElseThrow(() -> new 業務ルール違反("パスワードは変更できません"));
        受付.ロックされていないことを確かめる(対象);
        if (!暗号化.一致する(今の値, 対象.ハッシュ())) {
            受付.打ち直しの失敗を数える(対象);
            return Optional.empty();
        }
        本人のパスワード 新しい = 本人のパスワード.決める(ログインID, 新しい値);
        if (暗号化.一致する(新しい値, 対象.ハッシュ())) {
            throw new 業務ルール違反("今と同じパスワードは使えません");
        }
        利用者の記録.ログインの失敗を残す(ログインID, ログインの失敗.なし());
        return Optional.of(設定.残す(ログインID, 新しい));
    }
}
