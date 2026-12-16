package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * いま操作している利用者が、前日以前の販売を取り消せるか。役割は security が持つので、販売の側はこの口だけを知る。
 */
@Service
@FunctionalInterface
public interface 前日以前の取消の権限 {

    boolean 持つ();
}
