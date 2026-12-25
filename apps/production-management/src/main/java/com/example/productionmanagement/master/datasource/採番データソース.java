package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.stereotype.Repository;

/** 採番のデータソース。 */
@Repository
public class 採番データソース implements 採番 {

    private final 採番Mapper mapper;
    private final 操作者の提供 操作者;

    public 採番データソース(採番Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public String 発番する(String 採番コード) {
        return 番号の形にする(mapper.番号を取る(採番コード, null, 操作者.ログインID()));
    }

    @Override
    public String 発番する(String 採番コード, LocalDate 基準日) {
        return 番号の形にする(mapper.番号を取る(採番コード, 基準日, 操作者.ログインID()));
    }

    private static String 番号の形にする(採番の行 行) {
        String 区切り = 行.区切り().isEmpty() ? "" : "-" + 行.区切り();
        String 桁をそろえる書式 = "%s%s-%0" + 行.桁数() + "d";
        return String.format(Locale.ROOT, 桁をそろえる書式, 行.プレフィックス(), 区切り, 行.番号());
    }
}
