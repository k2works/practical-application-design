package com.example.accounting.journal.datasource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 下書きの SQL。
 */
@Mapper
public interface 下書きMapper {

    Optional<仕訳の行> 要求で探す(@Param("requestId") String 要求);

    Optional<仕訳の行> 確定前の下書き(@Param("id") int 仕訳ID);

    int 下書きの件数(@Param("from") LocalDate 開始日, @Param("to") LocalDate 終了日);

    List<貸借明細の行> 貸借明細(@Param("id") int 仕訳ID);

    Optional<Integer> 押さえる(@Param("id") int 仕訳ID);

    Integer 版を読む(@Param("id") int 仕訳ID);

    void 仕訳を足す(新しい仕訳の行 行);

    void 見出しを変える(@Param("id") int 仕訳ID, @Param("row") 新しい仕訳の行 行);

    void 明細を消す(@Param("id") int 仕訳ID);

    void 仕訳を消す(@Param("id") int 仕訳ID);

    void 明細を足す(@Param("id") int 仕訳ID, @Param("lines") List<Integer> 行番号, @Param("operator") String 操作者);

    void 貸借明細を足す(@Param("id") int 仕訳ID, @Param("row") 貸借明細の行 行, @Param("operator") String 操作者);
}
