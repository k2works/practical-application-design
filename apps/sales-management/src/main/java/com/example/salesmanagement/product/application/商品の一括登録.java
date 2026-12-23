package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品をまとめて登録する（US-06）。規則と監査は、1 件ずつの登録と同じ。
 */
@Service
public class 商品の一括登録 {

    private final 商品の登録 登録;
    private final 商品リポジトリ 商品一覧;

    public 商品の一括登録(商品の登録 登録, 商品リポジトリ 商品一覧) {
        this.登録 = 登録;
        this.商品一覧 = 商品一覧;
    }

    /** 誤りのある行は登録しない。ほかの行を登録するかは、登録の仕方が決める。登録は 1 つの取引で行う。 */
    @Transactional
    public 取込の結果 登録する(取込のファイル ファイル, 登録の仕方 仕方) {
        List<取込の商品> 登録できる行 = new ArrayList<>();
        List<行の誤り> 登録できない行 = new ArrayList<>();
        Map<String, Integer> 商品名の行 = new HashMap<>();
        for (取込の商品 商品 : ファイル.商品()) {
            String 名称 = 商品.内容().名称().名称();
            理由(商品, 商品名の行).ifPresentOrElse(
                    理由 -> 登録できない行.add(new 行の誤り(商品.行番号(), 名称, 理由)),
                    () -> {
                        登録できる行.add(商品);
                        商品名の行.put(名称, 商品.行番号());
                    });
        }
        行の誤り一覧 誤り = ファイル.読めない行().合わせる(new 行の誤り一覧(登録できない行));
        if (仕方 == 登録の仕方.全部の行が正しいときだけ && 誤り.ある()) {
            return new 取込の結果(0, 誤り);
        }
        登録できる行.forEach(商品 -> 登録.CSVの行として登録する(商品.内容(), 商品.店頭の単価(), 商品.行番号()));
        return new 取込の結果(登録できる行.size(), 誤り);
    }

    /** 商品名を押さえるのは、登録できる行だけ。誤りの行があっても、同じ名前の正しい行は登録できる。 */
    private Optional<String> 理由(取込の商品 商品, Map<String, Integer> 商品名の行) {
        String 名称 = 商品.内容().名称().名称();
        return 登録.登録できない理由(商品.内容())
                .or(() -> Optional.ofNullable(商品名の行.get(名称)).map(行番号 -> 行番号 + " 行目と同じ商品名です"))
                .or(() -> Optional.of("同じ商品名の商品が登録されています")
                        .filter(理由 -> 商品一覧.同じ名称の商品がある(名称)));
    }
}
