package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.差異理由;
import com.example.salesmanagement.stock.domain.数えた結果;
import com.example.salesmanagement.stock.domain.数えた結果の一覧;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * 数える表の入力。ロットごとに、同じ順で並ぶ。画面に戻すとき入力を残すため、文字列のまま持つ。
 * discard は、廃棄にする行（0 から）の番号。
 */
public record 棚卸のフォーム(
        List<String> lotProduct, List<String> lotNumber, List<String> bookQty, List<String> actual,
        List<String> reason, List<String> note, List<String> discard) {

    public 棚卸のフォーム {
        lotProduct = lotProduct == null ? List.of() : List.copyOf(lotProduct);
        lotNumber = lotNumber == null ? List.of() : List.copyOf(lotNumber);
        bookQty = bookQty == null ? List.of() : List.copyOf(bookQty);
        actual = actual == null ? List.of() : List.copyOf(actual);
        reason = reason == null ? List.of() : List.copyOf(reason);
        note = note == null ? List.of() : List.copyOf(note);
        discard = discard == null ? List.of() : List.copyOf(discard);
    }

    /** 数えた結果にする。形の誤り（数字でない、理由の名前が違う）は、業務ルール違反にする。 */
    public 数えた結果の一覧 数えた結果にする() {
        return new 数えた結果の一覧(IntStream.range(0, lotProduct.size()).mapToObj(this::数えた結果).toList());
    }

    /** 同じロットで入れた入力。なければ空。 */
    public Optional<行の入力> 入力(String 商品, String ロット) {
        return IntStream.range(0, lotProduct.size())
                .filter(行 -> lotProduct.get(行).equals(商品) && 値(lotNumber, 行).equals(ロット))
                .mapToObj(行 -> new 行の入力(整数(値(bookQty, 行)), 値(actual, 行), 値(reason, 行), 値(note, 行),
                        discard.contains(String.valueOf(行))))
                .findFirst();
    }

    private 数えた結果 数えた結果(int 行) {
        boolean 廃棄 = discard.contains(String.valueOf(行));
        ロットの鍵 鍵 = new ロットの鍵(new 商品コード(値(lotProduct, 行)), new ロット番号(値(lotNumber, 行)));
        return new 数えた結果(鍵, 整数(値(bookQty, 行)), 廃棄 ? null : 実数(値(actual, 行)), 理由(値(reason, 行)), 値(note, 行), 廃棄);
    }

    private static Integer 実数(String 値) {
        return 値.isBlank() ? null : 整数(値);
    }

    private static int 整数(String 値) {
        try {
            return Integer.parseInt(値.trim());
        } catch (NumberFormatException e) {
            throw new 業務ルール違反("実数は数字で入力してください", e);
        }
    }

    private static 差異理由 理由(String 値) {
        try {
            return 値.isBlank() ? null : 差異理由.valueOf(値);
        } catch (IllegalArgumentException e) {
            throw new 業務ルール違反("差異の理由を選んでください", e);
        }
    }

    private static String 値(List<String> 一覧, int 行) {
        return 行 < 一覧.size() && 一覧.get(行) != null ? 一覧.get(行) : "";
    }

    /** 1 行の入力。 */
    public record 行の入力(int 帳簿数, String 実数, String 理由, String 備考, boolean 廃棄) {
    }
}
