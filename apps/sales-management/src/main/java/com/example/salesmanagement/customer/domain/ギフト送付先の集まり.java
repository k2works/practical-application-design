package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 1 人の顧客のギフト送付先の集まり（顧客の集約の中のコレクションオブジェクト）。有効なものは 10 件まで（Q24）。
 * 無効にしたものは数えない（Q25）。足す・直す・無効にする・戻すが「できるか」の判断は、ここが持つ。
 * 保管庫は、判断を通った操作を書くだけ。
 */
@ValueObject
public record ギフト送付先の集まり(List<ギフト送付先> 全部) {

    public static final int 上限 = 10;

    private static final String 見つからない = "ギフト送付先が見つかりません";

    public ギフト送付先の集まり {
        全部 = List.copyOf(全部);
    }

    public ギフト送付先の集まり 有効なもの() {
        return new ギフト送付先の集まり(全部.stream().filter(ギフト送付先::有効).toList());
    }

    public ギフト送付先の集まり 無効なもの() {
        return new ギフト送付先の集まり(全部.stream().filter(送付先 -> !送付先.有効()).toList());
    }

    public int 有効な件数() {
        return 有効なもの().全部().size();
    }

    /** その番号の有効な送付先があれば、宛名・住所・電話番号を直せる。 */
    public void 直せることを確かめる(int 番号) {
        有効な番号を確かめる(番号);
    }

    /** その番号の有効な送付先があれば、無効にできる。 */
    public void 無効にできることを確かめる(int 番号) {
        有効な番号を確かめる(番号);
    }

    /** その番号の無効な送付先があり、有効な件数が上限に満たなければ、戻せる。上限のときは、直す手がかりをつけて断る。 */
    public void 戻せることを確かめる(int 番号) {
        if (無効なもの().全部().stream().noneMatch(送付先 -> 送付先.番号() == 番号)) {
            throw new 業務ルール違反(見つからない);
        }
        足せることを確かめる();
    }

    private void 有効な番号を確かめる(int 番号) {
        if (有効なもの().全部().stream().noneMatch(送付先 -> 送付先.番号() == 番号)) {
            throw new 業務ルール違反(見つからない);
        }
    }

    /** もう 1 件足せるかを確かめる。足せないときは、直す手がかりをつけて断る。 */
    public void 足せることを確かめる() {
        if (有効な件数() >= 上限) {
            throw new 業務ルール違反("ギフト送付先は 10 件までです。使わないものを無効にしてください");
        }
    }
}
