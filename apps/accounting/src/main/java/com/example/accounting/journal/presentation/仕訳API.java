package com.example.accounting.journal.presentation;

import org.springframework.web.bind.annotation.GetMapping;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.journal.application.仕訳内容の受け入れ;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.example.accounting.journal.application.下書きの変更;
import com.example.accounting.journal.application.版のある下書き;
import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.保存の結果;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.shared.必要な操作;
import com.example.accounting.shared.操作;
import com.example.accounting.shared.操作者;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仕訳の API。
 */
@RestController
public class 仕訳API {

    private final 下書きの保存 保存;
    private final 仕訳の確定 確定;
    private final 下書きの変更 変更;
    private final 仕訳内容の受け入れ 受け入れ;

    public 仕訳API(下書きの保存 保存, 仕訳の確定 確定, 下書きの変更 変更, 仕訳内容の受け入れ 受け入れ) {
        this.受け入れ = 受け入れ;
        this.変更 = 変更;
        this.保存 = 保存;
        this.確定 = 確定;
    }

    /** 新しく保存したら 201、再送で保存済みの仕訳を返すときは 200。再送の前に確定していれば、確定の状態で返す。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/api/v1/journals")
    ResponseEntity<下書きの応答> 下書きを保存する(@RequestBody 下書きの入力 入力, Principal principal) {
        保存の結果 結果 = 保存.保存する(入力.要求(), 入力.内容にする(), new 操作者(principal.getName()));
        下書きの応答 応答 = 下書きの応答.下書きから作る(結果.下書き(), 結果.版());
        return ResponseEntity.status(結果.新しく保存した() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(確定.確定した仕訳(結果.下書き().番号()).map(応答::確定済みにする).orElse(応答));
    }

    /** 同じ要求の再送にも、最初と同じ応答を返す。 */
    @必要な操作(操作.仕訳の記帳)
    @PostMapping("/api/v1/journals/{id}/confirm")
    確定の応答 確定する(@PathVariable("id") int id, @RequestBody 確定の入力 入力, Principal principal) {
        return 確定の応答.仕訳から作る(
                確定.確定する(new 仕訳ID(id), 入力.版(), 入力.要求(), new 操作者(principal.getName())));
    }

    @必要な操作(操作.仕訳の記帳)
    @PutMapping("/api/v1/journals/{id}")
    下書きの応答 下書きを直す(@PathVariable("id") int id, @RequestBody 下書きの入力 入力, Principal principal) {
        版のある下書き 直した = 変更.直す(
                new 仕訳ID(id), 入力.version(), 入力.内容にする(), new 操作者(principal.getName()));
        return 下書きの応答.下書きから作る(直した.下書き(), 直した.版());
    }

    @必要な操作(操作.仕訳の記帳)
    @DeleteMapping("/api/v1/journals/{id}")
    ResponseEntity<Void> 下書きを削除する(
            @PathVariable("id") int id, @RequestParam("version") int version, Principal principal) {
        変更.削除する(new 仕訳ID(id), version, new 操作者(principal.getName()));
        return ResponseEntity.noContent().build();
    }

    /** 入力の途中で聞かれる。最後の判断は、保存のときの検査で行う。 */
    @必要な操作(操作.仕訳の記帳)
    @GetMapping("/api/v1/journals/entry-date")
    起票日の応答 起票日に記帳できるか(@RequestParam("date") String date) {
        try {
            受け入れ.記帳する期間(下書きの入力.起票日を読む(date));
            return new 起票日の応答(true, "");
        } catch (起票日の誤り e) {
            return new 起票日の応答(false, e.getMessage());
        }
    }
}
