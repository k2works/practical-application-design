package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shipping.domain.納品数量一覧;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shipping.domain.納品数量;
import java.util.stream.IntStream;
import java.util.List;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** 納品実績として、画面から送られた値。 */
public record 納品の入力(String request, String shippedOn, String deliveredOn, List<String> lines,
        List<String> quantities) {

    public 納品の入力 {
        request = Objects.requireNonNullElse(request, "");
        shippedOn = Objects.requireNonNullElse(shippedOn, "");
        deliveredOn = Objects.requireNonNullElse(deliveredOn, "");
        lines = lines == null ? List.of() : List.copyOf(lines);
        quantities = quantities == null ? List.of() : List.copyOf(quantities);
    }

    static 納品の入力 既定(LocalDate 今日) {
        return new 納品の入力(UUID.randomUUID().toString(), 今日.toString(), 今日.toString(), List.of(), List.of());
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    納品の入力 入れ直す() {
        return new 納品の入力(UUID.randomUUID().toString(), shippedOn, deliveredOn, lines, quantities);
    }

    納品実績 実績() {
        return new 納品実績(new 入力の文字列("出荷日", shippedOn).日付(), new 入力の文字列("納品日", deliveredOn).日付(),
                確定要求ID.読む(request), 数量());
    }

    /** 明細と数は、同じ順で届く。 */
    private 納品数量一覧 数量() {
        if (lines.size() != quantities.size()) {
            throw new 業務ルール違反("納品した数を入力してください");
        }
        return new 納品数量一覧(IntStream.range(0, lines.size())
                .mapToObj(位置 -> new 納品数量(受注明細の入力.読む(lines.get(位置)), 数(quantities.get(位置))))
                .toList());
    }

    private static int 数(String 値) {
        if (!値.matches("\\d{1,9}")) {
            throw new 業務ルール違反("納品した数を入力してください");
        }
        return Integer.parseInt(値);
    }
}
