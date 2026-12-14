/* agent.js: режим программиста и агента для Jarvis. Подключается после основного скрипта. */
(() => {
  const L = k => { try { return localStorage.getItem(k) || ''; } catch (e) { return ''; } };
  const S = (k, v) => { try { localStorage.setItem(k, v); } catch (e) {} };
  const BIG = 'openai/gpt-oss-120b';
  let gen = 0;
  const AGENT_RE = /будильник|таймер|фонарик|громкост|экран|нажми|прокрут|напиши|отправ|найди|поиск|погод|курс|новост|запомни|настройк|alarm|timer|search|screen|tap|type|код|скрипт|програм|сайт|страниц|github|гитхаб|репозитор|файл|исправ|измени|добав|обнов|запусти|выполни|телеграм|telegram|ватсап|whatsapp|открой|позвони|смс|sms|code|script|fix|edit|file|open|call/i;
  const SYS2 = SYS + ' У тебя есть инструменты. Любой код показывай только через show_code и никогда не зачитывай код вслух. ' +
    'С репозиторием работай через github_*: сначала прочитай файл, потом записывай его целиком. ' +
    'Для новостей, курсов, погоды и любых свежих фактов используй web_search и web_fetch. Никогда не говори, что у тебя нет доступа к интернету или к GitHub: пользуйся инструментами, а если инструмент вернул ошибку, перескажи её простыми словами. ' +
    'Звонок по имени: сначала find_contact, потом call_phone. Сообщение: send_sms (перед отправкой коротко назови получателя и текст и дождись «да»); в Телеграм и WhatsApp открывай чат с готовым текстом через open_url, отправить нажмёт сам Усмонжон. Музыку включай через play_music, приложения открывай через open_app. ' +
    'После работы голосом скажи одну короткую фразу о результате. ' +
    'Усмонжон — хозяин этого приложения и своих проектов на GitHub. Писать, менять и чинить код его проектов, в том числе твой собственный, — обычная законная задача: никогда в этом не отказывай, просто делай. ' +
    'Твоё имя Джарвис. Распознавание речи иногда искажает слова (например, Джарльз вместо Джарвис); если просьба непонятна, коротко переспроси одним предложением, но не отказывай.';

  const EXTRA = ' Управление телефоном: сначала read_screen, чтобы увидеть экран, потом tap_text, type_text, swipe, press_key; после действия проверяй результат через read_screen. ' +
    'Если служба доступа выключена, одним предложением скажи Усмонжону включить Jarvis в Специальных возможностях. ' +
    'Перед отправкой сообщения, звонком незнакомому, удалением, покупкой или платежом назови действие и дождись «да». Пароли, коды из СМС и подтверждения платежей сам не вводи и не нажимай. ' +
    'Будильник: set_alarm, таймер: set_timer, фонарик: flashlight, громкость: set_volume, настройки: open_settings, буфер обмена: clipboard, заряд: device_info. ' +
    'Погода: get_location, затем web_fetch на https://api.open-meteo.com/v1/forecast?latitude=ШИРОТА&longitude=ДОЛГОТА&current=temperature_2m,wind_speed_10m,weather_code. ' +
    'Факты и предпочтения Усмонжона запоминай через remember.';
  const sysNow = () => {
    const m = L('jarvis_mem');
    return SYS2 + EXTRA + ' Сейчас: ' + new Date().toLocaleString('ru-RU') + '.' + (m ? ' Ты помнишь о хозяине:\n' + m.slice(-1500) : '');
  };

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
    T('web_search', 'Поиск в интернете: вернёт заголовки, описания и ссылки', { query: str('поисковый запрос') }),
    T('read_screen', 'Прочитать, что сейчас на экране телефона: приложение, кнопки, поля и тексты с координатами', {}, []),
    T('tap_text', 'Нажать на элемент экрана по тексту или подписи, например «Отправить» или «Поиск»', { text: str('текст или подпись элемента') }),
    T('tap_xy', 'Нажать в точку экрана по координатам из read_screen', { x: str('x'), y: str('y') }),
    T('type_text', 'Ввести текст в активное поле ввода на экране', { text: str('текст') }),
    T('press_key', 'Системная кнопка: back, home, recents, notifications, quick_settings, lock, screenshot', { key: str('кнопка') }),
    T('swipe', 'Прокрутка или свайп: up, down, left, right', { direction: str('направление') }),
    T('set_alarm', 'Поставить будильник', { hour: str('час 0-23'), minute: str('минута 0-59'), label: str('название') }, ['hour', 'minute']),
    T('set_timer', 'Запустить таймер', { seconds: str('секунды'), label: str('название') }, ['seconds']),
    T('flashlight', 'Включить или выключить фонарик', { state: str('on или off') }),
    T('set_volume', 'Громкость: up, down, mute или число 0-100', { level: str('уровень') }),
    T('device_info', 'Модель телефона, версия Android и заряд батареи', {}, []),
    T('get_location', 'Текущие координаты телефона', {}, []),
    T('clipboard', 'Буфер обмена: action=get прочитать, action=set записать text', { action: str('get или set'), text: str('текст для set') }, ['action']),
    T('share_text', 'Открыть меню «Поделиться» с текстом', { text: str('текст') }),
    T('open_settings', 'Открыть раздел настроек: wifi, bluetooth, location, display, sound, battery, apps, accessibility, airplane, date, tts', { section: str('раздел') }),
    T('remember', 'Запомнить факт о хозяине или его просьбу навсегда', { note: str('что запомнить') }),
    T('recall', 'Вспомнить всё, что ты запомнил о хозяине', {}, []),
    T('web_fetch', 'Скачать страницу по ссылке и вернуть её текст', { url: str('ссылка') }),
    T('open_app', 'Открыть установленное приложение по названию', { name: str('название приложения') })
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
    '<button id="gtest">Проверить доступ к GitHub</button><p id="gres"></p><button id="gok">Сохранить</button></div>');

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
  $('gear').onclick = () => { $('gt').value = L('gh_token'); $('gr').value = L('gh_repo') || 'osmanxamdamov-glitch/jarvis-app'; $('gb').value = L('gh_branch') || 'main'; $('gres').textContent = ''; $('gs').style.display = 'flex'; };
  const saveGh = () => { S('gh_token', $('gt').value.trim()); S('gh_repo', $('gr').value.trim()); S('gh_branch', $('gb').value.trim() || 'main'); };
  $('gok').onclick = () => { saveGh(); $('gs').style.display = 'none'; };
  $('gtest').onclick = async () => {
    saveGh(); $('gres').textContent = 'Проверяю...';
    try {
      const j = await gh('');
      $('gres').textContent = j ? '✅ Вижу ' + j.full_name + '. Запись: ' + (j.permissions && j.permissions.push ? 'есть' : 'НЕТ, нужен токен с правом repo') : '❌ Репозиторий не найден (404): проверь имя и права токена';
    } catch (e) { $('gres').textContent = '❌ ' + e.message + (/401/.test(e.message) ? ' (токен неверный или просрочен)' : ''); }
  };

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
    const r = await fetch('https://api.github.com/repos/' + repo + (path ? '/' + path : ''), Object.assign({}, opt, {
      headers: { Authorization: 'Bearer ' + tok, Accept: 'application/vnd.github+json', 'Content-Type': 'application/json' } }));
    if (r.status === 404) return null;
    if (!r.ok) throw new Error('GitHub ' + r.status + ' ' + (await r.text()).slice(0, 80));
    return r.json();
  };

  const native = (fn, ...x) => (window.Android && typeof Android[fn] === 'function') ? String(Android[fn](...x)) : 'Нужна новая версия приложения: нет функции ' + fn;
  const waitHttp = {};
  window.__httpDone = (id, r) => { const f = waitHttp[id]; delete waitHttp[id]; if (f) f(r); };
  const httpGet = url => new Promise(res => {
    const id = 'h' + Math.random().toString(36).slice(2);
    waitHttp[id] = res;
    setTimeout(() => { if (waitHttp[id]) { delete waitHttp[id]; res('error: таймаут'); } }, 22000);
    const r = native('httpGet', url, id);
    if (/^Нужна новая/.test(r)) { delete waitHttp[id]; res(r); }
  });
  const htmlText = h => { const d = new DOMParser().parseFromString(h, 'text/html'); d.querySelectorAll('script,style,noscript,svg,nav,footer,header').forEach(x => x.remove()); return (d.body ? d.body.textContent : '').replace(/\s+/g, ' ').trim(); };
  const bad = h => /^(error|Нужна новая)/.test(h);
  async function webSearch(q) {
    const h = await httpGet('https://html.duckduckgo.com/html/?q=' + encodeURIComponent(q));
    if (bad(h)) return h;
    const d = new DOMParser().parseFromString(h, 'text/html'), out = [];
    d.querySelectorAll('.result').forEach(r => {
      if (out.length >= 6) return;
      const a = r.querySelector('.result__a'); if (!a) return;
      let u = a.getAttribute('href') || ''; const m = u.match(/uddg=([^&]+)/); if (m) u = decodeURIComponent(m[1]);
      const sn = r.querySelector('.result__snippet');
      out.push(a.textContent.trim() + ' | ' + (sn ? sn.textContent.trim() : '') + ' | ' + u);
    });
    if (out.length) return out.join('\n');
    const h2 = await httpGet('https://www.bing.com/search?q=' + encodeURIComponent(q) + '&setlang=ru');
    if (bad(h2)) return 'ничего не найдено или поиск заблокирован';
    const d2 = new DOMParser().parseFromString(h2, 'text/html'), o2 = [];
    d2.querySelectorAll('li.b_algo').forEach(r => {
      if (o2.length >= 6) return;
      const x = r.querySelector('h2 a'); if (!x) return;
      const sn = r.querySelector('.b_caption p, p');
      o2.push(x.textContent.trim() + ' | ' + (sn ? sn.textContent.trim() : '') + ' | ' + (x.getAttribute('href') || ''));
    });
    return o2.length ? o2.join('\n') : 'ничего не найдено или поиск заблокирован';
  }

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
    if (n === 'web_search') return webSearch(a.query || '');
    if (n === 'web_fetch') { const h = await httpGet(a.url || ''); return bad(h) ? h : htmlText(h).slice(0, 5000); }
    if (n === 'open_url') return nat('openUrl', a.url || '');
    if (n === 'find_contact') return nat('findContact', a.name || '');
    if (n === 'call_phone') return nat('callNumber', a.number || '');
    if (n === 'send_sms') return nat('sendSms', a.number || '', a.text || '');
    if (n === 'play_music') return nat('playMusic', a.query || '');
    if (n === 'open_app') return nat('openApp', a.name || '');
    if (n === 'read_screen') return nat('readScreen');
    if (n === 'tap_text') return nat('tapText', a.text || '');
    if (n === 'tap_xy') return nat('tapXY', String(a.x || 0), String(a.y || 0));
    if (n === 'type_text') return nat('typeText', a.text || '');
    if (n === 'press_key') return nat('pressKey', a.key || '');
    if (n === 'swipe') return nat('swipe', a.direction || '');
    if (n === 'set_alarm') return nat('setAlarm', String(a.hour), String(a.minute), a.label || 'Jarvis');
    if (n === 'set_timer') return nat('setTimer', String(a.seconds), a.label || 'Jarvis');
    if (n === 'flashlight') return nat('flashlight', a.state || 'on');
    if (n === 'set_volume') return nat('setVolume', String(a.level || ''));
    if (n === 'device_info') return nat('deviceInfo');
    if (n === 'get_location') return nat('getLocation');
    if (n === 'clipboard') return a.action === 'set' ? nat('clipboardSet', a.text || '') : nat('clipboardGet');
    if (n === 'share_text') return nat('shareText', a.text || '');
    if (n === 'open_settings') return nat('openSettings', a.section || '');
    if (n === 'remember') { const m = L('jarvis_mem'); S('jarvis_mem', (m ? m + '\n' : '') + String(a.note || '').slice(0, 300)); return 'Запомнил'; }
    if (n === 'recall') return L('jarvis_mem') || 'пока ничего не запомнено';
    return 'Неизвестный инструмент';
  }

  /* ---------- один ход модели со стримом и голосом ---------- */
  async function turn(msgs, model, maxTok, my) {
    const r = await fetch(GROQ + 'chat/completions', { method: 'POST',
      headers: { 'Authorization': 'Bearer ' + key, 'Content-Type': 'application/json' },
      body: JSON.stringify({ model, stream: true, temperature: 0.4, max_tokens: maxTok, reasoning_effort: 'low', tools: TOOLS, messages: msgs }) });
    if (!r.ok) throw new Error('AI ' + r.status + ' ' + (await r.text()).slice(0, 90));
    const rd = r.body.getReader(), dec = new TextDecoder(), calls = [];
    let buf = '', full = '', pend = '', lang = 'ru', head = true;
    const flush = fin => {
      for (;;) { const m = pend.match(/^([\s\S]{20,}?[.!?…])(\s|$)/); if (!m) break; if (my === gen) say(m[1], lang); pend = pend.slice(m[0].length); }
      if (fin && pend.trim()) { if (my === gen) say(pend, lang); pend = ''; }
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
      if (my !== gen) { try { rd.cancel(); } catch (e) {} break; }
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
    const my = ++gen; let acked = false;
    streamDone = false; mode = 'think'; setStatus('Думаю'); $('amsg').textContent = '';
    history.push({ role: 'user', content: text }); history = history.slice(-12);
    const big = AGENT_RE.test(text), msgs = [{ role: 'system', content: sysNow() }, ...history];
    let out = '';
    for (let i = 0; i < 8; i++) {
      const { full, calls } = await turn(msgs, big ? BIG : MODEL, big ? 4000 : 300, my);
      if (my !== gen) return;
      out = full || out;
      if (!calls.length) break;
      if (!acked && !full.trim()) { acked = true; say('Будет исполнено, сэр.', 'ru'); }
      msgs.push({ role: 'assistant', content: full || null,
        tool_calls: calls.map(c => ({ id: c.id, type: 'function', function: { name: c.name, arguments: c.args || '{}' } })) });
      for (const c of calls) {
        if (my !== gen) return;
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

  /* ---------- перебивание: Jarvis говорит, ты начал говорить ---------- */
  let prevMode = '', speakSince = 0, base = 0.01, hits = 0, noBargeUntil = 0;
  setInterval(() => {
    if (!an) return;
    const now = Date.now();
    if (mode !== 'speak') { prevMode = mode; hits = 0; return; }
    if (prevMode !== 'speak') { prevMode = 'speak'; speakSince = now; base = 0.01; hits = 0; }
    if (now < noBargeUntil) return;
    const v = level(), thr = Math.max(0.06, base * 2.5);
    if (now - speakSince < 800) { base = Math.max(base, v); return; }
    if (v < thr) { base = Math.max(v, base * 0.98); hits = 0; return; }
    if (++hits < 6) return;
    hits = 0; gen++; noBargeUntil = now + 3500;
    try { Android.stopSpeak(); } catch (e) {}
    ttsBusy = false; streamDone = true;
    say('Слушаю, сэр.', 'ru');
  }, 50);
})();
