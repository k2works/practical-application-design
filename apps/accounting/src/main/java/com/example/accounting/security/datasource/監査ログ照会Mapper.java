package com.example.accounting.security.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 監査ログを読む SQL。
 */
@Mapper
public interface 監査ログ照会Mapper {

    /** limit が null なら、条件に合うすべて。 */
    List<監査の一件の行> 一覧(@Param("filter") 監査の検索の指定 指定, @Param("limit") Integer limit,
            @Param("offset") int offset);

    int 件数(@Param("filter") 監査の検索の指定 指定);

    監査の一件の行 一件(@Param("id") int 番号);
}
