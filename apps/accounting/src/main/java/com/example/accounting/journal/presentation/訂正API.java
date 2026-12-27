package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.訂正の経緯の照会;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仕訳の訂正の API。
 */
@RestController
public class 訂正API {

    private final 仕訳の訂正 訂正;
    private final 訂正の経緯の照会 経緯;

    public 訂正API(仕訳の訂正 訂正, 訂正の経緯の照会 経緯) {
        this.訂正 = 訂正;
        this.経緯 = 経緯;
    }

    /** 同じ要求の再送にも、最初と同じ応答を返す。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/api/v1/journals/{id}/correction")
    訂正の応答 訂正する(@PathVariable("id") int id, @RequestBody 訂正の入力 入力, Principal principal) {
        仕訳ID 元 = new 仕訳ID(id);
        訂正.訂正する(入力.指示にする(元), new 操作者(principal.getName()));
        return 訂正の応答.説明から作る(経緯.見る(元).受けた訂正().orElseThrow(仕訳の不在::new));
    }
}
