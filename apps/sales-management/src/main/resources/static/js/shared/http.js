// @ts-check
/** fetch の共通処理。CSRF のトークンを付け、時間切れと Problem Details を扱う。 */

/** 呼び出しの失敗。kind で画面の回復の仕方を分ける。 */
export class 呼び出しの失敗 extends Error {
  /**
   * @param {'unknown' | 'auth' | 'rule' | 'recorded'} kind unknown は記録されたか分からない失敗、recorded は別の内容で記録済み
   * @param {string} message 利用者に見せる文
   * @param {string} [saleNumber] recorded のときの、記録済みの販売番号
   */
  constructor(kind, message, saleNumber) {
    super(message);
    this.kind = kind;
    this.saleNumber = saleNumber;
  }
}

const meta = (/** @type {string} */ name) =>
  document.querySelector(`meta[name="${name}"]`)?.getAttribute('content') ?? '';

// @MustSee(認証) 画面からの呼び出しの出口。CSRF のトークンを付け、401 と 403 はログインの期限切れとして扱う。
/**
 * JSON を送受信する。
 * @param {string} url
 * @param {{ method?: string, body?: unknown, timeoutMs: number, signal?: AbortSignal }} options
 */
export async function 呼び出す(url, { method = 'GET', body, timeoutMs, signal }) {
  const headers = { Accept: 'application/json' };
  if (method !== 'GET') {
    headers['Content-Type'] = 'application/json';
    headers[meta('_csrf_header')] = meta('_csrf');
  }
  let response;
  try {
    response = await fetch(url, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      redirect: 'manual',
      signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(timeoutMs)]) : AbortSignal.timeout(timeoutMs),
    });
  } catch {
    throw new 呼び出しの失敗('unknown', '通信できませんでした');
  }
  if (response.status === 401 || response.status === 403) {
    throw new 呼び出しの失敗('auth', 'ログインの期限が切れました。画面を開き直してログインしてください');
  }
  if (response.status >= 400 && response.status < 500) {
    const problem = await response.json().catch(() => ({}));
    if (problem.code === 'REQUEST_CONTENT_MISMATCH') {
      throw new 呼び出しの失敗('recorded', problem.detail ?? 'すでに記録されています', problem.saleNumber);
    }
    throw new 呼び出しの失敗('rule', problem.detail ?? '入力の内容を確かめてください');
  }
  if (!response.ok) {
    throw new 呼び出しの失敗('unknown', 'サーバーで失敗しました');
  }
  try {
    return await response.json();
  } catch {
    throw new 呼び出しの失敗('unknown', '応答を受け取れませんでした');
  }
}
