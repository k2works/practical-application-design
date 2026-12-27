package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳訂正;
import com.example.accounting.journal.domain.仕訳訂正リポジトリ;
import com.example.accounting.journal.domain.新しい赤伝;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.訂正の記録;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.監査の対象;
import com.example.accounting.shared.監査の記録;
import com.example.accounting.shared.監査ログ;
import com.example.accounting.shared.監査操作;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 訂正の反映。
 * 訂正の関係を残し、監査に残す。
 */
@Service
@Transactional(propagation = Propagation.MANDATORY)
public class 訂正の反映 {

    private final 仕訳訂正リポジトリ 訂正の記録先;
    private final 監査ログ 監査;
    private final Clock clock;

    public 訂正の反映(仕訳訂正リポジトリ 訂正の記録先, 監査ログ 監査, Clock clock) {
        this.訂正の記録先 = 訂正の記録先;
        this.監査 = 監査;
        this.clock = clock;
    }

    public 新しい赤伝 新しい赤伝にする(訂正の指示 指示, 会計期間ID 期間) {
        return new 新しい赤伝(指示.元(), 指示.日付(), 期間, LocalDate.now(clock));
    }

    /** 訂正した人と日時は、赤伝を確定した人と日時。 */
    public 仕訳訂正 残す(訂正の指示 指示, 確定仕訳 元, 確定仕訳 赤伝, Optional<確定仕訳> 黒伝) {
        仕訳訂正 訂正 = new 仕訳訂正(指示.元(), 赤伝.番号(), 黒伝.map(確定仕訳::番号),
                new 訂正の記録(指示.理由(), 赤伝.確定().確定者(), 赤伝.確定().日時(), 指示.要求()));
        訂正の記録先.残す(訂正);
        監査.残す(監査の記録.操作だけ(
                訂正.記録().訂正者(), 監査操作.訂正, new 監査の対象("仕訳", 元.通し番号().値())));
        return 訂正;
    }
}
