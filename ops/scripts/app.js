'use strict';

import path from 'path';
import { spawn } from 'child_process';
import { openUrl } from './shared.js';

/** アプリケーション（販売管理システム）の手元の起動。 */
const APP_DIR = path.join(process.cwd(), 'apps', 'sales-management');
// Windows では、カレントディレクトリのコマンドが検索されない設定があるため、相対パスで指定する
const GRADLEW = process.platform === 'win32' ? '.\\gradlew.bat' : './gradlew';
const STARTED = 'Started SalesManagementApplication';

export default function (gulp) {
  // dev プロファイル（H2。Docker は不要）で起動し、起動したらブラウザで開く。止めるときは Ctrl+C
  gulp.task('start:dev', (done) => {
    const url = `http://localhost:${process.env.SERVER_PORT || 8080}/retail-sales`;
    const app = spawn(`${GRADLEW} bootRun --console=plain`, {
      cwd: APP_DIR,
      shell: true,
      stdio: ['inherit', 'pipe', 'inherit'],
    });
    let opened = false;
    app.stdout.on('data', (chunk) => {
      process.stdout.write(chunk);
      // 変更を反映した再起動でも同じ行が出るので、開くのは最初の 1 回だけ
      if (!opened && chunk.includes(STARTED)) {
        opened = true;
        console.log(`ブラウザで開きます: ${url}`);
        openUrl(url);
      }
    });
    app.on('close', (code) => done(code ? new Error(`起動に失敗したか、異常終了しました（終了コード ${code}）`) : undefined));
  });
}
