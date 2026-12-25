package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/** いま操作している利用者。記録の「誰が」に使う。 */
@FunctionalInterface
@Service
public interface 操作者の提供 {

    String ログインID();
}
