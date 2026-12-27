package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.保存要求の内容違い;
import com.example.accounting.journal.domain.保存要求の重複;
import com.example.accounting.shared.操作者;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * 下書きの保存。
 * 同じ保存要求が何度届いても、下書きを 1 件だけにする。
 */
@Service
public class 下書きの保存 {

    private final 下書きの登録 登録;

    public 下書きの保存(下書きの登録 登録) {
        this.登録 = 登録;
    }

    /** 同時に届いて先を越されたときは、トランザクションを分けて、先に残った下書きを読む。 */
    public 保存の結果 保存する(保存要求ID 要求, 仕訳の内容 内容, 操作者 操作者) {
        Optional<版のある下書き> 保存済み = 登録.保存済みの下書き(要求);
        if (保存済み.isPresent()) {
            return 再送に答える(保存済み.get(), 内容, 操作者);
        }
        try {
            版のある下書き 新しい = 登録.登録する(要求, 内容, 操作者);
            return new 保存の結果(新しい.下書き(), 新しい.版(), true);
        } catch (保存要求の重複 e) {
            return 再送に答える(登録.保存済みの下書き(要求).orElseThrow(() -> e), 内容, 操作者);
        }
    }

    private static 保存の結果 再送に答える(版のある下書き 保存済み, 仕訳の内容 内容, 操作者 操作者) {
        if (!保存済み.下書き().同じ入力である(内容, 操作者)) {
            throw new 保存要求の内容違い();
        }
        return new 保存の結果(保存済み.下書き(), 保存済み.版(), false);
    }
}
