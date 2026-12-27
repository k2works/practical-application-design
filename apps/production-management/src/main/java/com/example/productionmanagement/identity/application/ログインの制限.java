package com.example.productionmanagement.identity.application;

import com.example.productionmanagement.shared.監視の記録;
import com.example.productionmanagement.shared.監視の出来事;
import com.example.productionmanagement.identity.domain.ログインID;
import com.example.productionmanagement.identity.domain.ログインの失敗;
import com.example.productionmanagement.identity.domain.ロックの決まり;
import com.example.productionmanagement.identity.domain.利用者;
import com.example.productionmanagement.identity.domain.利用者リポジトリ;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 続けて失敗した利用者のログインを、しばらく止める（NFR-S-04）。 */
@Service
public class ログインの制限 {

    private final 利用者リポジトリ 保管庫;
    private final ロックの決まり 決まり;
    private final Clock 時計;
    private final 監視の記録 監視;

    public ログインの制限(利用者リポジトリ 保管庫, ロックの決まり 決まり, Clock 時計, 監視の記録 監視) {
        this.保管庫 = 保管庫;
        this.決まり = 決まり;
        this.時計 = 時計;
        this.監視 = 監視;
    }

    @Transactional(readOnly = true)
    public Optional<利用者> ログインできる利用者(String 入力) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        return ログインID.読む(入力).flatMap(保管庫::利用者を探す).filter(利用者 -> 利用者.ログインできる(決まり, 今));
    }

    /** 失敗を数え、監査ログに残す理由を返す。 */
    @Transactional
    public String 失敗した(String 入力) {
        return ログインID.読む(入力).flatMap(保管庫::押さえて探す).map(this::数える).orElse("利用者がいない");
    }

    /** 失敗がなければ、何も書かない。 */
    @Transactional
    public void 成功した(String 入力) {
        ログインID.読む(入力).flatMap(保管庫::押さえて探す)
                .filter(利用者 -> !利用者.失敗().equals(ログインの失敗.なし))
                .ifPresent(利用者 -> 保管庫.失敗を残す(利用者.ログインID(), ログインの失敗.なし));
    }

    private String 数える(利用者 利用者) {
        LocalDateTime 今 = LocalDateTime.now(時計);
        String 理由 = 利用者.ログインに失敗した理由(決まり, 今);
        if (!利用者.ログインできる(決まり, 今)) {
            return 理由;
        }
        ログインの失敗 失敗 = 利用者.失敗().続ける(決まり, 今);
        保管庫.失敗を残す(利用者.ログインID(), 失敗);
        if (!失敗.ロック中(決まり, 今)) {
            return 理由;
        }
        監視.残す(監視の出来事.ACCOUNT_LOCKED);
        return "%s。%d 回続いたのでロック".formatted(理由, 失敗.回数());
    }
}
