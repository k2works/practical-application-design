package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import java.util.Locale;
import org.springframework.stereotype.Repository;

/** 採番のデータソース。いまは、区切らない連番（SEQUENTIAL）だけを扱う。月ごと、日ごとの番号は、使う Bolt で足す。 */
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
        採番の行 行 = mapper.番号を取る(採番コード, 操作者.ログインID());
        String 桁をそろえる書式 = "%s-%0" + 行.桁数() + "d";
        return String.format(Locale.ROOT, 桁をそろえる書式, 行.プレフィックス(), 行.番号());
    }
}
