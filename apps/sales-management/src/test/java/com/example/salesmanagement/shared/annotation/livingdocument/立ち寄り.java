package com.example.salesmanagement.shared.annotation.livingdocument;

import java.nio.file.Path;

/** 順路の 1 か所。行は、印のある行の番号。 */
record 立ち寄り(int 順番, String 名前, String 説明, Path ファイル, int 行) implements 場所 {
}
