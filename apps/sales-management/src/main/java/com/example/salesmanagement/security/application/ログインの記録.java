package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.ロックの規則;
import com.example.salesmanagement.security.domain.ログインID;
import com.example.salesmanagement.security.domain.ログインの失敗;
import com.example.salesmanagement.security.domain.利用者リポジトリ;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * ログインの成否を、失敗の回数と監査ログに残す。
 */
@Service
public class ログインの記録 {

    private final 利用者リポジトリ 利用者一覧;
    private final 監査の記録係 監査;
    private final ロックの規則 規則;
    private final Clock 時計;

    public ログインの記録(利用者リポジトリ 利用者一覧, 監査の記録係 監査, ロックの規則 規則, Clock 時計) {
        this.利用者一覧 = 利用者一覧;
        this.監査 = 監査;
        this.規則 = 規則;
        this.時計 = 時計;
    }

    @Transactional
    public void 成功した(ログインID ログインID) {
        利用者一覧.ログインの失敗を残す(ログインID, ログインの失敗.なし());
        監査に残す(ログインID.値(), 監査操作.ログイン成功, 記録の結果.成功, null);
    }

    /** パスワードの誤りを数える。存在しないログイン ID は、数えずに記録する。 */
    @Transactional
    public void パスワードを間違えた(ログインID ログインID) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        String 備考 = 利用者一覧.ログインの失敗を排他して読む(ログインID)
                .map(失敗 -> {
                    ログインの失敗 次の失敗 = 失敗.失敗する(今, 規則);
                    利用者一覧.ログインの失敗を残す(ログインID, 次の失敗);
                    return 次の失敗.ロックされている(今, 規則) ? "ロックした" : null;
                })
                .orElse(null);
        監査に残す(ログインID.値(), 監査操作.ログイン失敗, 記録の結果.失敗, 備考);
    }

    /** ロック中や停止中など、パスワードを確かめる前に断った場合。 */
    @Transactional
    public void 断った(String ログインID, String 理由) {
        監査に残す(ログインID, 監査操作.ログイン失敗, 記録の結果.失敗, 理由);
    }

    private void 監査に残す(String ログインID, 監査操作 操作, 記録の結果 結果, String 備考) {
        監査.残す(new 監査記録(
                ログインID, 操作, 結果, new 記録の対象("利用者マスタ", ログインID), LocalDateTime.now(時計), 備考));
    }
}
