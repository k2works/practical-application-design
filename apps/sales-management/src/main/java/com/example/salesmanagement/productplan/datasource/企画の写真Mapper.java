package com.example.salesmanagement.productplan.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 試作の写真の SQL。種類と中身は、別々に読む。
 */
@Mapper
public interface 企画の写真Mapper {

    /** 直前に記録した試作（その企画の試作の数が連番）の写真として残す。 */
    void 写真を残す(@Param("企画番号") String 企画番号, @Param("種類") String 種類, @Param("内容") byte[] 内容,
            @Param("操作者") String 操作者);

    List<String> 種類を探す(@Param("企画番号") String 企画番号, @Param("連番") int 連番);

    List<byte[]> 内容を探す(@Param("企画番号") String 企画番号, @Param("連番") int 連番);

    List<Integer> 連番を探す(@Param("企画番号") String 企画番号);
}
