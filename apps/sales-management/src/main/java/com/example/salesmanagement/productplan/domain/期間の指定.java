package com.example.salesmanagement.productplan.domain;

import com.example.salesmanagement.sales.domain.集計期間;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売反応を見る期間の指定（US-29）。開始と終了は、どちらも指定しなくてよい（指定のない側は null）。
 * 指定がなければ、販売開始（最初の売上日）から今日まで。期間の長さの上限は、集計期間と同じ。
 */
@ValueObject
public record 期間の指定(LocalDate 開始, LocalDate 終了) {

    public static 期間の指定 既定() {
        return new 期間の指定(null, null);
    }

    public boolean 指定あり() {
        return 開始 != null || 終了 != null;
    }

    /**
     * 最初の売上日と今日から、見る期間を決める。指定のない側は、開始なら最初の売上日（長すぎるときは終了から数えて上限の日数）、
     * 終了なら今日。終了が最初の売上日より前なら、開始も終了の日にする。誤りは、集計期間が断る。
     */
    public 集計期間 決める(LocalDate 最初の売上日, LocalDate 今日) {
        LocalDate 見る終了 = 終了 != null ? 終了 : 今日以降(今日, 最初の売上日);
        LocalDate 見る開始 = 開始 != null ? 開始 : 既定の開始(最初の売上日, 見る終了);
        return new 集計期間(見る開始, 見る終了);
    }

    private static LocalDate 今日以降(LocalDate 今日, LocalDate 最初の売上日) {
        return 今日.isBefore(最初の売上日) ? 最初の売上日 : 今日;
    }

    private static LocalDate 既定の開始(LocalDate 最初の売上日, LocalDate 終了) {
        LocalDate 上限 = 終了.minusDays(集計期間.日数の上限 - 1L);
        LocalDate 開始 = 最初の売上日.isAfter(上限) ? 最初の売上日 : 上限;
        return 開始.isAfter(終了) ? 終了 : 開始;
    }
}
