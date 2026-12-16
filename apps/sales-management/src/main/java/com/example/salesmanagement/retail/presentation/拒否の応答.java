package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.shared.権限違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * 権限のない操作は、403 で断り、拒否を監査ログに残す。画面と API で、同じ断り方にそろえる。
 */
@Component
class 拒否の応答 {

    private final 監査の記録 監査;

    拒否の応答(監査の記録 監査) {
        this.監査 = 監査;
    }

    /** 拒否を監査へ残し、投げる例外を返す。呼び出し側は {@code throw 拒否.断る(...)} と書く。 */
    ResponseStatusException 断る(権限違反 違反, 記録の対象 対象) {
        監査.記録する(監査操作.拒否, 対象, 違反.getMessage());
        return new ResponseStatusException(HttpStatus.FORBIDDEN, 違反.getMessage(), 違反);
    }
}
