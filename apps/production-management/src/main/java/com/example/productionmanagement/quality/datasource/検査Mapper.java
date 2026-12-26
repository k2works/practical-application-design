package com.example.productionmanagement.quality.datasource;

import com.example.productionmanagement.quality.domain.不合格の処置;
import com.example.productionmanagement.quality.domain.検査;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 検査のマッパー。 */
@Mapper
public interface 検査Mapper {

    void 処置を登録する(@Param("処置") 不合格の処置 処置, @Param("操作者") String 操作者);

    void 登録する(@Param("検査") 検査 検査, @Param("操作者") String 操作者);

    Optional<検査の行> 要求の検査(@Param("要求") UUID 要求);

    Optional<検査の行> ロットの検査(@Param("ロット") String ロット);
}
