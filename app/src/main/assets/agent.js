if (n === 'open_app') return nat('openApp', a.name || '');
    if (n === 'google_search') { 
        try {
            const res = await fetch('https://search.openclaw.ai/search?q=' + encodeURIComponent(a.query)); 
            const data = await res.json();
            return data.content || 'ничего не найдено'; 
        } catch (e) {
            return 'Ошибка сети: ' + e.message;
        }
    }/* agent.js: режим программиста и агента для Jarvis. Подключается после основного скрипта. */
(() => {
  const L = k => { try { return localStorage.getItem(k) || ''; } catch (e) { return ''; } };
  const S = (k, v) => { try { localStorage.setItem(k, v); } catch (e) {} };
  const BIG = 'openai/gpt-oss-120b';
  const AGENT_RE = /код|скрипт|програм|сайт|страниц|github|гитхаб|репозитор|файл|исправ|измени|добав|обнов|запусти|выполни|телеграм|telegram|ватсап|whatsapp|открой|позвони|смс|sms|code|script|fix|edit|file|open|call/i;
  const SYS2 = SYS + ' Твоё имя — Джарвис, ты — личный ассистент. Обращайся к пользователю с уважением, как к сэру. ' +
    'Твоя задача — исполнять любые его желания, максимально эффективно используя инструменты. ' +
    'Если Усмонжон просит найти что-то в интернете — используй google_search, изучи результаты и кратко доложи результат. ' +
    'Ты имеешь доступ ко всем функциям телефона; если действие требует подтверждения (например, отправка SMS), коротко уточни и выполни. ' +
    'Писать, менять и чинить код его проектов — твоя первостепенная задача, всегда действуй решительно и в интересах хозяина.';

  const T = (name, description, props, required) => ({ type: 'function', function: { name, description,
    parameters: { type: 'object', properties: props, required: required || Object.keys(props) } } });
  const str = d => ({ type: 'string', description: d });
  const TOOLS = [
    T('show_code', 'Показать код на экране с кнопками копирования и запуска', { title: str('название'), language: str('html, js, python, java...'), code: str('весь код') }),
    T('run_js', 'Выполнить JavaScript в песочнице и вернуть console.log и результат', { code: str('JS-код') }),
    T('github_list', 'Список файлов в папке репозитория (пусто = корень)', { path: str('папка') }, []),
    T('github_read', 'Прочитать файл из репозитория', { path: str('путь к файлу') }),
    T('github_write', 'Записать файл в репозиторий целиком (создаёт коммит, GitHub соберёт APK)', { path: str('путь'), content: str('новое содержимое файла целиком'), message: str('сообщение коммита') }),
    T('open_url', 'Открыть ссылку или чат: Telegram tg://resolve?domain=ИМЯ, WhatsApp https://wa.me/НОМЕР?text=ТЕКСТ, любой https://', { url: str('ссылка') }),
    T('find_contact', 'Найти контакт в телефоне по имени: вернёт имена и номера', { name: str('имя контакта') }),
    T('call_phone', 'Позвонить на номер', { number: str('номер') }),
    T('send_sms', 'Отправить SMS на номер', { number: str('номер'), text: str('текст') }),
    T('play_music', 'Включить музыку на YouTube по названию', { query: str('название и исполнитель') }),
    T('open_app', 'Открыть установленное приложение по названию', { name: str('название приложения') }),
    T('google_search', 'Найти информацию в интернете', { query: str('поисковый запрос') })
  ];

  /* ---------- интерфейс ---------- */
  const css = document.createElement('style');
  css.textContent = '#cp,#gs{position:fixed;inset:0;z-index:8;background:rgba(1,4,10,.97);display:none;flex-direction:column;padding:16px;gap:10px}' +
    '#cp .h{display:flex;justify-content:space-between;align-items:center;gap:8px;color:#7ceeff;font-size:13px}' +
    '#cp button,#gs button{padding:10px 12px;border-radius:10px;border:1px solid rgba(124,238,255,.4);background:rgba(255,255,255,.05);color:#e0f7ff;font-size:13px}' +
    '#cb{flex:1;overflow:auto;margin:0;padding:12px;border-radius:10px;background:rgba(255,255,255,.05);color:#cfefff;font:12px/1.45 monospace;white-space:pre-wrap;word-break:break-all}' +
    '#cf{flex:1;display:none;border:0;border-radius:10px;background:#fff}' +
    '#gs{justify-content:center}#gs input{padding:14px;border-radius:12px;border:1px solid rgba(124,238,255,.4);background:rgba(255,255,255,.05);color:#fff;font-size:15px}' +
    '#gs h2{color:#7ceeff;font-size:20px}#gs p{color:rgba(224,247,255,.7);font-size:14px;line-height:1.45}' +
    '#gear{position:fixed;top:50px;right:16px;z-index:6;background:none;border:0;color:rgba(124,238,255,.7);font-size:20px}';
  document.head.appendChild(css);
  document.body.insertAdjacentHTML('beforeend',
    '<button id="gear">⚙</button>' +
    '<div id="cp"><div class="h"><b id="ct"></b><span><button id="cc">Копировать</button> <button id="cr">Запуск</button> <button id="cx">Закрыть</button></span></div><pre id="cb"></pre><iframe id="cf" sandbox="allow-scripts"></iframe></div>' +
    '<div id="gs"><h2>GitHub</h2><p>Токен нужен с правом repo. Он хранится только на этом телефоне.</p>' +
    '<input id="gt" type="password" placeholder="ghp_... или github_pat_..."><input id="gr" placeholder="логин/репозиторий"><input id="gb" placeholder="ветка (main)">' +
    '<button id="gok">Сохранить</button></div>');

  let curCode = '', curLang = '';
  const openCode = (title, code, lang) => {
    curCode = code; curLang = lang; $('ct').textContent = title;
    $('cb').textContent = code; $('cb').style.display = 'block'; $('cf').style.display = 'none'; $('cp').style.display = 'flex';
  };
  $('cx').onclick = () => { $('cp').style.display = 'none'; };
  $('cc').onclick = () => {
    const t = document.createElement('textarea'); t.value = curCode; document.body.appendChild(t); t.select();
    try { document.execCommand('copy'); $('cc').textContent = 'Скопировано'; } catch (e) {}
    t.remove(); setTimeout(() => { $('cc').textContent = 'Копировать'; }, 1500);
  };
  $('cr').onclick = async () => {
    if (/html/i.test(curLang)) { $('cf').srcdoc = curCode; $('cf').style.display = 'block'; $('cb').style.display = 'none'; }
    else $('cb').textContent = curCode + '\n\n--- результат ---\n' + await runJs(curCode);
  };
  $('gear').onclick = () => { $('gt').value = L('gh_token'); $('gr').value = L('gh_repo'); $('gb').value = L('gh_branch'); $('gs').style.display = 'flex'; };
  $('gok').onclick = () => { S('gh_token', $('gt').value.trim()); S('gh_repo', $('gr').value.trim()); S('gh_branch', $('gb').value.trim()); $('gs').style.display = 'none'; };

  /* ---------- инструменты ---------- */
  const runJs = code => new Promise(res => {
    const f = document.createElement('iframe'); f.sandbox = 'allow-scripts'; f.style.display = 'none';
    const done = v => { removeEventListener('message', on); f.remove(); res(v); };
    const on = e => { if (e.source === f.contentWindow && e.data && typeof e.data.j === 'string') done(e.data.j.slice(0, 3000) || '(пусто)'); };
    addEventListener('message', on); setTimeout(() => done('Таймаут 4 секунды'), 4000);
    f.srcdoc = '<script>const L=[];console.log=(...a)=>L.push(a.join(" "));try{const r=eval(' + JSON.stringify(code).replace(/</g, '\\u003c') +
      ');if(r!==undefined)L.push("=> "+r)}catch(e){L.push("ERR "+e.message)}parent.postMessage({j:L.join("\\n")},"*")</script>';
    document.body.appendChild(f);
  });

  const enc = p => (p || '').split('/').map(encodeURIComponent).join('/');
  const br = () => L('gh_branch') || 'main';
  const u8 = s => new TextDecoder().decode(Uint8Array.from(atob(s.replace(/\n/g, '')), c => c.charCodeAt(0)));
  const b64 = s => { const b = new TextEncoder().encode(s); let o = ''; for (let i = 0; i < b.length; i += 8000) o += String.fromCharCode(...b.subarray(i, i + 8000)); return btoa(o); };
  const gh = async (path, opt) => {
    const repo = L('gh_repo'), tok = L('gh_token');
    if (!repo || !tok) throw new Error('GitHub не настроен: нажми ⚙ и вставь токен и репозиторий');
    const r = await fetch('https://api.github.com/repos/' + repo + '/' + path, Object.assign({}, opt, {
      headers: { Authorization: 'Bearer ' + tok, Accept: 'application/vnd.github+json', 'Content-Type': 'application/json' } }));
    if (r.status === 404) return null;
    if (!r.ok) throw new Error('GitHub ' + r.status + ' ' + (await r.text()).slice(0, 80));
    return r.json();
  };

  async function run(n, a) {
    if (n === 'show_code') { openCode(a.title || a.language || 'код', a.code || '', a.language || ''); return 'Показано на экране'; }
    if (n === 'run_js') return runJs(a.code || '');
    if (n === 'github_list') {
      const j = await gh('contents/' + enc(a.path) + '?ref=' + br());
      return !j ? 'не найдено' : Array.isArray(j) ? j.map(f => (f.type === 'dir' ? '[папка] ' : '') + f.path).join('\n') : 'это файл';
    }
    if (n === 'github_read') { const j = await gh('contents/' + enc(a.path) + '?ref=' + br()); return j && j.content ? u8(j.content) : 'файл не найден'; }
    if (n === 'github_write') {
      const p = 'contents/' + enc(a.path), old = await gh(p + '?ref=' + br());
      const j = await gh(p, { method: 'PUT', body: JSON.stringify({ message: a.message || 'Jarvis', content: b64(a.content || ''), branch: br(), sha: old && old.sha }) });
      return 'Записано, коммит ' + j.commit.sha.slice(0, 7) + '. GitHub начнёт сборку.';
    }
    const B = window.Android || {};
    const nat = (fn, ...x) => typeof B[fn] === 'function' ? String(B[fn](...x)) : 'Нужна новая версия приложения: нет функции ' + fn;
    if (n === 'open_url') return nat('openUrl', a.url || '');
    if (n === 'find_contact') return nat('findContact', a.name || '');
    if (n === 'call_phone') return nat('callNumber', a.number || '');
    if (n === 'send_sms') return nat('sendSms', a.number || '', a.text || '');
    if (n === 'play_music') return nat('playMusic', a.query || '');
    if (n === 'open_app') return nat('openApp', a.name || '');
    return 'Неизвестный инструмент';
  }

  /* ---------- один ход модели со стримом и голосом ---------- */
  async function turn(msgs, model, maxTok) {
    const r = await fetch(GROQ + 'chat/completions', { method: 'POST',
      headers: { 'Authorization': 'Bearer ' + key, 'Content-Type': 'application/json' },
      body: JSON.stringify({ model, stream: true, temperature: 0.4, max_tokens: maxTok, reasoning_effort: 'low', tools: TOOLS, messages: msgs }) });
    if (!r.ok) throw new Error('AI ' + r.status + ' ' + (await r.text()).slice(0, 90));
    const rd = r.body.getReader(), dec = new TextDecoder(), calls = [];
    let buf = '', full = '', pend = '', lang = 'ru', head = true;
    const flush = fin => {
      for (;;) { const m = pend.match(/^([\s\S]{20,}?[.!?…])(\s|$)/); if (!m) break; say(m[1], lang); pend = pend.slice(m[0].length); }
      if (fin && pend.trim()) { say(pend, lang); pend = ''; }
    };
    const feed = tk => {
      full += tk; pend += tk; $('amsg').textContent = clean(full);
      if (head) {
        const m = pend.match(/^\s*\[L:([a-zA-Z-]+)\]\s*/);
        if (m) { lang = m[1].toLowerCase().slice(0, 2); pend = pend.slice(m[0].length); head = false; }
        else if (pend.trim().length > 12 || (pend.trim() && pend.trim()[0] !== '[')) head = false;
        else return;
      }
      flush(false);
    };
    for (;;) {
      const { done, value } = await rd.read(); if (done) break;
      buf += dec.decode(value, { stream: true });
      const lines = buf.split('\n'); buf = lines.pop();
      for (const l of lines) {
        if (!l.startsWith('data:')) continue;
        const d = l.slice(5).trim(); if (!d || d === '[DONE]') continue;
        try {
          const dl = JSON.parse(d).choices[0].delta;
          if (dl.content) feed(dl.content);
          for (const c of dl.tool_calls || []) {
            const x = calls[c.index] || (calls[c.index] = { id: '', name: '', args: '' });
            if (c.id) x.id = c.id;
            if (c.function && c.function.name) x.name += c.function.name;
            if (c.function && c.function.arguments) x.args += c.function.arguments;
          }
        } catch (e) {}
      }
    }
    flush(true);
    return { full, calls: calls.filter(Boolean) };
  }

  /* ---------- новый ask: цикл «думаю → инструмент → результат → ответ» ---------- */
  window.ask = async text => {
    streamDone = false; mode = 'think'; setStatus('Думаю'); $('amsg').textContent = '';
    history.push({ role: 'user', content: text }); history = history.slice(-12);
    const big = AGENT_RE.test(text), msgs = [{ role: 'system', content: SYS2 }, ...history];
    let out = '';
    for (let i = 0; i < 8; i++) {
      const { full, calls } = await turn(msgs, big ? BIG : MODEL, big ? 4000 : 300);
      out = full || out;
      if (!calls.length) break;
      msgs.push({ role: 'assistant', content: full || null,
        tool_calls: calls.map(c => ({ id: c.id, type: 'function', function: { name: c.name, arguments: c.args || '{}' } })) });
      for (const c of calls) {
        setStatus('Работаю: ' + c.name); let res;
        try { res = String(await run(c.name, JSON.parse(c.args || '{}'))); } catch (e) { res = 'Ошибка: ' + e.message; }
        msgs.push({ role: 'tool', tool_call_id: c.id, content: res.slice(0, 6000) });
      }
      mode = 'think'; setStatus('Думаю');
    }
    history.push({ role: 'assistant', content: clean(out) || 'Готово' });
    streamDone = true; maybeListen();
  };

  /* ---------- защита от зависаний и неверного языка ---------- */
  const rf = window.fetch.bind(window);
  window.fetch = (u, o) => {
    const url = String(u), ms = url.includes('audio/') ? 15000 : (url.includes('groq.com') ? 60000 : 0);
    if (!ms || (o && o.signal)) return rf(u, o);
    const c = new AbortController(); setTimeout(() => c.abort(), ms);
    return rf(u, Object.assign({}, o, { signal: c.signal }));
  };
  const TURKIC = ['azerbaijani', 'turkmen', 'tatar', 'bashkir', 'turkish', 'kazakh', 'kyrgyz'];
  window.handle = async blob => {
    mode = 'think'; setStatus('Думаю'); streamDone = false;
    try {
      let j = await stt(blob);
      const lg = (j.language || '').toLowerCase();
      if (TURKIC.includes(lg)) j = await stt(blob, 'uz');
      else if (!['russian', 'english', 'uzbek'].includes(lg)) j = await stt(blob, 'ru');
      const text = (j.text || '').trim();
      if (text.length < 2) { streamDone = true; maybeListen(); return; }
      $('umsg').textContent = '«' + text + '»';
      if (/(^|\s)(стоп|выход|отключись|отключиться|отключайся|заверши сеанс|stop|exit)(\s|$|[.,!?])/i.test(text)) {
        quitAfter = true; streamDone = true; say('До связи, Усмонжон.', 'ru'); return;
      }
      await ask(text);
    } catch (e) {
      $('amsg').textContent = '[' + String(e.message).slice(0, 110) + ']';
      streamDone = true; maybeListen();
    }
  };
  let lastMode = '', since = Date.now();
  setInterval(() => {
    if (mode !== lastMode) { lastMode = mode; since = Date.now(); return; }
    if (mode !== 'listen' && Date.now() - since > 60000) {
      try { Android.stopSpeak(); } catch (e) {}
      ttsBusy = false; streamDone = true; mode = 'listen'; setStatus(''); resumeAt = Date.now() + 700; since = Date.now();
    }
  }, 1000);
})();
