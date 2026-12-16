package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 提案した商品と調理法。調理法は定型から選ぶか自由に入力する（なくてもよい）。
 * 販売を引き継いだ提案は販売番号を持ち、購入なしの提案は持たない。
 */
@ValueObject
public record 提案の内容(提案商品の一覧 商品, String 調理法の値, String 販売番号の値) {

    /** 画面で選べる定型の調理法。 */
    public static final List<String> 定型の調理法 = List.of("焼く", "煮る", "炒める", "揚げる", "蒸す", "生で食べる");

    private static final int 調理法の長さ = 50;

    public 提案の内容 {
        調理法の値 = 整える(調理法の値);
        販売番号の値 = 整える(販売番号の値);
        if (調理法の値 != null && 調理法の値.length() > 調理法の長さ) {
            throw new 業務ルール違反("調理法は " + 調理法の長さ + " 文字までです");
        }
    }

    private static String 整える(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        return 値.strip();
    }

    public Optional<String> 調理法() {
        return Optional.ofNullable(調理法の値);
    }

    public Optional<String> 販売番号() {
        return Optional.ofNullable(販売番号の値);
    }
}
