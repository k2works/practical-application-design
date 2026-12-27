package com.example.accounting.journal.application;

import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 一括の確定。
 * 1 件ずつ別のトランザクションで確定し、失敗した仕訳は下書きに残して理由を返す。
 */
@Service
public class 一括の確定 {

    private final 仕訳の確定 確定;

    public 一括の確定(仕訳の確定 確定) {
        this.確定 = 確定;
    }

    public 一括確定の結果 まとめて確定する(List<確定の指示> 指示, 操作者 操作者) {
        List<確定仕訳> 確定した = new ArrayList<>();
        List<一括確定の結果.失敗> できなかった = new ArrayList<>();
        for (確定の指示 一件 : 指示) {
            try {
                確定した.add(確定.確定する(一件.番号(), 一件.要求(), 操作者));
            } catch (業務ルール違反 e) {
                できなかった.add(new 一括確定の結果.失敗(一件.番号(), e.getMessage()));
            }
        }
        return new 一括確定の結果(確定した, できなかった);
    }
}
