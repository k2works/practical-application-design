package com.example.salesmanagement.sales.datasource;

import com.example.salesmanagement.shared.採番;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Repository;

/**
 * 採番のデータソース。日ごとか月ごとに区切る番号と、区切らない連番を扱う。
 */
@Repository
public class 採番データソース implements 採番 {

    private static final String 区切らない形式 = "SEQUENTIAL";

    private final 採番Mapper mapper;

    public 採番データソース(採番Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public String 発番する(String 採番コード, LocalDate 日付) {
        mapper.順番を取る(採番コード, 日付);
        採番の定義 定義 = mapper.定義(採番コード);
        if (区切らない形式.equals(定義.採番形式())) {
            mapper.現在値を進める(採番コード);
            return 定義.プレフィックス() + 桁をそろえる(mapper.現在値(採番コード), 定義.桁数());
        }
        String 区切り = 日付.format(DateTimeFormatter.ofPattern(
                "DAILY".equals(定義.採番形式()) ? "yyyyMMdd" : "yyyyMM", Locale.ROOT));
        if (mapper.番号を進める(採番コード, 区切り) == 0) {
            mapper.番号を始める(採番コード, 区切り);
        }
        return String.join("-", 定義.プレフィックス(), 区切り, 桁をそろえる(mapper.現在の番号(採番コード, 区切り), 定義.桁数()));
    }

    private static String 桁をそろえる(long 番号, int 桁数) {
        String 数字 = Long.toString(番号);
        return "0".repeat(Math.max(0, 桁数 - 数字.length())) + 数字;
    }
}
