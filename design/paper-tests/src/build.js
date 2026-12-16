// DayPact paper test sheets. Run: node build.js  (needs Playwright + Chromium)
// Writes HTML to ../html, PDFs to ../pdf, share image to ../png.
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const OUT = path.resolve(__dirname, '..');
const VERSION = 'v0.1, 16 Dec 2026';

// ---------- Icons (stroke only, work in black and white) ----------
const svg = (body, s = 28) =>
  `<svg width="${s}" height="${s}" viewBox="0 0 32 32" fill="none" stroke="#111" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${body}</svg>`;
const ICON = {
  morning: (s) => svg('<path d="M4 24h24"/><path d="M9 24a7 7 0 0 1 14 0"/><path d="M16 9v4M7 15l2.5 2M25 15l-2.5 2"/><path d="M13 6l3-3 3 3"/>', s),
  afternoon: (s) => svg('<circle cx="16" cy="16" r="6"/><path d="M16 3v3M16 26v3M3 16h3M26 16h3M6.8 6.8l2.1 2.1M23.1 23.1l2.1 2.1M6.8 25.2l2.1-2.1M23.1 8.9l2.1-2.1"/>', s),
  evening: (s) => svg('<path d="M4 24h24"/><path d="M9 24a7 7 0 0 1 14 0"/><path d="M16 9v4M7 15l2.5 2M25 15l-2.5 2"/><path d="M13 3l3 3 3-3"/>', s),
  night: (s) => svg('<path d="M21 4a12 12 0 1 0 7 19A10 10 0 0 1 21 4z"/>', s),
  before: (s) => svg('<circle cx="16" cy="16" r="12"/><circle cx="16" cy="16" r="7"/>', s),
  after: (s) => svg('<circle cx="16" cy="16" r="12"/><circle cx="16" cy="16" r="7" fill="#111"/>', s),
};
const SLOTS = [
  ['morning', 'Morning'],
  ['afternoon', 'Afternoon'],
  ['evening', 'Evening'],
  ['night', 'Night'],
];

// Sticker colours: all dark enough for a white mark. The number or letter is
// always printed, so colour is never the only cue.
const COLOURS = ['#1f4e9c', '#b3261e', '#1b7a3d', '#6b3fa0', '#a84b00', '#00666b', '#7a5200', '#ad1457', '#3c4043', '#4d5c00'];
const sticker = (label, i, shape = 'circle', size = 15) =>
  `<span class="stk ${shape}" style="width:${size}mm;height:${size}mm;background:${COLOURS[i % COLOURS.length]};font-size:${size * 1.45}pt">${label}</span>`;

// ---------- Shared CSS ----------
const CSS = (orient) => `
@page { size: A4 ${orient}; margin: 0; }
* { box-sizing: border-box; margin: 0; padding: 0; }
html { -webkit-print-color-adjust: exact; print-color-adjust: exact; }
body { font-family: 'Inter', 'Noto Sans', 'DejaVu Sans', sans-serif; color: #111; background: #fff; font-feature-settings: 'tnum' 1; }
.page { width: ${orient === 'landscape' ? '297mm' : '210mm'}; height: ${orient === 'landscape' ? '210mm' : '297mm'}; padding: 10mm 12mm; display: flex; flex-direction: column; gap: 4mm; overflow: hidden; page-break-after: always; position: relative; }
.page:last-child { page-break-after: auto; }
h1 { font-size: 26pt; font-weight: 700; letter-spacing: -0.01em; line-height: 1.1; }
h2 { font-size: 16pt; font-weight: 700; line-height: 1.2; }
h3 { font-size: 13pt; font-weight: 700; }
p, li { font-size: 11pt; line-height: 1.45; }
.muted { color: #444; }
.small { font-size: 9pt; }
.blank { display: inline-block; border-bottom: 1.5px solid #111; min-width: 40mm; height: 1.2em; vertical-align: bottom; }
.head { display: flex; justify-content: space-between; align-items: flex-end; gap: 8mm; border-bottom: 3px solid #111; padding-bottom: 3mm; }
.head .meta { font-size: 10pt; color: #444; text-align: right; }
.foot { margin-top: auto; border-top: 1.5px solid #111; padding-top: 2.5mm; display: flex; flex-wrap: wrap; gap: 2mm 8mm; font-size: 11pt; align-items: center; }
.foot .note { width: 100%; font-weight: 600; }
.foot .brand { margin-left: auto; font-size: 8pt; color: #666; }
.replaced { border: 2px solid #111; padding: 1.5mm 3mm; font-weight: 700; font-size: 10pt; }
table { border-collapse: collapse; width: 100%; table-layout: fixed; }
th, td { border: 1.5px solid #111; vertical-align: middle; }
th { font-size: 12pt; font-weight: 700; text-align: left; padding: 2mm; background: #f2f2f2; }
.tick { display: inline-block; width: 6mm; height: 6mm; border: 2px solid #111; border-radius: 1mm; vertical-align: middle; position: relative; }
.tick.on::after { content: ''; position: absolute; left: 1.4mm; top: 0.1mm; width: 1.6mm; height: 3.4mm; border: solid #111; border-width: 0 2.4px 2.4px 0; transform: rotate(45deg); }
.stk { display: inline-flex; align-items: center; justify-content: center; color: #fff; font-weight: 800; line-height: 1; }
.stk.circle { border-radius: 50%; }
.stk.square { border-radius: 2mm; }
.sample { background: #111; color: #fff; font-weight: 700; font-size: 11pt; padding: 2mm 4mm; border-radius: 1.5mm; }
`;
const doc = (title, orient, pages) =>
  `<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>${title}</title><style>${CSS(orient)}${EXTRA}</style></head><body>${pages}</body></html>`;

// ---------- Chart pieces ----------
const EXTRA = `
.chart th.slot { text-align: center; font-size: 13pt; }
.chart th.slot div { display: flex; flex-direction: column; align-items: center; gap: 1mm; }
.chart td { padding: 2mm; }
.chart td.stkc { text-align: center; }
.photo { width: 100%; height: 100%; border: 1.5px dashed #777; border-radius: 2mm; display: flex; align-items: center; justify-content: center; font-size: 9pt; color: #666; text-align: center; }
.name { font-size: 18pt; font-weight: 700; line-height: 1.15; }
.diff { margin-top: 1.5mm; font-size: 10pt; color: #444; }
.diff b { font-size: 22pt; color: #111; letter-spacing: 0.02em; }
.slotc { text-align: center; }
.slotc .amt { font-size: 22pt; font-weight: 800; }
.slotc .unit { font-size: 10pt; color: #444; }
.food { font-size: 11pt; font-weight: 600; }
.food div { display: flex; align-items: center; gap: 1.5mm; margin: 1mm 0; }
.compact td { padding: 0.8mm 2mm; } .compact .food div { margin: 0.3mm 0; } .compact .tick { width: 4.8mm; height: 4.8mm; } .compact .photo { font-size: 8pt; } .compact th { padding: 1mm 2mm; }
.lines { flex: 1; background: repeating-linear-gradient(to bottom, transparent 0, transparent calc(9mm - 1px), #999 calc(9mm - 1px), #999 9mm); }
`;
const COLS = `<colgroup><col style="width:21mm"><col style="width:44mm"><col style="width:72mm"><col><col><col><col><col style="width:32mm"></colgroup>`;
const slotHeader = (ic = 30) =>
  `<tr><th>Sticker</th><th>Photo of strip</th><th>Medicine name<br><span class="small muted">and the text that differs</span></th>${SLOTS.map(([k, l]) => `<th class="slot"><div>${ICON[k](ic)}${l}</div></th>`).join('')}<th>Food</th></tr>`;
const foodCell = (v) =>
  `<td class="food"><div><span class="tick ${v === 'before' ? 'on' : ''}"></span>${ICON.before(20)} Before</div><div><span class="tick ${v === 'after' ? 'on' : ''}"></span>${ICON.after(20)} After</div></td>`;
const chartRow = (m, i, shape, h) => `<tr style="height:${h}mm">
  <td class="stkc">${m ? sticker(m.stk, i, shape, Math.min(15, h - 4)) : `<span class="stk ${shape}" style="width:${Math.min(15, h - 4)}mm;height:${Math.min(15, h - 4)}mm;border:2px dashed #777"></span>`}</td>
  <td style="padding:1.5mm">${m && m.photo ? m.photo : '<div class="photo">Stick or print<br>photo here</div>'}</td>
  <td>${m ? `<div class="name">${m.name}</div><div class="diff">Look for: <b>${m.diff}</b></div>` : '<div class="lines" style="height:100%"></div>'}</td>
  ${SLOTS.map(([k]) => `<td class="slotc">${m && m.slots[k] ? `<div class="amt">${m.slots[k]}</div><div class="unit">${m.unit}</div>` : ''}</td>`).join('')}
  ${foodCell(m && m.food)}
</tr>`;
const chartFoot = (f = {}) => `<div class="foot">
  <span>Made on <span class="blank" style="min-width:32mm">${f.on || ''}</span></span>
  <span>Made by <span class="blank" style="min-width:38mm">${f.by || ''}</span></span>
  <span>From prescription dated <span class="blank" style="min-width:32mm">${f.rx || ''}</span></span>
  <span class="replaced">REPLACED ON: ____________</span>
  <span class="note">If anything changes, check with the doctor or pharmacist. Write only what the doctor or pharmacist told you.</span>
  <span class="brand">DayPact paper test, ${VERSION}</span>
</div>`;

// ---------- Sheet 1: chart for one person (blank) ----------
const chartPage = (opts) => `<section class="page chart">
  <div class="head"><div>${opts.sample ? '<span class="sample">SAMPLE with made-up medicines. Not medical advice.</span>' : ''}<h1 style="margin-top:${opts.sample ? '2mm' : '0'}">Medicines for <span class="blank" style="min-width:70mm;font-size:26pt">${opts.person || ''}</span></h1></div>
  <div class="meta">Keep this sheet next to the medicines.<br>Match the sticker on the strip to this chart.</div></div>
  <table>${COLS}${slotHeader()}${Array.from({ length: opts.rows }, (_, i) => chartRow(opts.meds && opts.meds[i], i, 'circle', opts.rowH)).join('')}</table>
  <div class="small muted" style="display:flex;gap:8mm;align-items:center"><span>${ICON.before(16)} Before food = empty plate</span><span>${ICON.after(16)} After food = full plate</span><span>In each time box write how much, exactly as the doctor wrote it. Leave it empty if none.</span></div>
  ${chartFoot(opts.foot)}
</section>`;

// ---------- Sheet 2: couple ----------
const personBlock = (n, shape, mark) => `<div style="border:3px solid #111;border-radius:3mm;padding:2.5mm 3mm;display:flex;flex-direction:column;gap:2mm">
  <div style="display:flex;align-items:center;gap:4mm"><h2 style="font-size:17pt">Person ${n}: <span class="blank" style="min-width:80mm"></span></h2><span class="small muted">Stickers for this person: ${mark}</span></div>
  <table>${COLS}${slotHeader(20)}${[0, 1, 2].map((i) => chartRow(null, i, shape, 13.5)).join('')}</table></div>`;
const couplePage = () => `<section class="page chart compact" style="gap:3mm">
  <div class="head"><h1>Medicines for two people</h1><div class="meta">One box per person. Never mix them.<br>Person 1 uses number stickers. Person 2 uses letter stickers.</div></div>
  ${personBlock(1, 'circle', 'numbers in circles (1, 2, 3)')}
  ${personBlock(2, 'square', 'letters in squares (A, B, C)')}
  ${chartFoot()}
</section>`;

// ---------- Example data (made-up names, no real dosing) ----------
const strip = (c, n) => `<svg viewBox="0 0 120 70" width="100%" height="100%"><rect x="3" y="8" width="114" height="54" rx="6" fill="#e9edf2" stroke="#555" stroke-width="1.5"/>${Array.from({ length: n }, (_, i) => `<ellipse cx="${18 + i * 21}" cy="35" rx="7" ry="11" fill="${c}" stroke="#555"/>`).join('')}<text x="60" y="68" font-size="7" text-anchor="middle" fill="#666" font-family="Inter">photo</text></svg>`;
const EX = [
  { stk: '1', name: 'Calmora 10', diff: '10', unit: 'tablet', slots: { morning: '1' }, food: 'before', photo: strip('#fff', 5) },
  { stk: '2', name: 'Calmora 20', diff: '20', unit: 'tablet', slots: { night: '1' }, food: 'after', photo: strip('#fff', 5) },
  { stk: '3', name: 'Zentrix D', diff: 'D', unit: 'tablet', slots: { afternoon: '1' }, food: 'after', photo: strip('#f4c542', 4) },
  { stk: '4', name: 'Herbava Churna', diff: 'Churna', unit: 'spoon', slots: { morning: '1', evening: '1' }, food: 'after', photo: strip('#9b6b3d', 3) },
];
const EXFOOT = { on: '16 Dec 2026', by: 'Sateesh (sample)', rx: '10 Dec 2026' };

// ---------- Sheet 3: stickers ----------
const cut = 'border:1px dashed #888;';
const stickerGrid = (labels, shape, size, cols) =>
  `<div style="display:grid;grid-template-columns:repeat(${cols},1fr);gap:0">${labels.map((l, i) => `<div style="${cut}display:flex;align-items:center;justify-content:center;padding:1.5mm">${sticker(l, i, shape, size)}</div>`).join('')}</div>`;
const NUMS = '1 2 3 4 5 6 7 8 9 10'.split(' ');
const LETS = 'A B C D E F G H I J'.split(' ');
const stickerPage = () => `<section class="page">
  <div class="head"><h1>Stickers for look-alike strips</h1><div class="meta">Cut on the dashed lines.<br>Put clear tape over each sticker.</div></div>
  <ol style="padding-left:6mm;display:grid;grid-template-columns:1fr 1fr;gap:1mm 8mm">
    <li>Give each medicine its own sticker. Never two the same for one person.</li>
    <li>Stick one on the strip and one on the box.</li>
    <li>Put the same sticker on the chart, next to the photo.</li>
    <li>Number and colour both count. Read the number, not only the colour.</li>
  </ol>
  <h3>Person 1: numbers in circles. Big (for boxes) and small (for strips)</h3>
  ${stickerGrid(NUMS, 'circle', 15, 10)}
  ${stickerGrid([...NUMS, ...NUMS], 'circle', 12, 10)}
  <h3>Person 2: letters in squares. Big and small</h3>
  ${stickerGrid(LETS, 'square', 15, 10)}
  ${stickerGrid([...LETS, ...LETS], 'square', 12, 10)}
  <h3>Spare: write your own</h3>
  <div style="display:grid;grid-template-columns:repeat(10,1fr)">${Array.from({ length: 10 }, () => `<div style="${cut}height:22mm;display:flex;align-items:center;justify-content:center"><span style="width:18mm;height:18mm;border:2px solid #111;border-radius:50%"></span></div>`).join('')}</div>
  <div class="foot"><span>Print at 100% size (no "fit to page"). Big sticker is 15 mm, small is 12 mm.</span><span class="brand">DayPact paper test, ${VERSION}</span></div>
</section>`;

// ---------- Sheet 4: child syrup dose and fever log ----------
const logPage = (n) => `<section class="page" style="gap:3mm">
  <div class="head"><div><h1>Child dose and fever log</h1><p class="muted">Both parents write here. One line for every dose and every temperature check.</p></div><div class="meta">Page ${n}<br>Recorded by the family</div></div>
  <div style="display:grid;grid-template-columns:1fr 1fr;gap:2.5mm 8mm;font-size:11.5pt">
    <span>Child's name <span class="blank" style="min-width:55mm"></span></span>
    <span>Parent initials: <span class="blank" style="min-width:14mm"></span> and <span class="blank" style="min-width:14mm"></span></span>
    <span>Syrup name <span class="blank" style="min-width:58mm"></span></span>
    <span>Course ends on <span class="blank" style="min-width:45mm"></span></span>
    <span style="grid-column:1/3">Temperature unit, choose once: <span class="tick"></span> °C &nbsp; <span class="tick"></span> °F</span>
    <span style="grid-column:1/3">Doctor's words (copy exactly) <span class="blank" style="min-width:128mm"></span></span>
    <span style="grid-column:1/3">Check temperature every <span class="blank" style="min-width:25mm"></span> until <span class="blank" style="min-width:40mm"></span> (doctor's words)</span>
  </div>
  <div style="border:2.5px solid #111;border-radius:2mm;padding:2mm 3mm;font-weight:700;font-size:12.5pt">Before you give a dose, read the last line first. Was a dose already given?</div>
  <table><colgroup><col style="width:20mm"><col style="width:18mm"><col style="width:27mm"><col><col style="width:18mm"><col style="width:18mm"><col style="width:36mm"></colgroup>
  <tr><th>Date</th><th>Time</th><th>Temp.<br><span class="small">(unit above)</span></th><th>Medicine given</th><th>ml</th><th>Who</th><th>Note</th></tr>
  ${Array.from({ length: 17 }, () => '<tr style="height:9.6mm"><td></td><td></td><td></td><td></td><td></td><td></td><td></td></tr>').join('')}
  </table>
  <div class="foot"><span class="note">This sheet does not say if a reading is high or normal. Ask your doctor. Talk to the doctor before stopping a course.</span><span class="brand">DayPact paper test, ${VERSION}</span></div>
</section>`;

// ---------- Sheet 5: weekly promise tracker ----------
const promisePage = () => `<section class="page">
  <div class="head"><div><h1>My weekly promise</h1><p class="muted">One promise. One person who confirms it. Four to eight weeks.</p></div><div class="meta">Example: Sunday vitamin D<br>Done, then confirmed by a person</div></div>
  <div style="display:flex;flex-direction:column;gap:4mm;font-size:13pt">
    <span>I, <span class="blank" style="min-width:60mm"></span>, chose this promise myself. <span class="tick"></span></span>
    <span>Every <span class="blank" style="min-width:35mm"></span> at <span class="blank" style="min-width:25mm"></span> I will <span class="blank" style="min-width:75mm"></span></span>
    <span>My checker is <span class="blank" style="min-width:55mm"></span>. They agreed to reply. <span class="tick"></span></span>
    <span>When it is done, I send a "done" message. They reply to confirm.</span>
  </div>
  <table><colgroup><col style="width:16mm"><col style="width:28mm"><col style="width:28mm"><col style="width:34mm"><col style="width:34mm"><col></colgroup>
  <tr><th>Week</th><th>Date</th><th>Done at<br><span class="small">(time)</span></th><th>Confirmed by</th><th>How</th><th>If missed, what happened?</th></tr>
  ${Array.from({ length: 8 }, (_, i) => `<tr style="height:13mm"><td style="text-align:center;font-size:16pt;font-weight:700">${i + 1}</td><td></td><td></td><td></td><td class="small" style="padding:1.5mm 2mm"><span class="tick" style="width:4.5mm;height:4.5mm"></span> Message<br><span class="tick" style="width:4.5mm;height:4.5mm"></span> In person</td><td></td></tr>`).join('')}
  </table>
  <div style="border:1.5px solid #111;border-radius:2mm;padding:3mm 4mm;display:flex;flex-direction:column;gap:2mm">
    <h3>After four weeks, talk together. Write the words you hear.</h3>
    <p>1. Did the promise get done? What helped? <span class="blank" style="width:100%"></span></p>
    <p>2. How did the check feel, to the person and to the checker? <span class="blank" style="width:100%"></span></p>
    <p>3. Would the person want more help, or less? Their words. <span class="blank" style="width:100%"></span></p>
  </div>
  <div class="foot"><span class="note">Only the person who makes the promise decides to start or stop it.</span><span class="brand">DayPact paper test, ${VERSION}</span></div>
</section>`;

// ---------- Sheet 6: message templates ----------
const bubble = (text, me = true) =>
  `<div style="align-self:${me ? 'flex-end' : 'flex-start'};max-width:80%;border:1.5px solid #111;border-radius:${me ? '3mm 3mm 0 3mm' : '3mm 3mm 3mm 0'};background:${me ? '#eef3ee' : '#fff'};padding:2mm 3.5mm;font-size:12pt;line-height:1.35">${text}</div>`;
const msgBlock = (title, sub, bubbles) =>
  `<div style="border:1.5px solid #111;border-radius:2.5mm;padding:3mm 4mm;display:flex;flex-direction:column;gap:2mm"><h3>${title}</h3><p class="small muted">${sub}</p>${bubbles}</div>`;
const B = (s) => `<b>[${s}]</b>`;
const waPage = () => `<section class="page" style="gap:3.5mm">
  <div class="head"><div><h1>Message templates</h1><p class="muted">Copy, fill the [brackets], send by hand. Use the same words every time, so it is easy to search.</p></div><div class="meta">For WhatsApp or any chat app<br>No automatic messages</div></div>
  ${msgBlock('1. Weekly promise', 'The person sends "done". The checker replies.', bubble(`DONE: ${B('promise')}, ${B('day')} ${B('time')}`) + bubble(`CONFIRMED: ${B('promise')}. Seen by ${B('name')}`, false) + bubble(`Checking in on ${B('promise')}. Reply DONE when it is done.`, false))}
  ${msgBlock('2. Child syrup dose', 'Both parents in one chat. Before giving a dose, scroll up and read the last DOSE line.', bubble(`DOSE: ${B('syrup name')}, ${B('ml')} ml, at ${B('time')}, by ${B('name')}`) + bubble(`SEEN: dose at ${B('time')}. ${B('name')}`, false))}
  ${msgBlock('3. Fever check', 'Write the number and the unit. Do not add "high" or "normal". The doctor decides that.', bubble(`TEMP: ${B('number')} ${B('°C or °F')} at ${B('time')}, checked by ${B('name')}`))}
  ${msgBlock('4. Sharing the chart', 'Send the chart image or PDF to the family group. Pin or star it.', bubble(`CHART: medicines for ${B('name')}, made on ${B('date')}, from prescription dated ${B('date')}. The old chart is replaced. Please delete it.`) + bubble(`GOT IT. Old chart deleted. ${B('name')}`, false))}
  <div class="foot"><span>Tip: star or pin the latest chart. Keep one chat per person or child.</span><span class="brand">DayPact paper test, ${VERSION}</span></div>
</section>`;

// ---------- Sheet 7: observation notes for step 0 ----------
const obsBlock = (title, qs) => `<div style="border:1.5px solid #111;border-radius:2.5mm;padding:3mm 4mm;display:flex;flex-direction:column;gap:1.5mm"><h3>${title}</h3>${qs.map((q) => `<p>${q}</p><div class="lines" style="flex:none;height:9mm"></div>`).join('')}</div>`;
const obsPage = () => `<section class="page" style="gap:3mm">
  <div class="head"><div><h1>Step 0 observation notes</h1><p class="muted">Write what happened and the exact words people used. Not what you hoped.</p></div><div class="meta">Tester <span class="blank" style="min-width:30mm"></span><br>Dates <span class="blank" style="min-width:30mm"></span></div></div>
  ${obsBlock('Test A: picture chart for parents (two weeks)', ['Do they use it? Which tablet did they pick, and was it right?', 'What did they ask you? Was any tablet confused with another?', 'What on the sheet had to change?'])}
  ${obsBlock('Test B: four Sundays, weekly promise', ['Did the person do it? On time?', 'Did they dislike the check? Their words:', 'What did they say about a phone pause? Their words:'])}
  ${obsBlock('Test C: child syrup and fever log (one course)', ['Did both parents log every dose?', 'Did a double dose almost happen? What stopped it?', 'How long did one line take to write?'])}
  <div class="foot"><span class="note">If paper or messages solve it, that part may not need an app.</span><span class="brand">DayPact paper test, ${VERSION}</span></div>
</section>`;

// ---------- Share image 1080 x 1350 (example chart) ----------
const shareHTML = () => `<!DOCTYPE html><html><head><meta charset="utf-8"><style>
* { box-sizing: border-box; margin: 0; padding: 0; }
body { width: 1080px; height: 1350px; font-family: Inter, sans-serif; color: #111; background: #fff; padding: 48px 52px; display: flex; flex-direction: column; gap: 22px; }
.stk { display: inline-flex; align-items: center; justify-content: center; color: #fff; font-weight: 800; border-radius: 50%; width: 88px; height: 88px; font-size: 52px; flex: none; }
.card { border: 3px solid #111; border-radius: 18px; padding: 18px 22px; display: flex; gap: 22px; align-items: center; }
.ph { width: 150px; height: 92px; flex: none; }
.nm { font-size: 44px; font-weight: 800; line-height: 1.05; }
.df { font-size: 24px; color: #444; margin-top: 4px; } .df b { color: #111; font-size: 32px; }
.slots { display: flex; gap: 10px; margin-top: 12px; flex-wrap: wrap; }
.sl { border: 2.5px solid #111; border-radius: 10px; padding: 6px 12px; font-size: 26px; font-weight: 700; display: flex; gap: 8px; align-items: center; }
.food { font-size: 26px; font-weight: 700; display: flex; gap: 8px; align-items: center; }
</style></head><body>
<div style="display:flex;justify-content:space-between;align-items:flex-end;border-bottom:5px solid #111;padding-bottom:16px"><div><div style="background:#111;color:#fff;display:inline-block;font-size:22px;font-weight:700;padding:6px 14px;border-radius:8px">SAMPLE, made-up medicines</div><div style="font-size:64px;font-weight:800;margin-top:10px">Medicines for Amma</div></div></div>
${EX.map((m, i) => `<div class="card"><span class="stk" style="background:${COLOURS[i]}">${m.stk}</span><div class="ph">${m.photo}</div><div style="flex:1"><div class="nm">${m.name}</div><div class="df">Look for: <b>${m.diff}</b></div><div class="slots">${SLOTS.filter(([k]) => m.slots[k]).map(([k, l]) => `<span class="sl">${ICON[k](34)} ${l}: ${m.slots[k]} ${m.unit}</span>`).join('')}<span class="food">${ICON[m.food](34)} ${m.food === 'before' ? 'Before food' : 'After food'}</span></div></div></div>`).join('')}
<div style="margin-top:auto;border-top:3px solid #111;padding-top:14px;font-size:24px;line-height:1.45">Made on 16 Dec 2026 by Sateesh. From prescription dated 10 Dec 2026.<br><b>If anything changes, check with the doctor or pharmacist.</b></div>
</body></html>`;

// ---------- Build ----------
const SHEETS = [
  ['01-chart-one-person', 'Picture medicine chart, one person', 'landscape', chartPage({ rows: 5, rowH: 25 })],
  ['02-chart-couple', 'Picture medicine chart, two people', 'landscape', couplePage()],
  ['03-chart-example-filled', 'Picture medicine chart, filled sample', 'landscape', chartPage({ rows: 4, meds: EX, person: 'Amma', sample: true, foot: EXFOOT, rowH: 18 })],
  ['04-sticker-sheet', 'Stickers for look-alike strips', 'portrait', stickerPage()],
  ['05-child-dose-fever-log', 'Child dose and fever log', 'portrait', logPage(1)],
  ['06-weekly-promise-tracker', 'Weekly promise tracker', 'portrait', promisePage()],
  ['07-message-templates', 'Message templates', 'portrait', waPage()],
  ['08-step0-observation-notes', 'Step 0 observation notes', 'portrait', obsPage()],
];

(async () => {
  for (const d of ['html', 'pdf', 'png']) fs.mkdirSync(path.join(OUT, d), { recursive: true });
  const browser = await chromium.launch();
  const page = await browser.newPage();
  for (const [file, title, orient, body] of SHEETS) {
    const html = doc(`DayPact: ${title}`, orient, body);
    const hp = path.join(OUT, 'html', `${file}.html`);
    fs.writeFileSync(hp, html);
    await page.goto('file://' + hp);
    await page.pdf({ path: path.join(OUT, 'pdf', `${file}.pdf`), preferCSSPageSize: true, printBackground: true });
  }
  // Share image
  const sp = path.join(OUT, 'html', '09-share-image-1080.html');
  fs.writeFileSync(sp, shareHTML());
  const p2 = await browser.newPage({ viewport: { width: 1080, height: 1350 } });
  await p2.goto('file://' + sp);
  await p2.screenshot({ path: path.join(OUT, 'png', '09-chart-share-image-1080x1350.png') });
  await browser.close();
  console.log('done');
})();
