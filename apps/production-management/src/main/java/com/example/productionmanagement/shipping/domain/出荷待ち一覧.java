package com.example.productionmanagement.shipping.domain;

import java.util.function.Function;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.inventory.domain.引当の残り一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Optional;
import java.util.Comparator;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷の指示を待っている受注明細。納期の早い順に並ぶ。 */
@ValueObject
public record 出荷待ち一覧(List<出荷待ち> 値) {

    public 出荷待ち一覧 {
        値 = List.copyOf(値);
    }

    /** 同じ納品先の明細を、一つの出荷にする。納期の早い明細に合わせて、出荷日を確かめる。 */
    public 出荷 指示する(指示の内容 内容, Function<受注明細番号, 引当の残り一覧> 引当を読む, 出荷の証 証) {
        出荷待ち 急ぎ = 値.stream().min(Comparator.comparing(出荷待ち::納期))
                .orElseThrow(() -> new 業務ルール違反("受注明細を選び直してください"));
        if (値.stream().anyMatch(待ち -> !待ち.届け先().同じ納品先(急ぎ.届け先()))) {
            throw new 業務ルール違反("一つの出荷にまとめられるのは、同じ納品先の明細だけです");
        }
        急ぎ.出荷日を確かめる(内容, 証.指示日());
        List<受注明細番号> 番号 = 値.stream().map(出荷待ち::受注明細).toList();
        return new 出荷(証.番号(), new 出荷する受注明細(番号),
                内容.出荷予定日(), 内容.要求(), 出荷明細一覧.作る(番号, 引当を読む), 出荷状態.出荷指示);
    }

    /** 指定のない項目では、絞らない。 */
    public 出荷待ち一覧 絞る(Optional<LocalDate> から, Optional<LocalDate> まで, Optional<String> 顧客コード) {
        return new 出荷待ち一覧(値.stream()
                .filter(待ち -> から.map(日 -> !待ち.納期().isBefore(日)).orElse(true))
                .filter(待ち -> まで.map(日 -> !待ち.納期().isAfter(日)).orElse(true))
                .filter(待ち -> 顧客コード.map(待ち.届け先().顧客コード()::equals).orElse(true))
                .toList());
    }

    public 出荷待ち一覧 同じ納品先のほかの明細(出荷待ち 基準) {
        return new 出荷待ち一覧(値.stream()
                .filter(待ち -> !待ち.受注明細().equals(基準.受注明細()) && 待ち.届け先().同じ納品先(基準.届け先()))
                .toList());
    }
}
