package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/**
 * 一括の確定。
 * 1 件ずつ別のトランザクションで確定し、失敗した仕訳は下書きに残して理由を返す。
 */
@Service
public class 一括の確定 {

    private static final Logger LOG = LoggerFactory.getLogger(一括の確定.class);
    private static final String 結果不明 = "確定できたか確認できません。一覧で状態を確かめてください。";

    private final 仕訳の確定 確定;

    public 一括の確定(仕訳の確定 確定) {
        this.確定 = 確定;
    }

    public 一括確定の結果 まとめて確定する(List<確定の指示> 指示, 操作者 操作者) {
        List<確定仕訳> 確定した = new ArrayList<>();
        List<一括確定の結果.失敗> できなかった = new ArrayList<>();
        for (確定の指示 一件 : 指示) {
            try {
                確定した.add(確定.確定する(一件.番号(), 一件.版(), 一件.要求(), 操作者));
            } catch (業務ルール違反 e) {
                できなかった.add(new 一括確定の結果.失敗(一件.番号(), e.getMessage()));
            } catch (DataAccessException | TransactionException e) {
                // ここで止めると、先に確定した分が利用者に伝わらない。
                記録する(一件.番号(), e);
                できなかった.add(new 一括確定の結果.失敗(一件.番号(), 結果不明));
            }
        }
        return new 一括確定の結果(確定した, できなかった);
    }

    private static void 記録する(仕訳ID 番号, RuntimeException e) {
        if (LOG.isErrorEnabled()) {
            LOG.error("一括の確定で、仕訳 {} を確定できたか分かりません", 番号.値(), e);
        }
    }
}
