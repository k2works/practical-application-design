package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 1 つの注文の名寄せの行（古い順）。いまの統合先は、いちばん新しい行が統合ならその顧客、解除なら無し。
 * 確定済みの販売の顧客は変えない（行を足すだけ。F6）。
 */
@ValueObject
public record 名寄せの履歴(List<名寄せの行> 行) {

    public 名寄せの履歴 {
        行 = List.copyOf(行);
    }

    public Optional<顧客番号> 現在の統合先() {
        if (行.isEmpty()) {
            return Optional.empty();
        }
        名寄せの行 最後 = 行.get(行.size() - 1);
        return 最後.種類() == 名寄せの種類.統合 ? Optional.of(最後.顧客()) : Optional.empty();
    }

    public 名寄せの行 統合する(EC注文番号 注文, 顧客番号 顧客) {
        if (現在の統合先().isPresent()) {
            throw new 業務ルール違反("この注文は、すでに統合しています。先に解除してください");
        }
        return new 名寄せの行(注文, 顧客, 名寄せの種類.統合);
    }

    public 名寄せの行 解除する(EC注文番号 注文, Optional<解除の理由> 理由) {
        顧客番号 統合先 = 現在の統合先().orElseThrow(() -> new 業務ルール違反("この注文は、統合していません"));
        return new 名寄せの行(注文, 統合先, 名寄せの種類.解除, 理由);
    }
}
