package com.example.accounting.security.application;

import com.example.accounting.security.domain.ロックの規則;
import com.example.accounting.security.domain.パスワードハッシュ;
import com.example.accounting.security.domain.ログインID;
import com.example.accounting.security.domain.ログインの失敗;
import com.example.accounting.security.domain.ログイン失敗の理由;
import com.example.accounting.security.domain.利用者;
import com.example.accounting.security.domain.利用者リポジトリ;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.監査の結果;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * ログインの受付。
 * ログインの成功と失敗を監査に残し、続けて失敗した利用者をロックする（US-23）。
 */
@Service
public class ログインの受付 {

    private static final String 登録なし = "登録のない ID";

    private final 利用者リポジトリ 利用者;
    private final 監査ログ 監査;
    private final ロックの規則 規則;
    private final Clock clock;

    public ログインの受付(利用者リポジトリ 利用者, 監査ログ 監査, ロックの規則 規則, Clock clock) {
        this.利用者 = 利用者;
        this.監査 = 監査;
        this.規則 = 規則;
        this.clock = clock;
    }

    public Optional<利用者> ログインできる利用者(ログインID ログインID) {
        LocalDateTime 今 = 今();
        return 利用者.利用者を探す(ログインID).filter(対象 -> 対象.ログインできる(今, 規則));
    }

    /**
     * パスワードが正しかったログインを受け付ける。
     *
     * @return 受け付けたら true。パスワードを確かめている間にロックや停止になっていたら false
     */
    @Transactional
    public boolean 成功する(ログインID ログインID, パスワードハッシュ 照合したハッシュ) {
        LocalDateTime 今 = 今();
        // 照合している間にパスワードが変わっていたら、前のパスワードでのログインは受け付けない。
        if (利用者.変えるために探す(ログインID)
                .filter(対象 -> 対象.ログインできる(今, 規則) && 対象.ハッシュ().equals(照合したハッシュ))
                .isEmpty()) {
            return false;
        }
        利用者.ログインの失敗を残す(ログインID, ログインの失敗.なし());
        監査.残す(監査の記録.対象なし(new 操作者(ログインID.値()), 監査操作.ログイン成功, 監査の結果.成功()));
        return true;
    }

    /** 失敗の記録は、呼び出した側の処理が取り消されても残す。 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void 失敗する(ログインID ログインID) {
        利用者.変えるために探す(ログインID).ifPresentOrElse(
                対象 -> 失敗を残す(ログインID.値(), 数える(対象).name()),
                // 入力された文字は残さない。パスワードを誤って打っていることがあるため。
                () -> 失敗を残す(登録なし, 登録なし));
    }

    /** ロックされていれば、打ち直したパスワードも確かめない。 */
    public void ロックされていないことを確かめる(利用者 対象) {
        if (対象.失敗().ロックされている(今(), 規則)) {
            throw new 業務ルール違反("続けて失敗したため、しばらく変更できません。時間をおいてから試してください。");
        }
    }

    /** ログインした本人の打ち直しの誤りも、ログインの失敗と同じに数える。呼び出した側の処理の中で残す。 */
    public void 打ち直しの失敗を数える(利用者 対象) {
        数える(対象);
        失敗を残す(対象.ログインID().値(), "パスワードの変更で今のパスワードの誤り");
    }

    private ログイン失敗の理由 数える(利用者 対象) {
        LocalDateTime 今 = 今();
        利用者.ログインの失敗を残す(対象.ログインID(), 対象.失敗().もう一度失敗する(今, 規則));
        return 対象.失敗の理由(今, 規則);
    }

    private void 失敗を残す(String ログインID, String 理由) {
        監査.残す(監査の記録.対象なし(new 操作者(ログインID), 監査操作.ログイン失敗, 監査の結果.失敗(理由)));
    }

    private LocalDateTime 今() {
        return LocalDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
    }
}
