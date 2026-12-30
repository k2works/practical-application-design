// 仕訳入力の画面。行の追加と削除、合計の表示、保存と確定の結果の表示を行う。
import { amountToSend, isBlank } from './entry-form.js';
import {
  checkEntryDate, clearError, link, loginMessage, paragraph, showError, showRejected,
} from './entry-feedback.js';
import {
  addLine, fillSourceLines, lines, readLine, removeBlankLines, showTotals,
} from './entry-lines.js';
import { confirmDraft, deleteDraft, saveDraft, updateDraft } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const inputs = byId('inputs');
const entryDate = byId('entryDate');
const category = byId('category');
const result = byId('result');
const buttons = Object.fromEntries(
  ['save', 'save-confirm', 'confirm', 'retry', 'next'].map((id) => [id, byId(id)]));

/** 下書きを直すときは、その番号と、画面を開いたときの版がある。 */
const { id: draftId, version } = byId('entry').dataset;
/** この入力の番号と、確定の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
const confirmRequestId = crypto.randomUUID();
/** 前に送った結果が分からない間は、もう一度送る処理が入る。内容を変えずに送り直す。 */
let resend = null;
/** 結果が分からないことが続いた回数。 */
let unknownCount = 0;
/** 保存したと分かったら true。画面を離れても、入力は失われない。 */
let saved = false;

const readDraft = () => ({
  requestId,
  version: Number(version ?? 0),
  entryDate: entryDate.value,
  type: category.value,
  description: byId('description').value,
  lines: [...lines.rows].map(readLine).map((line) => ({ ...line, amount: amountToSend(line.amount) })),
});

/** 画面を開いたときの入力。変えていなければ、離れるときに確かめない。 */
const snapshot = () => JSON.stringify([entryDate.value, category.value, byId('description').value.trim(),
  [...lines.rows].map(readLine).filter((line) => !isBlank(line))]);
let initialInput = '';

const hasUnsavedInput = () => !saved && snapshot() !== initialInput;

/** 今できる操作のボタンだけを出し、最初のボタンへ移る。 */
const offer = (...ids) => {
  Object.entries(buttons).forEach(([id, button]) => {
    button.hidden = !ids.includes(id);
    button.disabled = false;
  });
  buttons[ids[0]].focus();
};

/** 送っている間は、入力もボタンも止める。二度押しで 2 回送らないため。 */
const stopWhileSending = () => {
  clearError();
  inputs.disabled = true;
  Object.values(buttons).forEach((button) => { button.disabled = true; });
};

const askToResend = (action, target) => {
  resend = action;
  unknownCount += 1;
  const reason = `${target}できたか確認できません。入力は残っています。「もう一度送る」を押して確かめてください。同じ仕訳が 2 件になることはありません。`;
  if (unknownCount === 1) {
    offer('retry');
    showError([reason], result);
  } else {
    // 何度送っても直らない障害のとき、この画面から抜けられるようにする。
    offer('retry', 'next');
    showError([reason, '続くときは、システムの管理者に連絡してください。'], result);
  }
};

const showConfirmed = ({ id, journalNumber }, draftNumber = id) => {
  const number = document.createElement('p');
  number.innerHTML = '<label for="journalNumber">仕訳番号</label> <output id="journalNumber"></output>';
  number.querySelector('output').textContent = journalNumber;
  result.replaceChildren(
    paragraph(`仕訳 ${journalNumber} を確定しました。`), number, paragraph('確定した仕訳は、変更も削除もできません。'),
    copyLink(draftNumber));
  offer('next');
};

const copyLink = (id) => link(`/journals/${id}/copy`, '複製して入力');

const showSaved = (draft) => {
  showTotals(draft);
  const next = paragraph('');
  next.append(link(`/journals/${draft.id}/edit`, 'この下書きを直す'), ' ', copyLink(draft.id));
  result.replaceChildren(paragraph('下書きを保存しました。まだ確定していないので、残高には入っていません。'), next);
  // Enter の押し続けで確定しないように、確定のボタンへは移らない。
  offer('next', 'confirm');
};

/** 確定できない理由を示し、確定のボタンと結び付ける。確定を求められていたら、警告として示す。 */
const showNotConfirmable = ({ reasons }, wantsConfirm) => {
  const reason = document.createElement('span');
  reason.id = 'confirm-reason';
  reason.textContent = reasons.join('');
  if (wantsConfirm) {
    showError(['確定していません。', reason], result);
  } else {
    const item = paragraph('');
    item.append(reason);
    result.append(item);
  }
  result.append(paragraph('「この下書きを直す」から、内容を直せます。'));
  buttons.confirm.disabled = true;
  buttons.confirm.setAttribute('aria-describedby', reason.id);
};

const confirm = async (id, savedVersion) => {
  stopWhileSending();
  const answer = await confirmDraft(id, savedVersion, confirmRequestId);
  if (answer.kind === 'done') {
    showConfirmed(answer.journal, id);
  } else if (answer.kind === 'unknown') {
    askToResend(() => confirm(id, savedVersion), '確定');
  } else if (answer.problem?.code === 'VERSION_CONFLICT') {
    offer('next');
    showError([answer.problem.detail, link(`/journals/${id}/edit`, '今の内容を読み込む')], result);
  } else {
    offer('confirm', 'next');
    showError(answer.kind === 'login'
      ? loginMessage()
      : [answer.problem.detail ?? '確定できませんでした。下書きは残っています。'], result);
  }
};

const afterSave = async (draft, wantsConfirm) => {
  if (draft.journalNumber) {
    showTotals(draft);
    showConfirmed(draft);
    return;
  }
  showSaved(draft);
  buttons.confirm.onclick = () => confirm(draft.id, draft.version);
  if (!draft.confirmable) {
    showNotConfirmable(draft, wantsConfirm);
  } else if (wantsConfirm) {
    await confirm(draft.id, draft.version);
  } else {
    result.append(paragraph('この仕訳は確定できる状態です。'));
  }
};

/** ほかの人の操作が先にあったときは、今の内容を読み直してもらう。 */
const showStale = ({ detail }) => {
  offer('next');
  showError([detail, link(`/journals/${draftId}/edit`, '今の内容を読み込む')], result);
};

const askToDelete = (asking) => {
  byId('delete-confirm').hidden = !asking;
  byId('delete').hidden = asking;
  byId(asking ? 'delete-cancel' : 'delete').focus();
};

const remove = async () => {
  stopWhileSending();
  byId('delete-confirm').hidden = true;
  const answer = await deleteDraft(draftId, version);
  // 結果が分からずに送り直して「見つからない」なら、削除できている。
  if (answer.kind === 'done' || answer.problem?.code === 'NOT_FOUND') {
    saved = true;
    result.replaceChildren(paragraph('下書きを削除しました。'));
    offer('next');
  } else if (answer.problem) {
    showStale(answer.problem);
  } else {
    inputs.disabled = false;
    offer('save', 'save-confirm');
    byId('delete').hidden = false;
    showError(answer.kind === 'login' ? loginMessage()
      : ['削除できたか確認できません。もう一度「削除する」を押して確かめてください。'], result);
  }
};

const save = async (wantsConfirm) => {
  if (!resend) {
    removeBlankLines();
  }
  const draft = readDraft();
  stopWhileSending();
  if (byId('delete')) {
    byId('delete').hidden = true;
    byId('delete-confirm').hidden = true;
  }
  const answer = draftId ? await updateDraft(draftId, draft) : await saveDraft(draft);
  if (answer.kind === 'done') {
    saved = true;
    unknownCount = 0;
    await afterSave(answer.journal, wantsConfirm);
    return;
  }
  if (lines.rows.length === 0) {
    addLine();
  }
  if (answer.kind === 'unknown') {
    askToResend(() => save(wantsConfirm), '保存');
    return;
  }
  if (answer.kind === 'login' && resend) {
    // 前に送った結果がまだ分からないので、内容は変えさせない。
    offer('retry');
    showError(loginMessage(), result);
    return;
  }
  if (draftId && ['VERSION_CONFLICT', 'ALREADY_CONFIRMED', 'NOT_FOUND'].includes(answer.problem?.code)) {
    showStale(answer.problem);
    return;
  }
  if (answer.problem?.code === 'REQUEST_ID_CONFLICT') {
    // 番号を作り直して送ると、同じ仕訳が 2 件になりうる。この画面からは送らせない。
    offer('next');
    showError([answer.problem.detail], result);
    return;
  }
  resend = null;
  unknownCount = 0;
  inputs.disabled = false;
  offer('save', 'save-confirm');
  if (byId('delete')) {
    byId('delete').hidden = false;
  }
  if (answer.kind === 'login') {
    showError(loginMessage(), result);
  } else {
    showRejected(answer.problem);
  }
};

/** 「yyyy-mm-dd」の日付の月の末日。 */
const endOfMonth = (date) => {
  const [year, month] = date.split('-').map(Number);
  return `${date.slice(0, 8)}${new Date(year, month, 0).getDate()}`;
};

// 決算整理は月末の整理なので、起票日を末日にする。起票日がなければ、締めていない最初の月の末日にする。
category.addEventListener('change', () => {
  if (category.value === '決算整理') {
    entryDate.value = entryDate.value ? endOfMonth(entryDate.value) : byId('entry').dataset.adjustmentDate;
    checkEntryDate();
  }
});

// Enter を押しただけで保存しないようにする。
byId('entry').addEventListener('submit', (event) => event.preventDefault());
buttons.save.addEventListener('click', () => save(false));
buttons['save-confirm'].addEventListener('click', () => save(true));
buttons.retry.addEventListener('click', () => resend());
// 決算整理は続けて入力することが多いので、区分を引き継ぐ。
buttons.next.addEventListener('click', () => location.assign(category.value === '決算整理'
  ? `/journals/new?category=${encodeURIComponent('決算整理')}` : '/journals/new'));

byId('delete')?.addEventListener('click', () => askToDelete(true));
byId('delete-cancel')?.addEventListener('click', () => askToDelete(false));
byId('delete-run')?.addEventListener('click', remove);

window.addEventListener('beforeunload', (event) => {
  if (hasUnsavedInput()) {
    event.preventDefault();
  }
});

const missed = fillSourceLines();
if (missed.length > 0) {
  result.replaceChildren(paragraph(`今は使えない ${[...new Set(missed)].join('、')} は、空にしています。選び直してください。`));
}
initialInput = snapshot();
checkEntryDate();
