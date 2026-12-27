package com.example.accounting.journal.datasource;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 仕訳の訂正の SQL。
 */
@Mapper
public interface 訂正Mapper {

    Optional<訂正の行> 要求で探す(@Param("requestId") String 要求);

    Optional<訂正の行> 元で探す(@Param("id") int 元仕訳ID);

    Optional<訂正の行> 作った訂正を探す(@Param("id") int 仕訳ID);

    int 赤伝の件数(@Param("id") int 仕訳ID);

    void 黒伝にする(@Param("id") int 黒伝仕訳ID, @Param("original") int 元仕訳ID);

    void 赤伝を足す(@Param("original") int 元仕訳ID, @Param("row") 新しい仕訳の行 行);

    int 保存要求の仕訳ID(@Param("requestId") String 要求);

    void 明細を写す(@Param("original") int 元仕訳ID, @Param("id") int 仕訳ID, @Param("operator") String 操作者);

    void 貸借を逆にして写す(@Param("original") int 元仕訳ID, @Param("id") int 仕訳ID, @Param("operator") String 操作者);

    void 残す(訂正の行 行);
}
