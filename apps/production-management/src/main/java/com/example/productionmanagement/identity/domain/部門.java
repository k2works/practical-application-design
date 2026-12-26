package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

/** 利用者が所属する部門。 */
@Entity
public record 部門(@Identity 部門コード コード, String 部門名) {
}
