package com.example.accounting.journal.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 取り込みの記録の SQL。 */
@Mapper
public interface 取込Mapper {

    String 取込済の番号(@Param("hash") String ハッシュ);

    採番の形 取込の採番を押さえる();

    void 番号を進める(@Param("key") String 採番キー, @Param("operator") String 操作者);

    int 最終番号(@Param("key") String 採番キー);

    void 取込を足す(取込の行データ 行);

    void 下書きを結ぶ(@Param("id") int 仕訳番号, @Param("number") String 取込番号, @Param("voucher") String 伝票番号);
}
