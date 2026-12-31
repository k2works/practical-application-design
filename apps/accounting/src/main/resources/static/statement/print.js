// 印刷したことを監査ログに残してから、ブラウザの印刷を開く。残せなければ開かない。
// PDF は、印刷の画面で保存先に PDF を選んで作る（IT5 の決めること 5）。
document.querySelectorAll('[data-print]').forEach((button) => {
  const error = button.parentElement.querySelector('[data-print-error]');
  button.addEventListener('click', async () => {
    // 残りの data 属性が、印刷する帳票の指定になる。
    const { print, url, csrfHeader, csrf, ...params } = button.dataset;
    error.textContent = '';
    try {
      const response = await fetch(url, {
        method: 'POST',
        headers: { [csrfHeader]: csrf },
        body: new URLSearchParams(params),
      });
      if (response.status !== 204) {
        throw new Error(response.statusText);
      }
      window.print();
    } catch {
      error.textContent = '印刷できませんでした。画面を開き直して、もう一度お試しください。';
    }
  });
});
