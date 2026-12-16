package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/** いま操作している利用者が、7 日より前の販売を後入力できるか。役割は security が持つので、販売の側はこの口だけを知る。 */
@Service
@FunctionalInterface
public interface 七日より前の後入力の権限 {

    boolean 持つ();
}
