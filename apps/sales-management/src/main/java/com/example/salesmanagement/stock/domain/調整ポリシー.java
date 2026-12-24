package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.Service;

/**
 * 調整ポリシー（Policy）。数えた結果を、帳簿と突き合わせて、棚卸の明細にする。
 * 数え忘れ・帳簿が動いたロット・理由の抜け・期限が切れていない廃棄を、断る。
 */
@Service
public final class 調整ポリシー {

    private static final int 備考の最大の長さ = 200;

    private 調整ポリシー() {
    }

    static 棚卸の確定 確定を決める(棚卸番号 番号, 帳簿の一覧 帳簿, 数えた結果の一覧 数えた結果, LocalDate 今日) {
        帳簿にないロットを断る(帳簿, 数えた結果);
        List<棚卸明細> 明細 = 帳簿.行().stream().map(行 -> 明細にする(行, 数えた結果, 今日)).toList();
        return new 棚卸の確定(番号, 今日, new 棚卸明細の一覧(明細));
    }

    private static void 帳簿にないロットを断る(帳簿の一覧 帳簿, 数えた結果の一覧 数えた結果) {
        数えた結果.結果().stream().filter(結果 -> 帳簿.ロットで探す(結果.ロット()).isEmpty()).findFirst().ifPresent(結果 -> {
            throw new 業務ルール違反("ロット " + 結果.ロット().表示() + " は、この保管場所の帳簿にありません");
        });
    }

    private static 棚卸明細 明細にする(帳簿の行 行, 数えた結果の一覧 数えた結果, LocalDate 今日) {
        String ロット = 行.ロット().表示();
        数えた結果 結果 = 数えた結果.ロットで探す(行.ロット())
                .orElseThrow(() -> new 業務ルール違反("ロット " + ロット + " を数えていません"));
        if (結果.見た帳簿数() != 行.残数()) {
            throw new 業務ルール違反("ロット " + ロット + " の残数が、棚卸の開始のあとで動きました。"
                    + "今の残数は " + 行.残数() + " です。数え直して、実数を入れ直してください");
        }
        return 結果.廃棄() ? 廃棄の明細(行, 今日) : 数えた明細(行, 結果);
    }

    private static 棚卸明細 廃棄の明細(帳簿の行 行, LocalDate 今日) {
        if (!行.期限().切れている(今日)) {
            throw new 業務ルール違反("ロット " + 行.ロット().表示() + " は期限が切れていないので、廃棄にできません。"
                    + "数が合わないときは、実数と理由を入れてください");
        }
        return new 棚卸明細(行.ロット(), 行.残数(), 0, null, null, true);
    }

    private static 棚卸明細 数えた明細(帳簿の行 行, 数えた結果 結果) {
        String ロット = 行.ロット().表示();
        if (結果.実数() == null) {
            throw new 業務ルール違反("ロット " + ロット + " の実数を入力してください");
        }
        if (結果.実数() < 0) {
            throw new 業務ルール違反("ロット " + ロット + " の実数は 0 以上で入力してください");
        }
        if (結果.実数() == 行.残数()) {
            return new 棚卸明細(行.ロット(), 行.残数(), 結果.実数(), null, null, false);
        }
        理由を確かめる(ロット, 結果);
        return new 棚卸明細(行.ロット(), 行.残数(), 結果.実数(), 結果.理由(), 備考(結果), false);
    }

    private static void 理由を確かめる(String ロット, 数えた結果 結果) {
        if (結果.理由() == null) {
            throw new 業務ルール違反("ロット " + ロット + " は数が合いません。差異の理由を選んでください");
        }
        if (結果.理由() == 差異理由.その他 && 備考(結果) == null) {
            throw new 業務ルール違反("ロット " + ロット + " の理由が「その他」です。備考を入力してください");
        }
        if (結果.備考() != null && 結果.備考().strip().length() > 備考の最大の長さ) {
            throw new 業務ルール違反("備考は " + 備考の最大の長さ + " 字までです");
        }
    }

    private static String 備考(数えた結果 結果) {
        return 結果.備考() == null || 結果.備考().isBlank() ? null : 結果.備考().strip();
    }
}
