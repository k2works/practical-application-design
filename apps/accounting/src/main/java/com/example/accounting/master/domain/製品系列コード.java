package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.List;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品系列コード。
 * F- と 2 桁以上の番号。系列を追加するときに、次の番号を付ける。
 */
@ValueObject
public record 製品系列コード(String 値) {

    private static final Pattern 形式 = Pattern.compile("F-\\d{2,8}");

    public 製品系列コード {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("製品系列を選び直してください。");
        }
    }

    public static 製品系列コード 次の番号(List<製品系列コード> 今のコード) {
        int 最後 = 今のコード.stream().mapToInt(製品系列コード::番号).max().orElse(0);
        return new 製品系列コード("F-%02d".formatted(最後 + 1));
    }

    private int 番号() {
        return Integer.parseInt(値.substring(2));
    }
}
