package com.example.salesmanagement.security.application;

import com.example.salesmanagement.shared.採番;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/**
 * 社員コードを発番する。
 */
@Component
public class 社員の発番 {

    private static final String 採番コード = "EMPLOYEE";

    private final 採番 発番;
    private final Clock 時計;

    public 社員の発番(採番 発番, Clock 時計) {
        this.発番 = 発番;
        this.時計 = 時計;
    }

    String 次の社員コード() {
        return 発番.発番する(採番コード, LocalDate.now(時計));
    }
}
