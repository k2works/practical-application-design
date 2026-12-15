package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販路別販売条件の集まり。指定日に有効な条件があることが「販売できる」を表す。
 * 同じ販路の期間は重ならない。
 */
@ValueObject
public record 販売条件の履歴(List<販路別販売条件> 条件) {

    public 販売条件の履歴 {
        条件 = List.copyOf(条件);
    }

    public 販売条件の履歴(販路別販売条件 最初の条件) {
        this(List.of(最初の条件));
    }

    public Optional<単価> 有効な単価(販路 販路, LocalDate 指定日) {
        return 条件.stream()
                .filter(候補 -> 候補.有効(販路, 指定日))
                .findFirst()
                .map(販路別販売条件::単価);
    }

    /**
     * 新しい価格を加える。過去の日付は加えない。同じ販路で終了日のない前の価格は、新しい開始日の前日で閉じる。
     * 閉じたあとでも期間が重なる（開始日が同じ場合を含む）ときは加えない。
     */
    public 販売条件の履歴 追加(販路別販売条件 新しい条件, LocalDate 今日) {
        if (新しい条件.適用開始日().isBefore(今日)) {
            throw new 業務ルール違反("過去の日付の価格は登録できません。今日以降の日付にしてください");
        }
        List<販路別販売条件> 結果 = new ArrayList<>();
        for (販路別販売条件 既存 : 条件) {
            結果.add(前の価格なら閉じる(既存, 新しい条件));
        }
        if (結果.stream().anyMatch(既存 -> 既存.販路() == 新しい条件.販路() && 既存.期間().重なる(新しい条件.期間()))) {
            throw new 業務ルール違反("同じ販路の価格の期間が重なります。重ならない開始日にしてください");
        }
        結果.add(新しい条件);
        return new 販売条件の履歴(結果);
    }

    private static 販路別販売条件 前の価格なら閉じる(販路別販売条件 既存, 販路別販売条件 新しい条件) {
        boolean 閉じる = 既存.販路() == 新しい条件.販路()
                && 既存.期間().終了日がない()
                && 既存.適用開始日().isBefore(新しい条件.適用開始日());
        return 閉じる
                ? new 販路別販売条件(既存.販路(), 既存.単価(), 既存.期間().閉じる(新しい条件.適用開始日().minusDays(1)))
                : 既存;
    }
}
