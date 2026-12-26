package com.example.productionmanagement.planning.application;

import com.example.productionmanagement.planning.domain.確定の証;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** ログインしている利用者と、今の日時で、確定の証を作る。 */
@Component
public class 確定の証の発行 {

    private final 操作者の提供 操作者;
    private final Clock 時計;

    public 確定の証の発行(操作者の提供 操作者, Clock 時計) {
        this.操作者 = 操作者;
        this.時計 = 時計;
    }

    確定の証 発行する() {
        return new 確定の証(LocalDateTime.now(時計), 操作者.ログインID());
    }
}
