package com.example.salesmanagement.security.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 * 役割操作権限のマッパー。
 */
@Mapper
@FunctionalInterface
public interface 権限Mapper {

    List<権限の行> 対応を読む();
}
