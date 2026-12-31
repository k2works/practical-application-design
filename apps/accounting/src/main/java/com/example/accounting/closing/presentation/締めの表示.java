package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの詳細;
import com.example.accounting.period.domain.締めの操作;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 選んだ期間の、締めの条件、訂正と決算整理、できる操作。 */
public record 締めの表示(期間の欄 期間, String 開始日, String 終了日, int 未確定の件数, String 前の期間,
                    List<String> 理由, String 最後の操作, int 最後の操作の番号, boolean 申請できる, boolean 申請中,
                    List<要確認の欄> 要確認, List<String> 履歴, boolean 期首残高の承知が要る) {

    private static final DateTimeFormatter 日時 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public 締めの表示 {
        理由 = List.copyOf(理由);
        要確認 = List.copyOf(要確認);
        履歴 = List.copyOf(履歴);
    }

    static 締めの表示 詳細から作る(締めの詳細 詳細) {
        var 対象 = 詳細.対象().期間();
        var 条件 = 詳細.条件();
        String 操作 = 詳細.最後の操作().map(締めの表示::操作の文).orElse("");
        return new 締めの表示(期間の欄.対象から作る(詳細.対象()), 対象.範囲().開始日().toString(),
                対象.範囲().終了日().toString(), 条件.未確定の件数(),
                条件.前の期間の状態().map(Enum::name).orElse("前の期間なし"),
                対象.記帳できる() ? 条件.満たさない理由().toList() : List.of(), 操作, 詳細.最後の操作の番号(),
                対象.締めを申請できる(条件), 対象.締めの申請中である(),
                詳細.要確認().stream().map(要確認の欄::仕訳から作る).toList(),
                詳細.履歴().stream().map(締めの表示::操作の文).toList(), 条件.期首残高の承知が要る());
    }

    private static String 操作の文(締めの操作 操作) {
        return "%s：%s %s".formatted(操作.操作(), 操作.操作日時().format(日時), 操作.ログインID())
                + 操作.理由().map(理由 -> "\u3000理由：" + 理由.値()).orElse("");
    }
}
