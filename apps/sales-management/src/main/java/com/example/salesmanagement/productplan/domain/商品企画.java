package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.util.Optional;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 商品企画（集約ルート）。狙い・想定販路を持ち、試作の記録を重ねて、採用か見送りかを決める。
 * 値は変えず、操作は新しい企画を返す。遷移できないときは、何も変えず業務ルール違反にする。
 */
@AggregateRoot
public record 商品企画(@Identity 企画番号 番号, String 名称, String 狙い, String 想定販路, 企画の状態 状態,
        試作の記録の一覧 試作, String 理由) {

    public static 商品企画 起こす(企画番号 番号, String 名称, String 狙い, String 想定販路) {
        要る("名称", 名称, 100);
        要る("狙い", 狙い, 500);
        if (想定販路 != null && 想定販路.strip().length() > 200) {
            throw new 業務ルール違反("想定販路は、200 文字までです");
        }
        return new 商品企画(番号, 名称.strip(), 狙い.strip(), 想定販路 == null ? "" : 想定販路.strip(), 企画の状態.企画中, 試作の記録の一覧.なし(), "");
    }

    private static final String 改良の印 = "（改良）";
    private static final int 名称の上限 = 100;

    /** 改良の企画の名称。元の名称に「（改良）」を付ける。名称の上限（100 文字）を超えるときは、元の名称を切り詰める。 */
    public String 改良の名称() {
        int 元の上限 = 名称の上限 - 改良の印.length();
        return (名称.length() > 元の上限 ? 名称.substring(0, 元の上限) : 名称) + 改良の印;
    }

    /** 試作を記録する。企画中・試作評価のときだけ。試作評価になる。 */
    public 商品企画 試作を記録する(試作の記録 記録) {
        return 進める(企画の状態.試作評価, 試作.加える(記録), 理由, "試作を記録できるのは、企画中・試作評価のときだけです");
    }

    /** 採用する。試作評価のときだけ。理由が要る。 */
    public 商品企画 採用する(String 採用の理由) {
        要る("理由", 採用の理由, 500);
        return 進める(企画の状態.採用, 試作, 採用の理由.strip(), "採用できるのは、試作評価のときだけです");
    }

    /** 見送る。商品にする前（企画中・試作評価・採用）のときだけ。理由が要る。 */
    public 商品企画 見送る(String 見送りの理由) {
        要る("理由", 見送りの理由, 500);
        return 進める(企画の状態.見送り, 試作, 見送りの理由.strip(),
                "見送れるのは、商品にする前（企画中・試作評価・採用）のときだけです");
    }

    /** 商品の標準原価にする、いちばん新しい試作の原価の見込み。 */
    public Optional<金額> 標準原価() {
        return 試作.最新の試作の原価();
    }

    /** 商品として登録できた。採用のあとだけ。 */
    public 商品企画 商品登録済にする() {
        return 進める(企画の状態.商品登録済, 試作, 理由, "商品登録済にできるのは、採用のあとだけです");
    }

    /** 販売が始まった。商品登録済のあとだけ。 */
    public 商品企画 販売中にする() {
        return 進める(企画の状態.販売中, 試作, 理由, "販売中にできるのは、商品登録済のあとだけです");
    }

    private 商品企画 進める(企画の状態 先, 試作の記録の一覧 新しい試作, String 新しい理由, String 断る文) {
        if (!状態.進められる(先)) {
            throw new 業務ルール違反(断る文 + "（いまは「" + 状態 + "」）");
        }
        return new 商品企画(番号, 名称, 狙い, 想定販路, 先, 新しい試作, 新しい理由);
    }

    private static void 要る(String 項目, String 値, int 上限) {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反(項目 + "がありません");
        }
        if (値.strip().length() > 上限) {
            throw new 業務ルール違反(項目 + "は、" + 上限 + " 文字までです");
        }
    }
}
