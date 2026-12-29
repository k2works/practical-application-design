'use strict';

import path from 'path';
import { spawnSync } from 'child_process';

/**
 * 本番・ステージングの PostgreSQL への、読み取りだけの確認タスク（docs/operation/db_history_count.md）。
 * 接続先は環境変数 CHECK_DB_URL（postgresql://…）で渡し、画面にもログにも出さない。.env にだけ書く。
 * 実行する SQL は ops/sql 配下のファイル（表を書き換える文を含まない。テストで確かめている）。
 */
const SQL_DIR = path.join('ops', 'sql');
const HISTORY_COUNT_SQL = path.join(SQL_DIR, 'ec_status_history_count.sql');

/** 接続の文字列を伏せた、表示用のコマンド。 */
function describe(sqlFile) {
  return `psql（接続は環境変数で渡す） -v ON_ERROR_STOP=1 -f ${sqlFile}`;
}

function runReadOnly(sqlFile, done) {
  const url = process.env.CHECK_DB_URL;
  if (!url) {
    done(new Error('CHECK_DB_URL が未設定です。.env に postgresql://… の形で書いてください（値は画面にもログにも出しません）'));
    return;
  }
  if (process.env.CHECK_DB_DRY === '1') {
    console.log(`（試行）次を実行します: ${describe(sqlFile)}`);
    done();
    return;
  }
  // 接続の文字列を引数に載せるが、コマンドラインを表示しない。セッションを読み取り専用にして、書き込みを DB 側でも防ぐ
  // 接続の秘密（パスワード）をコマンドライン引数に載せない（引数は、同じ端末のプロセス一覧から見える）。環境変数で渡す
  let conn;
  try {
    conn = new URL(url);
  } catch {
    done(new Error('CHECK_DB_URL の形が正しくありません（postgresql://ユーザー:パスワード@ホスト:ポート/DB 名。記号は URL エンコード）'));
    return;
  }
  const result = spawnSync('psql', ['-v', 'ON_ERROR_STOP=1', '-f', sqlFile], {
    stdio: 'inherit',
    env: {
      ...process.env,
      PGHOST: conn.hostname,
      PGPORT: conn.port || '5432',
      PGUSER: decodeURIComponent(conn.username),
      PGPASSWORD: decodeURIComponent(conn.password),
      PGDATABASE: decodeURIComponent(conn.pathname.replace(/^\//, '')),
      PGOPTIONS: '-c default_transaction_read_only=on -c statement_timeout=60000',
    },
  });
  if (result.error) {
    done(new Error('psql を起動できません。PostgreSQL のクライアント（psql）を入れ、PATH に通してください'));
    return;
  }
  done(result.status !== 0 ? new Error(`psql が失敗しました（終了コード ${result.status}）`) : undefined);
}

export default function (gulp) {
  // 注文ごとの状態履歴の件数の分布。本番の前に、履歴が想定より多くないかを確かめる
  gulp.task('db:history-count', (done) => runReadOnly(HISTORY_COUNT_SQL, done));

  gulp.task('db:help', (done) => {
    console.log(`
読み取りだけの DB 確認タスク（手順書: docs/operation/db_history_count.md）

  gulp db:history-count   EC 注文の状態履歴の件数を、注文ごとに数えた分布を出す

環境変数（.env に書く。値は出力しません）:
  CHECK_DB_URL   確認する PostgreSQL への接続（postgresql://ユーザー:パスワード@ホスト:ポート/DB 名）
  CHECK_DB_DRY   1 のとき、実行せずに、実行する内容（接続は伏せる）だけを出す
`);
    done();
  });
}
