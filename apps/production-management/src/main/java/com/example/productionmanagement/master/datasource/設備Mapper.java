package com.example.productionmanagement.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/** 設備のマッパー。 */
@FunctionalInterface
@Mapper
public interface 設備Mapper {

    List<設備の行> すべての設備();
}
