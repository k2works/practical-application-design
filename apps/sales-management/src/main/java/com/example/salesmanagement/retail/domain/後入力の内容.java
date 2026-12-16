package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 紙の控えから入力する販売の内容。控え番号がない控えは null。控えの合計は、照合するときだけ入れる。
 */
@ValueObject
public record 後入力の内容(
        UUID 確定要求ID,
        LocalDateTime 販売日時,
        String 控え番号,
        後入力の明細 明細,
        会計の付帯 付帯,
        boolean 重複を承知,
        金額 控えの合計) {

    private static final int 控え番号の長さ = 50;

    public 後入力の内容 {
        if (確定要求ID == null) {
            throw new 業務ルール違反("確定要求 ID がありません");
        }
        if (販売日時 == null) {
            throw new 業務ルール違反("販売の日時を入力してください");
        }
        控え番号 = 整える(控え番号);
        if (控え番号 != null && 控え番号.length() > 控え番号の長さ) {
            throw new 業務ルール違反("控え番号は " + 控え番号の長さ + " 文字までです");
        }
        付帯 = 付帯 == null ? 会計の付帯.なし : 付帯;
    }

    private static String 整える(String 値) {
        if (値 == null || 値.isBlank()) {
            return null;
        }
        return 値.strip();
    }

    public Optional<String> 控え() {
        return Optional.ofNullable(控え番号);
    }

    /** 控えの合計が入っているとき、明細の合計と一致するか確かめる。 */
    public void 控えの合計を照合する() {
        if (控えの合計 != null && !控えの合計.equals(明細.紙の合計())) {
            throw new 業務ルール違反("控えの合計（" + 控えの合計.円() + " 円）と明細の合計（" + 明細.紙の合計().円() + " 円）が一致しません");
        }
    }
}
