package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 期首残高の API。
 */
@RestController
public class 期首残高API {

    private final 期首残高の登録 登録;

    public 期首残高API(期首残高の登録 登録) {
        this.登録 = 登録;
    }

    /** 同じ要求の再送にも、最初と同じ応答を返す。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/api/v1/opening-balance")
    期首残高の応答 登録する(@RequestBody 期首残高の入力 入力, Principal principal) {
        確定仕訳 仕訳 = 登録.登録する(
                new 保存要求ID(入力.requestId()), 入力.明細にする(), new 操作者(principal.getName()));
        return new 期首残高の応答(仕訳.番号().値(), 仕訳.通し番号().値());
    }
}
