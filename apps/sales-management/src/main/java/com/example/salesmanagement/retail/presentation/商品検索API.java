package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.product.domain.店頭の商品;
import com.example.salesmanagement.retail.application.店頭の商品の検索;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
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

    private final 店頭の商品の検索 検索;
    private final Clock 時計;

    public 商品検索API(店頭の商品の検索 検索, Clock 時計) {
        this.検索 = 検索;
        this.時計 = 時計;
    }

    /** 区分（category）は、あれば絞り込む。並びは、直近 30 日によく売れた順。 */
    @GetMapping
    public List<候補> 探す(
            @RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "") String category) {
        LocalDate 今日 = LocalDate.now(時計);
        return 検索.探す(name.strip(), category.strip(), 今日).店頭の商品(今日)
                .map(商品検索API::候補)
                .toList();
    }

    private static 候補 候補(店頭の商品 商品) {
        return new 候補(
                商品.商品コード().値(),
                商品.名称(),
                商品.販売単位().name(),
                商品.単価().金額().円(),
                商品.税区分().name());
    }

    /** 検索の結果の 1 件。 */
    public record 候補(String productCode, String name, String saleUnit, long unitPrice, String taxType) {
    }
}
