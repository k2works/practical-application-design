package com.example.accounting.journal.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 採番の SQL。
 */
@Mapper
public interface 採番Mapper {

    採番の形 仕訳の採番を押さえる();

    void 番号を進める(@Param("year") int 決算期, @Param("operator") String 操作者);

    int 最終番号(@Param("year") int 決算期);
}
