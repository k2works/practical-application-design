// 仕訳の訂正の画面。赤伝だけか、黒伝を付けるかを選び、まとめて確定する。
import { amountToSend, isBlank } from './entry-form.js';
import {
  checkEntryDate, clearError, link, loginMessage, paragraph, showError, showRejected,
} from './entry-feedback.js';
import { addLine, fillSourceLines, lines, readLine, removeBlankLines } from './entry-lines.js';
import { correctJournal } from './journal-api.js';

const byId = (id) => document.getElementById(id);
const inputs = byId('inputs');
const result = byId('result');
const correctButton = byId('correct');
const retryButton = byId('retry');
const redOnly = byId('red-only');
const { id } = byId('correction').dataset;
/** この訂正の番号。送り直しても同じ番号を使う。 */
const requestId = crypto.randomUUID();
let done = false;
let unsure = false;
let initialInput = '';

const snapshot = () => JSON.stringify([byId('entryDate').value, byId('description').value.trim(),
  byId('reason').value.trim(), redOnly.checked, [...lines.rows].map(readLine).filter((line) => !isBlank(line))]);

const readCorrection = () => ({
  requestId,
  entryDate: byId('entryDate').value,
  reason: byId('reason').value,
  description: byId('description').value,
  lines: redOnly.checked ? []
    : [...lines.rows].map(readLine).map((line) => ({ ...line, amount: amountToSend(line.amount) })),
});

const showCorrected = ({ originalNumber, redNumber, blackNumber }) => {
  const black = blackNumber ? `黒伝 ${blackNumber}` : '黒伝はありません';
  result.replaceChildren(
    paragraph(`仕訳 ${originalNumber} を訂正しました。赤伝 ${redNumber}、${black}。`),
    link(`/journals/${id}`, '訂正の経緯を見る'));
  correctButton.hidden = true;
  retryButton.hidden = true;
};

const send = async (correction) => {
  clearError();
  inputs.disabled = true;
  correctButton.disabled = true;
  retryButton.hidden = true;
  const answer = await correctJournal(id, correction);
  if (answer.kind === 'done') {
    done = true;
    showCorrected(answer.journal);
    return;
  }
  unsure = unsure || answer.kind === 'unknown';
  if (answer.kind === 'unknown') {
    // 内容を変えずに送り直す。同じ訂正が 2 回になることはない。
    retryButton.hidden = false;
    retryButton.onclick = () => send(correction);
    showError(['訂正できたか確認できません。「もう一度送る」を押して確かめてください。同じ訂正が 2 回になることはありません。'], result);
    retryButton.focus();
    return;
  }
  // 結果が分からない後は、内容を変えさせない。変えて送ると、前の訂正と食い違う。
  inputs.disabled = unsure;
  correctButton.disabled = false;
  if (!redOnly.checked && lines.rows.length === 0) {
    addLine();
  }
  if (answer.kind === 'login') {
    showError(loginMessage(), result);
  } else {
    showRejected(answer.problem);
  }
};

redOnly.addEventListener('change', () => {
  byId('black').disabled = redOnly.checked;
});
byId('correction').addEventListener('submit', (event) => event.preventDefault());
correctButton.addEventListener('click', () => {
  clearError();
  if (!redOnly.checked) {
    removeBlankLines();
    if (lines.rows.length === 0) {
      addLine();
      showError(['黒伝の明細がありません。打ち消しだけにするときは、「黒伝を作らず、赤伝（打ち消し）だけを行う」を選んでください。'], result);
      return;
    }
  }
  const target = redOnly.checked ? '赤伝（打ち消し）だけ' : '赤伝と黒伝';
  if (window.confirm(`元の仕訳は「訂正済」になり、${target}を確定します。確定した仕訳は、書き換えられません。よろしいですか。`)) {
    send(readCorrection());
  }
});
window.addEventListener('beforeunload', (event) => {
  if (!done && snapshot() !== initialInput) {
    event.preventDefault();
  }
});

const missed = fillSourceLines();
if (missed.length > 0) {
  result.replaceChildren(paragraph(`今は使えない ${[...new Set(missed)].join('、')} は、空にしています。選び直してください。`));
}
initialInput = snapshot();
checkEntryDate();
