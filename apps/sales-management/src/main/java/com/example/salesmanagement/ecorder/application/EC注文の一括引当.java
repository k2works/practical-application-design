package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 複数の EC 注文を、1 件ずつ別の取引で引き当てる。1 件が断られても、ほかの注文には響かない。
 * 結果は、注文ごとに、引当済・引当待ち・対象外（理由つき）。
 */
@Service
public class EC注文の一括引当 {

    private final EC注文の引当 引当;

    public EC注文の一括引当(EC注文の引当 引当) {
        this.引当 = 引当;
    }

    public 一括引当の結果 引き当てる(List<EC注文番号> 番号) {
        return new 一括引当の結果(番号.stream().map(this::一件).toList());
    }

    private 引当の行結果 一件(EC注文番号 番号) {
        try {
            return new 引当の行結果(番号, 引当.引き当てる(番号).name());
        } catch (業務ルール違反 断り) {
            return new 引当の行結果(番号, "対象外：" + 断り.getMessage());
        }
    }
}
