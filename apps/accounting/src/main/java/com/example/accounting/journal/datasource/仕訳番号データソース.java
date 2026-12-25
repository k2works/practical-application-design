package com.example.accounting.journal.datasource;

import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.仕訳番号の採番;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.決算期;
import org.springframework.stereotype.Repository;

/**
 * 仕訳番号のデータソース。
 */
@Repository
public class 仕訳番号データソース implements 仕訳番号の採番 {

    private final 採番Mapper mapper;

    public 仕訳番号データソース(採番Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 仕訳番号 次の番号(決算期 年度, 操作者 操作者) {
        採番の形 形 = mapper.仕訳の採番を押さえる();
        mapper.番号を進める(年度.値(), 操作者.ログインID());
        return 形.番号にする(年度.値(), mapper.最終番号(年度.値()));
    }
}
