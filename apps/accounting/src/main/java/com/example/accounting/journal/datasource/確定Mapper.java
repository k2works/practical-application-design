package com.example.accounting.journal.datasource;

import java.time.LocalDate;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 仕訳の確定の SQL。
 */
@Mapper
public interface 確定Mapper {

    Optional<LocalDate> 仕訳の日付(@Param("id") int 仕訳ID);

    Optional<仕訳の行> 確定した仕訳(@Param("id") int 仕訳ID);

    確定の行 確定の記録(@Param("id") int 仕訳ID);

    /** 下書きでなければ何も変えず、0 を返す。 */
    int 確定にする(確定の行 行);
}
