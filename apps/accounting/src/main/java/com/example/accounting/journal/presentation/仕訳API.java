package com.example.accounting.journal.presentation;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.保存の結果;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仕訳の API。
 */
@RestController
public class 仕訳API {

    private final 下書きの保存 保存;

    public 仕訳API(下書きの保存 保存) {
        this.保存 = 保存;
    }

    /** 新しく保存したら 201、再送で保存済みの下書きを返すときは 200。 */
    @PostMapping("/api/v1/journals")
    ResponseEntity<下書きの応答> 下書きを保存する(@RequestBody 下書きの入力 入力, Principal principal) {
        保存の結果 結果 = 保存.保存する(入力.要求(), 入力.内容にする(), new 操作者(principal.getName()));
        return ResponseEntity.status(結果.新しく保存した() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(下書きの応答.下書きから作る(結果.下書き()));
    }
}
