package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の明細の集まり。1 行以上。 */
@ValueObject
public record EC注文明細の一覧(List<EC注文明細> 行) {

    public EC注文明細の一覧 {
        if (行.isEmpty()) {
            throw new 業務ルール違反("明細が 1 行も無い注文は、取り込めません");
        }
        行 = List.copyOf(行);
    }

    public Stream<EC注文明細> 明細() {
        return 行.stream();
    }
}
