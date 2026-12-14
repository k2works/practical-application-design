package com.example.salesmanagement.tour;

import java.nio.file.Path;

/** マップの 1 か所。区画は、地図で置く場所（層）。 */
record 見どころ(String 名前, String 説明, String 区画, Path ファイル, int 行) implements 場所 {
}
