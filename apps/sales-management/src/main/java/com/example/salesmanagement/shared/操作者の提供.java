package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.Service;

/**
 * いま操作している利用者。記録の「誰が」に使う。
 */
@Service
public interface 操作者の提供 {

    String ログインID();

    String 社員コード();
}
