package com.example.accounting.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 * 税区分の SQL。
 */
@Mapper
@FunctionalInterface
public interface 税区分Mapper {

    List<税区分の行> 有効な税区分();
}
