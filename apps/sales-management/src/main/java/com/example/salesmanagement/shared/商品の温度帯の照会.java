package com.example.salesmanagement.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 商品の温度帯（常温・冷蔵・冷凍）の窓口。商品のデータは product が持つので、EC 注文のコンテキストが知るのは
 * この口だけ（ADR-015）。
 */
@Service
@FunctionalInterface
public interface 商品の温度帯の照会 {

    /** 商品の温度帯の名前。商品がなければ空。 */
    Optional<String> 温度帯(商品コード 商品コード);
}
