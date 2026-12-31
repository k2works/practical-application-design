package com.example.accounting.journal.datasource;

import java.time.LocalDateTime;
import java.util.List;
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

    List<取込の記録の行> 一覧();

    Integer 取込を押さえる(@Param("number") String 取込番号);

    List<Integer> 仕訳を押さえる(@Param("number") String 取込番号);

    取込の記録の行 一件(@Param("number") String 取込番号);

    void 下書きの明細を消す(@Param("number") String 取込番号);

    void 下書きを消す(@Param("number") String 取込番号);

    void 取消にする(@Param("number") String 取込番号, @Param("at") LocalDateTime 日時, @Param("operator") String 操作者);
}
