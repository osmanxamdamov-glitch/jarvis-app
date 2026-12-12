<!DOCTYPE html>
<html lang="uz">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
<title>J.A.R.V.I.S.</title>
<style>
  * { margin: 0; padding: 0; box-sizing: border-box; font-family: -apple-system, 'Segoe UI', Roboto, sans-serif; }
  html, body { height: 100%; }
  body { background: #01040a; color: #e0f7ff; overflow: hidden; display: flex; flex-direction: column; justify-content: space-between; user-select: none; }
  canvas { position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: 1; }

  .top-bar { position: relative; z-index: 2; padding: 14px 16px; display: flex; justify-content: space-between; align-items: center; gap: 8px; background: linear-gradient(180deg, rgba(1,4,10,0.92) 0%, transparent 100%); }
  .title { font-size: 12px; font-weight: 600; letter-spacing: 1.5px; color: #7ceeff; text-transform: uppercase; white-space: nowrap; }
  .top-right { display: flex; align-items: center; gap: 8px; }
  .telemetry { font-size: 12px; color: rgba(180, 235, 255, 0.75); font-variant-numeric: tabular-nums; }
  .lang-group { display: flex; background: rgba(255,255,255,0.06); border: 1px solid rgba(124,238,255,0.2); border-radius: 999px; overflow: hidden; }
  .lang-btn { background: transparent; border: 0; color: rgba(224,247,255,0.7); font-size: 11px; font-weight: 600; padding: 5px 9px; cursor: pointer; }
  .lang-btn.active { background: #00c3ff; color: #01040a; }
  .icon-btn { background: rgba(255,255,255,0.06); border: 1px solid rgba(124,238,255,0.2); color: #7ceeff; width: 32px; height: 32px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 14px; cursor: pointer; }
  .icon-btn:active { background: rgba(124,238,255,0.2); }

  .bottom-panel { position: relative; z-index: 2; padding: 16px 20px 20px; background: linear-gradient(0deg, rgba(1,4,10,0.96) 0%, rgba(1,4,10,0.78) 68%, transparent 100%); }
  .state-pill { display: flex; align-items: center; justify-content: space-between; gap: 8px; font-size: 11px; letter-spacing: 1.5px; text-transform: uppercase; color: #00f3ff; margin-bottom: 8px; min-height: 18px; }
  .state-left { display: flex; align-items: center; gap: 8px; }
  .dot { width: 6px; height: 6px; border-radius: 50%; background: #00f3ff; box-shadow: 0 0 8px #00f3ff; transition: 0.3s; }
  .mini-actions { display: flex; gap: 10px; font-size: 11px; letter-spacing: 0.5px; text-transform: none; }
  .link-btn { background: none; border: 0; color: rgba(124,238,255,0.8); cursor: pointer; text-decoration: underline; font-size: 11px; }

  .user-text { font-size: 14px; color: rgba(255,255,255,0.65); margin-bottom: 6px; min-height: 18px; }
  .ai-text { font-size: 17px; color: #ffffff; line-height: 1.45; min-height: 46px; max-height: 30vh; overflow-y: auto; text-shadow: 0 0 20px rgba(0, 243, 255, 0.3); }

  .controls { display: flex; gap: 8px; margin-top: 12px; }
  .txt-input { flex: 1; padding: 12px 16px; border-radius: 25px; border: 1px solid rgba(124,238,255,0.25); background: rgba(255,255,255,0.06); color: #fff; font-size: 14px; outline: none; }
  .txt-input::placeholder { color: rgba(255,255,255,0.35); }
  .txt-input:focus { border-color: #00f3ff; background: rgba(0,243,255,0.08); }
  .send-btn { padding: 0 18px; border-radius: 25px; border: 0; background: #00c3ff; color: #01040a; font-weight: 600; font-size: 14px; cursor: pointer; }

  .off-btn { margin-top: 10px; width: 100%; padding: 11px; background: rgba(255,60,80,0.08); border: 1px solid rgba(255,80,100,0.25); color: rgba(255,180,190,0.85); font-size: 11px; letter-spacing: 2px; border-radius: 25px; cursor: pointer; }
  .off-btn:active { background: rgba(255,60,80,0.2); }

  .modal { position: fixed; inset: 0; z-index: 10; background: rgba(1,4,10,0.97); display: none; align-items: center; justify-content: center; padding: 24px; }
  .box { width: 100%; max-width: 440px; max-height: 85vh; overflow-y: auto; }
  .box h2 { font-size: 19px; font-weight: 600; color: #7ceeff; margin-bottom: 10px; }
  .box p { font-size: 13px; line-height: 1.45; color: rgba(224,247,255,0.72); margin-bottom: 14px; }
  .box input { width: 100%; padding: 13px; border-radius: 12px; border: 1px solid rgba(124,238,255,0.4); background: rgba(255,255,255,0.05); color: #fff; font-size: 14px; margin-bottom: 10px; outline: none; }
  .primary-btn { width: 100%; padding: 13px; border-radius: 12px; border: 0; background: #00c3ff; color: #01040a; font-size: 14px; font-weight: 600; cursor: pointer; margin-bottom: 8px; }
  .secondary-btn { width: 100%; padding: 11px; border-radius: 12px; border: 1px solid rgba(124,238,255,0.25); background: rgba(255,255,255,0.04); color: #e0f7ff; font-size: 13px; cursor: pointer; }
  .note-item { display: flex; justify-content: space-between; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 10px; background: rgba(255,255,255,0.05); margin-bottom: 8px; font-size: 13px; }
  .del-note { background: none; border: 0; color: #ff7b8b; font-size: 15px; cursor: pointer; padding: 0 4px; }
</style>
</head>
<body>
<canvas id="c"></canvas>

<div class="top-bar">
  <div class="title">J.A.R.V.I.S. // Usmonjon</div>
  <div class="top-right">
    <div class="lang-group">
      <button class="lang-btn active" data-lang="uz">UZ</button>
      <button class="lang-btn" data-lang="ru">RU</button>
      <button class="lang-btn" data-lang="en">EN</button>
    </div>
    <div class="telemetry" id="clock">00:00</div>
    <button class="icon-btn" id="cfgBtn" title="Настройки ключа">⚙</button>
  </div>
</div>

<div class="bottom-panel">
  <div class="state-pill">
    <div class="state-left"><span class="dot" id="dot"></span><span id="status">ИНИЦИАЛИЗАЦИЯ</span></div>
    <div class="mini-actions">
      <button class="link-btn" id="notesBtn">Заметки (<span id="notesCount">0</span>)</button>
      <button class="link-btn" id="clearBtn">Очистить</button>
    </div>
  </div>
  <div class="user-text" id="umsg"></div>
  <div class="ai-text" id="amsg"></div>
  <div class="controls">
    <input class="txt-input" id="tinput" type="text" placeholder="Xabar yozing yoki eslatma qo‘shing..." autocomplete="off">
    <button class="send-btn" id="tsend">➤</button>
  </div>
  <button class="off-btn" id="off">ЗАВЕРШИТЬ СЕАНС</button>
</div>

<div class="modal" id="setup">
  <div class="box">
    <h2>Ключ Groq API</h2>
    <p>Вставь ключ один раз. Он хранится локально только на этом устройстве.</p>
    <input id="k" type="password" placeholder="gsk_...">
    <button class="primary-btn" id="ksave">Сохранить и запустить</button>
    <button class="secondary-btn" id="kclose">Закрыть</button>
  </div>
</div>

<div class="modal" id="notesModal">
  <div class="box">
    <h2>Заметки Usmonjon</h2>
    <p>Добавляй короткие заметки вручную или скажи «заметка: ...» / «eslatma: ...».</p>
    <div style="display:flex;gap:8px;margin-bottom:12px;">
      <input id="noteInput" type="text" placeholder="Новая заметка..." style="margin-bottom:0;flex:1;">
      <button class="primary-btn" id="addNoteBtn" style="width:auto;padding:0 16px;margin-bottom:0;">+</button>
    </div>
    <div id="notesList"></div>
    <button class="secondary-btn" id="closeNotesBtn">Закрыть</button>
  </div>
</div>

<script>
const canvas = document.getElementById('c'), ctx = canvas.getContext('2d');
let w, h, t = 0, mode = 'listen', energy = 1, audioBoost = 0, touchBoost = 0;

function resize() { w = canvas.width = window.innerWidth; h = canvas.height = window.innerHeight; }
window.onresize = resize; resize();

canvas.addEventListener('pointerdown', () => { touchBoost = 1.6; });

function drawSymbiote() {
  ctx.globalCompositeOperation = 'source-over';
  ctx.fillStyle = 'rgba(1, 4, 10, 0.18)';
  ctx.fillRect(0, 0, w, h);

  let baseTarget = mode === 'speak' ? 2.2 : (mode === 'think' ? 1.8 : 1.0);
  let targetE = baseTarget + audioBoost * 12 + touchBoost;
  energy += (targetE - energy) * 0.12;
  touchBoost *= 0.92;
  audioBoost *= 0.85;

  let cx = w / 2, cy = h * 0.38;
  let baseR = Math.min(w, h) * 0.22;

  ctx.globalCompositeOperation = 'lighter';
  let colors = mode === 'speak'
    ? new Array('rgba(0, 255, 190, 0.2)', 'rgba(0, 180, 255, 0.18)', 'rgba(120, 255, 230, 0.15)')
    : (mode === 'think'
      ? new Array('rgba(255, 190, 40, 0.2)', 'rgba(0, 210, 255, 0.16)', 'rgba(180, 100, 255, 0.15)')
      : new Array('rgba(0, 195, 255, 0.18)', 'rgba(20, 110, 255, 0.16)', 'rgba(0, 255, 220, 0.13)'));

  for (let layer = 0; layer < 6; layer++) {
    ctx.beginPath();
    let points = 90;
    for (let i = 0; i <= points; i++) {
      let a = (i / points) * Math.PI * 2;
      let wave1 = Math.sin(a * 3 + t * (1.4 + layer * 0.25) + layer) * (11 * energy);
      let wave2 = Math.cos(a * 5 - t * (1.9 - layer * 0.15)) * (7 * energy);
      let wave3 = Math.sin(a * 2 + t * 0.8 + layer * 2) * 12;
      let r = baseR + wave1 + wave2 + wave3 - layer * 5;
      let x = cx + Math.cos(a) * r, y = cy + Math.sin(a) * r;
      if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
    }
    ctx.closePath();
    ctx.strokeStyle = colors[layer % colors.length];
    ctx.lineWidth = 2.5 + (layer % 2);
    ctx.stroke();
  }

  let coreGrad = ctx.createRadialGradient(cx, cy, 2, cx, cy, baseR * 0.85);
  coreGrad.addColorStop(0, mode === 'speak' ? 'rgba(180, 255, 240, 0.5)' : (mode === 'think' ? 'rgba(255, 210, 100, 0.45)' : 'rgba(120, 230, 255, 0.35)'));
  coreGrad.addColorStop(0.5, 'rgba(0, 140, 255, 0.12)');
  coreGrad.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = coreGrad;
  ctx.beginPath(); ctx.arc(cx, cy, baseR * 0.85, 0, Math.PI * 2); ctx.fill();

  t += 0.022 * Math.min(energy, 3.2);
  requestAnimationFrame(drawSymbiote);
}
drawSymbiote();

/* ---------- Jarvis Core ---------- */
const GROQ = 'https://' + 'api.' + 'groq.com' + '/openai/v1/';
const MODEL = 'openai/gpt-oss-20b';
const $ = id => document.getElementById(id);

let key = '', history = new Array(), memory = '', activeLang = 'uz', notes = new Array();
let ttsBusy = false, streamDone = true, quitAfter = false, resumeAt = 0;
let ttsQueue = new Array(), safetyTimer = null;

try {
  key = localStorage.getItem('groq_key') || '';
  memory = localStorage.getItem('jarvis_mem') || '';
  const savedLang = localStorage.getItem('jarvis_lang');
  if (savedLang && ['uz', 'ru', 'en'].includes(savedLang)) activeLang = savedLang;
  const savedNotes = JSON.parse(localStorage.getItem('jarvis_notes') || '[]');
  if (Array.isArray(savedNotes)) notes = savedNotes;
} catch (e) {}

function updateLangUI() {
  document.querySelectorAll('.lang-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.lang === activeLang);
  });
  $('tinput').placeholder = activeLang === 'uz'
    ? 'Xabar yozing yoki eslatma qo‘shing...'
    : (activeLang === 'ru' ? 'Напишите сообщение или заметку...' : 'Type a message or note...');
}

function renderNotes() {
  $('notesCount').textContent = String(notes.length);
  const list = $('notesList');
  list.innerHTML = '';
  if (!notes.length) {
    list.innerHTML = '<p style="opacity:0.6;">Пока заметок нет.</p>';
    return;
  }
  notes.forEach((n, idx) => {
    const row = document.createElement('div');
    row.className = 'note-item';
    const span = document.createElement('span');
    span.textContent = n;
    const del = document.createElement('button');
    del.className = 'del-note';
    del.textContent = '×';
    del.onclick = () => {
      notes.splice(idx, 1);
      try { localStorage.setItem('jarvis_notes', JSON.stringify(notes)); } catch (e) {}
      renderNotes();
    };
    row.appendChild(span);
    row.appendChild(del);
    list.appendChild(row);
  });
}

function addNote(text) {
  const cleanNote = text.trim();
  if (!cleanNote) return;
  notes.unshift(cleanNote);
  notes = notes.slice(0, 50);
  try { localStorage.setItem('jarvis_notes', JSON.stringify(notes)); } catch (e) {}
  renderNotes();
}

updateLangUI();
renderNotes();

document.querySelectorAll('.lang-btn').forEach(btn => {
  btn.onclick = () => {
    activeLang = btn.dataset.lang;
    try { localStorage.setItem('jarvis_lang', activeLang); } catch (e) {}
    updateLangUI();
  };
});

function setMode(newMode, label) {
  mode = newMode;
  $('status').textContent = label;
  const dot = $('dot');
  if (newMode === 'speak') { dot.style.background = '#00ffbe'; dot.style.boxShadow = '0 0 8px #00ffbe'; }
  else if (newMode === 'think') { dot.style.background = '#ffbe28'; dot.style.boxShadow = '0 0 8px #ffbe28'; }
  else { dot.style.background = '#00f3ff'; dot.style.boxShadow = '0 0 8px #00f3ff'; }
}

const clean = s => s
  .replace(/\[L:[^\]]*\]/g, '')
  .replace(/\[MEM:[^\]]*\]/g, '')
  .replace(/[*#_`~]/g, '')
  .replace(/\s+/g, ' ')
  .trim();

setInterval(() => { $('clock').textContent = new Date().toTimeString().slice(0, 5); }, 1000);
$('clock').textContent = new Date().toTimeString().slice(0, 5);

function buildSystemPrompt() {
  const now = new Date().toLocaleString('uz-UZ', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric', hour: '2-digit', minute: '2-digit' });
  let langRule = 'Faqat tabiiy, jonli, kundalik o‘zbek tilida gapir — xuddi tirik suhbatdoshdek, samimiy va lo‘nda. ' +
    'QAT’IY TAQIQLAR: tarjima dasturi yoki tarjimon robot kabi gapirma; "qanday yordam bera olaman?", "sizga qanday yordam bera olaman?", "xizmatingizdaman", "albatta, men sizga yordam berishga tayyorman" kabi sun’iy tarjima kalit so‘zlarini va robotona iboralarni umuman ishlatma. ' +
    'O‘rniga oddiy va tabiiy gapir, masalan: "Eshitaman, Usmonjon", "Nima gap?", "Qani, gapir-chi", "Tushundim, hozir qaraymiz".';

  if (activeLang === 'ru') {
    langRule = 'Отвечай на живом, естественном разговорном русском языке, тепло и коротко, без канцелярита и шаблонов вроде «чем я могу вам помочь?».';
  } else if (activeLang === 'en') {
    langRule = 'Reply in natural, friendly, concise spoken English without robotic assistant clichés like "How may I assist you today?".';
  }

  let base = 'Sen Usmonjonning shaxsiy ovozli yordamchisi JARVISsan. ' +
    'Hozirgi sana va vaqt: ' + now + '. ' +
    langRule + ' ' +
    'Javoblaring qisqa bo‘lsin: ko‘pi bilan 2–3 qisqa gap, ro‘yxatlarsiz, yulduzchalarsiz va markdown belgilarsiz. ' +
    'Agar yangi ma’lumot yoki aniq fakt bilmasang, to‘qib chiqarma — ochiq ayt. ' +
    'Agar foydalanuvchi o‘zi haqida muhim fakt aytsa (reja, odat, yaqin inson, qiziqish), javob oxirida [MEM:qisqa fakt] qo‘sh.';

  if (memory) base += '\nUsmonjon haqida avval eslab qolganlaring: ' + memory;
  if (notes.length) base += '\nJoriy qaydlar: ' + notes.slice(0, 5).join(' | ');
  return base;
}

/* ---------- Очередь озвучки и защита от зависаний ---------- */
function processTtsQueue() {
  if (ttsBusy || ttsQueue.length === 0) {
    if (!ttsBusy && ttsQueue.length === 0) maybeListen();
    return;
  }
  const item = ttsQueue.shift();
  ttsBusy = true;
  setMode('speak', 'ГОВОРЮ');
  clearTimeout(safetyTimer);
  const estimatedMs = Math.max(2500, item.text.length * 95);
  safetyTimer = setTimeout(() => { window.ttsIdle(); }, estimatedMs);
  try {
    Android.speak(item.text, item.lang);
  } catch (e) {
    window.ttsIdle();
  }
}

window.ttsIdle = () => {
  clearTimeout(safetyTimer);
  ttsBusy = false;
  processTtsQueue();
};

function interruptSpeech() {
  ttsQueue.length = 0;
  ttsBusy = false;
  clearTimeout(safetyTimer);
  try { Android.stopSpeak(); } catch (e) {}
}

function maybeListen() {
  if (!streamDone || ttsBusy || ttsQueue.length > 0) return;
  if (quitAfter) { try { Android.exit(); } catch (e) {} return; }
  setMode('listen', 'СЛУШАЮ');
  resumeAt = Date.now() + 450;
}

function say(text, lang) {
  const c = clean(text);
  if (!c) return;
  ttsQueue.push({ text: c, lang: lang || activeLang });
  processTtsQueue();
}

async function stt(blob) {
  const f = new FormData();
  const ext = blob.type.includes('mp4') ? 'mp4' : (blob.type.includes('ogg') ? 'ogg' : 'webm');
  f.append('file', blob, 'in.' + ext);
  f.append('model', 'whisper-large-v3');
  f.append('response_format', 'verbose_json');
  f.append('temperature', '0');
  f.append('language', activeLang);
  if (activeLang === 'uz') {
    f.append('prompt', 'Salom Usmonjon, nima gap, yaxshimisan, bugun nima qilamiz, eslatma, vaqt, yordam ber, tushundim, mayli, xo‘p.');
  }
  const r = await fetch(GROQ + 'audio/transcriptions', { method: 'POST', headers: { 'Authorization': 'Bearer ' + key }, body: f });
  if (!r.ok) throw new Error('STT ' + r.status + ' ' + (await r.text()).slice(0, 70));
  return r.json();
}

async function ask(text) {
  interruptSpeech();
  streamDone = false;
  setMode('think', 'ДУМАЮ');
  $('amsg').textContent = '';
  history.push({ role: 'user', content: text });
  history = history.slice(-10);

  const r = await fetch(GROQ + 'chat/completions', {
    method: 'POST',
    headers: { 'Authorization': 'Bearer ' + key, 'Content-Type': 'application/json' },
    body: JSON.stringify({
      model: MODEL, stream: true, temperature: 0.55, max_tokens: 260, reasoning_effort: 'low',
      messages: new Array({ role: 'system', content: buildSystemPrompt() }).concat(history)
    })
  });
  if (!r.ok) throw new Error('AI ' + r.status + ' ' + (await r.text()).slice(0, 70));

  const rd = r.body.getReader(), dec = new TextDecoder();
  let buf = '', full = '', pend = '';

  const sentences = final => {
    for (;;) {
      const m = pend.match(/^([\s\S]{15,}?[.!?…])(\s|$)/);
      if (!m) break;
      say(m[1], activeLang);
      pend = pend.slice(m[0].length);
    }
    if (final && pend.trim()) {
      say(pend, activeLang);
      pend = '';
    }
  };

  const feed = tk => {
    full += tk; pend += tk;
    $('amsg').textContent = clean(full);
    sentences(false);
  };

  for (;;) {
    const { done, value } = await rd.read();
    if (done) break;
    buf += dec.decode(value, { stream: true });
    const lines = buf.split('\n'); buf = lines.pop();
    for (const l of lines) {
      if (!l.startsWith('data:')) continue;
      const d = l.slice(5).trim(); if (!d || d === '[DONE]') continue;
      try { feed(JSON.parse(d).choices[0].delta.content || ''); } catch (e) {}
    }
  }

  const memMatch = full.match(/\[MEM:([^\]]+)\]/);
  if (memMatch) {
    const newFact = memMatch[1].trim();
    if (newFact && !memory.includes(newFact)) {
      memory = (memory ? memory + '; ' : '') + newFact;
      memory = memory.slice(-400);
      try { localStorage.setItem('jarvis_mem', memory); } catch (e) {}
    }
  }

  sentences(true);
  history.push({ role: 'assistant', content: clean(full) });
  streamDone = true;
  maybeListen();
}

async function processUserText(text) {
  $('umsg').textContent = '«' + text + '»';
  if (/(^|\s)(стоп|выход|отключись|отключиться|отключайся|заверши сеанс|stop|exit|to‘xta|toxta|chiqish|o‘ch|och|tugat)(\s|$|[.,!?])/i.test(text)) {
    quitAfter = true;
    streamDone = true;
    say(activeLang === 'uz' ? 'Xo‘p, Usmonjon, ko‘rishguncha.' : (activeLang === 'en' ? 'Alright Usmonjon, talk soon.' : 'До связи, Усмонжон.'), activeLang);
    return;
  }

  const noteMatch = text.match(/^(?:заметка|eslatma|note)\s*[:\-]\s*(.+)$/i);
  if (noteMatch && noteMatch[1]) {
    addNote(noteMatch[1]);
    streamDone = true;
    say(activeLang === 'uz' ? 'Qayd qilib qo‘ydim, Usmonjon.' : (activeLang === 'en' ? 'Saved to your notes.' : 'Записал в заметки.'), activeLang);
    $('amsg').textContent = activeLang === 'uz' ? 'Qayd qilib qo‘ydim: ' + noteMatch[1].trim() : 'Сохранено: ' + noteMatch[1].trim();
    return;
  }

  await ask(text);
}

async function handleAudio(blob) {
  setMode('think', 'РАСПОЗНАЮ');
  streamDone = false;
  try {
    const j = await stt(blob);
    const text = (j.text || '').trim();
    if (text.length < 2) { streamDone = true; maybeListen(); return; }
    await processUserText(text);
  } catch (e) {
    $('amsg').textContent = '[' + String(e.message).slice(0, 110) + ']';
    streamDone = true; maybeListen();
  }
}

let stream, AC, an, buf, rec, chunks = new Array(), speaking = false, lastVoice = 0, startT = 0;
const THRESH = 0.02, BARGE_THRESH = 0.065, SILENCE = 850, MIN = 380;
const mimes = new Array('audio/webm;codecs=opus', 'audio/webm', 'audio/mp4', 'audio/ogg');
const MIME = mimes.find(m => window.MediaRecorder && MediaRecorder.isTypeSupported(m)) || '';

function level() {
  an.getFloatTimeDomainData(buf);
  let s = 0;
  for (let i = 0; i < buf.length; i++) s += buf[i] * buf[i];
  return Math.sqrt(s / buf.length);
}

function begin() {
  chunks.length = 0;
  rec = new MediaRecorder(stream, MIME ? { mimeType: MIME } : {});
  rec.ondataavailable = e => { if (e.data.size) chunks.push(e.data); };
  rec.start();
  speaking = true;
  startT = Date.now();
  setMode('listen', 'ЗАПИСЬ ГОЛОСА...');
}

function finish(send) {
  speaking = false;
  const r = rec;
  if (send) setMode('think', 'ОБРАБОТКА');
  r.onstop = () => { if (send) handleAudio(new Blob(chunks, { type: r.mimeType || 'audio/webm' })); };
  r.stop();
}

setInterval(() => {
  if (!an) return;
  const now = Date.now();
  const v = level();
  if (v > 0.01) audioBoost = Math.max(audioBoost, v);

  if (mode === 'speak' && v > BARGE_THRESH) {
    interruptSpeech();
    streamDone = true;
    setMode('listen', 'СЛУШАЮ');
    lastVoice = now;
    if (!speaking) begin();
    return;
  }

  if (mode !== 'listen') {
    if (speaking) finish(false);
    return;
  }
  if (now < resumeAt) return;

  if (v > THRESH) {
    lastVoice = now;
    if (!speaking) begin();
  } else if (speaking && now - lastVoice > SILENCE) {
    finish(lastVoice - startT > MIN);
  }
}, 50);

async function tryMic() {
  try {
    stream = await navigator.mediaDevices.getUserMedia({ audio: { echoCancellation: true, noiseSuppression: true, autoGainControl: true } });
  } catch (e) {
    $('umsg').textContent = 'Разреши микрофон в настройках Android';
    setTimeout(tryMic, 1500);
    return;
  }
  AC = new (window.AudioContext || window.webkitAudioContext)();
  await AC.resume();
  an = AC.createAnalyser();
  an.fftSize = 1024;
  AC.createMediaStreamSource(stream).connect(an);
  buf = new Float32Array(an.fftSize);
  $('umsg').textContent = '';
  streamDone = true;
  say(activeLang === 'uz' ? 'Salom, Usmonjon! Eshitaman, gapir.' : (activeLang === 'en' ? 'Hey Usmonjon, I am listening.' : 'Салом, Усмонжон! Я готов.'), activeLang);
}

$('tsend').onclick = () => {
  const val = $('tinput').value.trim();
  if (!val) return;
  $('tinput').value = '';
  if (speaking) finish(false);
  processUserText(val).catch(e => {
    $('amsg').textContent = '[' + String(e.message).slice(0, 110) + ']';
    streamDone = true; maybeListen();
  });
};
$('tinput').onkeydown = e => { if (e.key === 'Enter') $('tsend').click(); };

$('clearBtn').onclick = () => {
  history = new Array();
  memory = '';
  try { localStorage.removeItem('jarvis_mem'); } catch (e) {}
  $('umsg').textContent = '';
  $('amsg').textContent = activeLang === 'uz' ? 'Suhbat va xotira tozalandi.' : 'История и память очищены.';
};

$('notesBtn').onclick = () => {
  renderNotes();
  $('notesModal').style.display = 'flex';
};
$('closeNotesBtn').onclick = () => { $('notesModal').style.display = 'none'; };
$('addNoteBtn').onclick = () => {
  addNote($('noteInput').value);
  $('noteInput').value = '';
};
$('noteInput').onkeydown = e => { if (e.key === 'Enter') $('addNoteBtn').click(); };

$('cfgBtn').onclick = () => {
  $('k').value = key;
  $('setup').style.display = 'flex';
};
$('kclose').onclick = () => { $('setup').style.display = 'none'; };

$('off').onclick = () => {
  interruptSpeech();
  try { Android.exit(); } catch (e) {}
};

$('ksave').onclick = () => {
  const v = $('k').value.trim();
  if (!v.startsWith('gsk_')) { $('k').value = ''; $('k').placeholder = 'Ключ должен начинаться с gsk_'; return; }
  key = v;
  try { localStorage.setItem('groq_key', key); } catch (e) {}
  $('setup').style.display = 'none';
  if (!an) tryMic();
};

if (key) tryMic(); else $('setup').style.display = 'flex';
</script>
</body>
</html>
