package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.planning.domain.引当の選択;
import com.example.productionmanagement.planning.domain.突合の明細一覧;
import com.example.productionmanagement.planning.domain.選んだ受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** 引き当てる受注明細として、画面から送られた値。lines は「受注番号/行」の並び。 */
public record 引当の入力(String request, List<String> lines) {

    public 引当の入力 {
        request = Objects.requireNonNullElse(request, "");
        lines = List.copyOf(Objects.requireNonNullElse(lines, List.of()));
    }

    /** 在庫が割り当たる受注明細を、選んだ状態で開く。 */
    static 引当の入力 初めて(突合の明細一覧 明細) {
        return new 引当の入力(UUID.randomUUID().toString(), 明細.値().stream()
                .filter(突合 -> !突合.候補().値().isEmpty()).map(突合の明細の表示::番号).toList());
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    引当の入力 入れ直す() {
        return new 引当の入力(UUID.randomUUID().toString(), lines);
    }

    引当の選択 選択(製品コード 製品) {
        return new 引当の選択(製品, new 選んだ受注明細(lines.stream().map(引当の入力::番号を読む).toList()),
                確定要求ID.読む(request));
    }

    static 受注明細番号 番号を読む(String 入力) {
        int 区切り = 入力.lastIndexOf('/');
        try {
            return new 受注明細番号(new 受注番号(入力.substring(0, Math.max(0, 区切り))),
                    Integer.parseInt(入力.substring(区切り + 1)));
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) new 業務ルール違反("受注明細を選び直してください").initCause(例外);
        }
    }
}
