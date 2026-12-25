package com.example.accounting.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 金額。
 * 円単位の整数。円未満があれば、丸めずに断る。残高や差額のため、0 と負の値も表す。
 */
@ValueObject
public record 金額(BigDecimal 値) {

    public 金額 {
        try {
            値 = 値.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new 業務ルール違反("金額は円単位の整数で入力してください。", e);
        }
    }

    public static 金額 円(long 円) {
        return new 金額(BigDecimal.valueOf(円));
    }

    public static 金額 合計(Stream<金額> 金額の並び) {
        return 金額の並び.reduce(円(0), 金額::足す);
    }

    public 金額 足す(金額 相手) {
        return new 金額(値.add(相手.値));
    }

    public 金額 引く(金額 相手) {
        return new 金額(値.subtract(相手.値));
    }

    public 金額 符号を反転する() {
        return new 金額(値.negate());
    }

    public boolean ゼロである() {
        return 値.signum() == 0;
    }

    public boolean 負である() {
        return 値.signum() < 0;
    }

    /** 桁を区切り、「円」を付ける。 */
    public String 表示() {
        return "%,d 円".formatted(値.toBigIntegerExact());
    }
}
