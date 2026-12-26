package com.example.productionmanagement.inventory.datasource;


/** 割り当てていない数がある在庫を、DB から読んだ行。 */
record 未引当の行(String 作業指示番号, int 在庫数, int 引当済数) {
}
