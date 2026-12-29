// 仕訳の保存と確定の呼び出し。応答を、画面が次にすることの種類に分ける。

const TIMEOUT_MS = 10_000;
const PAGE = '/journals/new';

let token = document.querySelector('meta[name=_csrf]').content;

const request = (method, path, body) => fetch(path, {
  method,
  headers: { 'Content-Type': 'application/json', 'X-CSRF-TOKEN': token },
  body: body && JSON.stringify(body),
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

/** 本文のある 403 は、権限がないことを示す。ログインし直しても変わらないので、理由として扱う。 */
const needsLogin = (response) => response.status === 401
  || (response.status === 403 && !response.headers.get('Content-Type')?.startsWith('application/problem+json'));

/** 応答の種類は、done（journal つき）、rejected（problem つき）、login、unknown（届いたか分からない）。 */
const send = async (method, path, body) => {
  try {
    let response = await request(method, path, body);
    if (needsLogin(response) && await renewToken()) {
      response = await request(method, path, body);
    }
    if (needsLogin(response)) {
      return { kind: 'login' };
    }
    if (response.ok) {
      return { kind: 'done', journal: response.status === 204 ? null : await response.json() };
    }
    return response.status < 500
      ? { kind: 'rejected', problem: await response.json() }
      : { kind: 'unknown' };
  } catch {
    return { kind: 'unknown' };
  }
};

/** 同じ requestId で送る限り、何度送っても下書きは 1 件になる。 */
export const saveDraft = (draft) => send('POST', '/api/v1/journals', draft);
export const updateDraft = (id, draft) => send('PUT', `/api/v1/journals/${id}`, draft);
/** 同じ requestId で送る限り、何度送っても訂正は 1 回になる。 */
export const correctJournal = (id, correction) => send('POST', `/api/v1/journals/${id}/correction`, correction);
/** 同じ requestId で送る限り、何度送っても登録は 1 回になる。 */
export const registerOpeningBalance = (balance) => send('POST', '/api/v1/opening-balance', balance);
export const deleteDraft = (id, version) => send('DELETE', `/api/v1/journals/${id}?version=${version}`);

/** 同じ requestId で送る限り、何度送っても確定は 1 回になる。 */
export const confirmDraft = (id, version, requestId) =>
  send('POST', `/api/v1/journals/${id}/confirm`, { version, requestId });

/** その日付に記帳できるかを聞く。聞けなければ null。保存のときにも確かめるので、入力は止めない。 */
export const askEntryDate = async (date) => {
  try {
    const response = await fetch(`/api/v1/journals/entry-date?date=${encodeURIComponent(date)}`,
      { signal: AbortSignal.timeout(TIMEOUT_MS) });
    return response.ok ? await response.json() : null;
  } catch {
    return null;
  }
};
