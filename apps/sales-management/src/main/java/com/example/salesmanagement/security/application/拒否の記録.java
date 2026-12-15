package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.監査操作;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/**
 * 権限のない要求を拒否したことを、監査ログに残す（US-25）。
 * 誰が・どの URL に・何を試みたかを残す。電話番号のような個人情報が付くことがあるので、クエリは残さない。
 */
@Service
public class 拒否の記録 {

    private final 監査の記録係 監査;
    private final Clock 時計;

    public 拒否の記録(監査の記録係 監査, Clock 時計) {
        this.監査 = 監査;
        this.時計 = 時計;
    }

    public void 記録する(String ログインID, String 方式, String パス) {
        監査.残す(new 監査記録(
                ログインID, 監査操作.拒否, 記録の結果.失敗, new 記録の対象("URL", パス), LocalDateTime.now(時計),
                方式 + " " + パス));
    }
}
