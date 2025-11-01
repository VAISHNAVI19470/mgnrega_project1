
let dataAll = null;
async function init(){
  // load local data from server endpoint
  const r = await fetch('/api/districts');
  dataAll = await r.json();
  const select = document.getElementById('district');
  dataAll.districts.forEach(d => {
    const opt = document.createElement('option'); opt.value = d.district; opt.text = d.district;
    select.appendChild(opt);
  });
  // populate compare chart
  drawCompare();
  // load first district
  loadDistrict(dataAll.districts[0].district);
}

document.getElementById('load').addEventListener('click', () => {
  const sel = document.getElementById('district').value;
  loadDistrict(sel);
});

function loadDistrict(name){
  const d = dataAll.districts.find(x => x.district === name);
  if(!d) return;
  document.getElementById('raw').innerText = JSON.stringify(d, null, 2);
  // summary cards
  const cards = document.getElementById('cards'); cards.innerHTML = '';
  const s = d.summary;
  cards.appendChild(card('Total workers (12m)', s.total_workers_12m.toLocaleString()));
  cards.appendChild(card('Average workers / month', s.avg_workers_month.toLocaleString()));
  cards.appendChild(card('Total funds (₹)', s.total_funds_12m.toLocaleString()));
  cards.appendChild(card('Avg person-days / month', s.avg_person_days_month.toLocaleString()));
  // charts
  const months = d.monthly.months;
  drawBar('workersChart', months, d.monthly.workers, 'Workers');
  drawLine('fundsChart', months, d.monthly.funds, 'Funds (₹)');
  document.getElementById('chartTitle').innerText = 'Monthly Workers — ' + name;
}

function card(title, val){
  const el = document.createElement('div'); el.className = 'summary-card';
  el.innerHTML = `<h4>${title}</h4><div class="summary">${val}</div>`;
  return el;
}

function drawBar(canvasId, labels, values, label){
  const c = document.getElementById(canvasId);
  const ctx = c.getContext('2d'); ctx.clearRect(0,0,c.width,c.height);
  const w = c.width, h = c.height; const max = Math.max(...values,1);
  const barW = Math.floor((w-40)/values.length)-6;
  ctx.font = '12px Arial';
  labels.forEach((lab,i)=>{
    const x = 20 + i*(barW+6);
    const barH = Math.round((values[i]/max)*(h-60));
    ctx.fillStyle = '#0b6';
    ctx.fillRect(x, h-barH-40, barW, barH);
    ctx.fillStyle = '#333'; ctx.fillText(lab, x, h-18);
  });
}

function drawLine(canvasId, labels, values, label){
  const c = document.getElementById(canvasId);
  const ctx = c.getContext('2d'); ctx.clearRect(0,0,c.width,c.height);
  const w = c.width, h = c.height; const max = Math.max(...values,1);
  ctx.beginPath(); ctx.strokeStyle = '#0a6'; ctx.lineWidth = 2;
  values.forEach((v,i)=>{
    const x = 20 + i*((w-40)/values.length);
    const y = h-40 - (v/max)*(h-80);
    if(i===0) ctx.moveTo(x,y); else ctx.lineTo(x,y);
  });
  ctx.stroke();
  ctx.fillStyle = '#333'; ctx.font='12px Arial';
  labels.forEach((lab,i)=>{ const x=20 + i*((w-40)/labels.length); ctx.fillText(lab, x, h-18); });
}

function drawCompare(){
  const c = document.getElementById('compareChart');
  const ctx = c.getContext('2d'); ctx.clearRect(0,0,c.width,c.height);
  if(!dataAll) return;
  // show avg workers per district (from summary.avg_workers_month)
  const vals = dataAll.districts.map(d=>d.summary.avg_workers_month);
  const labels = dataAll.districts.map(d=>d.district.substring(0,8));
  const w = c.width, h = c.height; const max = Math.max(...vals,1);
  const barW = Math.floor((w-40)/vals.length)-2;
  ctx.font='10px Arial';
  vals.forEach((v,i)=>{
    const x=10 + i*(barW+2); const barH = Math.round((v/max)*(h-30));
    ctx.fillStyle = '#07a'; ctx.fillRect(x, h-barH-10, barW, barH);
  });
}

window.onload = init;
