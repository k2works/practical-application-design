package com.example.productionmanagement.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** 工程のマッパー。 */
@FunctionalInterface
@Mapper
public interface 工程Mapper {

    List<工程の行> すべての工程();
}
