package com.example.salesmanagement.proposal.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 案内の下書きの SQL。 */
@Mapper
public interface 案内下書きMapper {

    void 登録する(@Param("行") 案内下書きの行 行, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    /** 破棄していない下書きだけを直す。直した行数を返す。 */
    int 更新する(@Param("行") 案内下書きの行 行, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    void 除外を消す(@Param("番号") String 番号);

    void 除外を足す(@Param("番号") String 番号, @Param("顧客コード") String 顧客コード);

    List<案内下書きの行> 探す(@Param("番号") String 番号);

    List<String> 除外の顧客(@Param("番号") String 番号);

    List<案内下書きの概要の行> 一覧();

    int 破棄する(@Param("番号") String 番号, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);
}
