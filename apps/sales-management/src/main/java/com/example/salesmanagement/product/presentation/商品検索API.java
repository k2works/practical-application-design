package com.example.salesmanagement.product.presentation;

import com.example.salesmanagement.product.application.商品の照会;
import com.example.salesmanagement.product.domain.商品;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.StreamSupport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店頭の商品の検索（US-04）。
 */
@RestController
@RequestMapping("/api/v1/products")
public class 商品検索API {

    private final 商品の照会 照会;
    private final Clock 時計;

    public 商品検索API(商品の照会 照会, Clock 時計) {
        this.照会 = 照会;
        this.時計 = 時計;
    }

    @GetMapping
    public List<候補> 探す(@RequestParam(defaultValue = "") String name) {
        LocalDate 今日 = LocalDate.now(時計);
        return StreamSupport.stream(照会.店頭で販売できる商品を探す(name.strip(), 今日).spliterator(), false)
                .map(商品 -> 候補(商品, 今日))
                .toList();
    }

    private static 候補 候補(商品 商品, LocalDate 今日) {
        return new 候補(
                商品.商品コード().値(),
                商品.内容().名称().名称(),
                商品.内容().扱い().販売単位().name(),
                商品.店頭の単価(今日).orElseThrow().金額().円(),
                商品.内容().税().税区分().name());
    }

    /** 検索の結果の 1 件。 */
    public record 候補(String productCode, String name, String saleUnit, long unitPrice, String taxType) {
    }
}
