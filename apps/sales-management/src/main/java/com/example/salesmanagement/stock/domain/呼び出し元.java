package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 呼び出し元。引当を求めた伝票の種別と番号（出庫指示、製造など）。
 */
@ValueObject
public record 呼び出し元(String 種別, String 番号) {

    public 呼び出し元 {
        if (種別 == null || 種別.isBlank() || 番号 == null || 番号.isBlank()) {
            throw new 業務ルール違反("引当の呼び出し元（種別と番号）がありません");
        }
    }
}
