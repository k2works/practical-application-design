// 下書きの保存の呼び出し。応答を、画面が次にすることの種類に分ける。

const TIMEOUT_MS = 10_000;
const PAGE = '/journals/new';

let token = document.querySelector('meta[name=_csrf]').content;

const post = (draft) => fetch('/api/v1/journals', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'X-CSRF-TOKEN': token },
  body: JSON.stringify(draft),
  signal: AbortSignal.timeout(TIMEOUT_MS),
});

/** 別のタブでログインし直すとトークンが変わるので、読み直す。ログインしていなければ false。 */
const renewToken = async () => {
  const response = await fetch(PAGE, { signal: AbortSignal.timeout(TIMEOUT_MS) });
  const page = new DOMParser().parseFromString(await response.text(), 'text/html');
  const meta = page.querySelector('meta[name=_csrf]');
  if (!meta) {
    return false;
  }
  token = meta.content;
  return true;
};

const needsLogin = (response) => response.status === 401 || response.status === 403;

/** 同じ requestId で送る限り、何度送っても下書きは 1 件になる。 */
export const saveDraft = async (draft) => {
  try {
    let response = await post(draft);
    if (needsLogin(response) && await renewToken()) {
      response = await post(draft);
    }
    if (needsLogin(response)) {
      return { kind: 'login' };
    }
    if (response.ok) {
      return { kind: 'saved', draft: await response.json() };
    }
    return response.status < 500
      ? { kind: 'rejected', problem: await response.json() }
      : { kind: 'unknown' };
  } catch {
    return { kind: 'unknown' };
  }
};
