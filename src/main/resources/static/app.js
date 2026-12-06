const $=s=>document.querySelector(s);
const statuses={REPORTED:['Reported','bg-blue-50 text-blue-700'],UNDER_REVIEW:['Under review','bg-amber-50 text-amber-700'],IN_PROGRESS:['In progress','bg-violet-50 text-violet-700'],RESOLVED:['Resolved','bg-emerald-50 text-emerald-700'],REJECTED:['Rejected','bg-rose-50 text-rose-700']};
function esc(v=''){return String(v).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}

function showWelcomeIntro(){
 const intro=$('#welcomeIntro');if(!intro)return;
 try{if(sessionStorage.getItem('civicSignalIntroSeen')){intro.remove();return}sessionStorage.setItem('civicSignalIntroSeen','1')}catch{}
 document.body.classList.add('overflow-hidden');let timer;
 const close=()=>{clearTimeout(timer);intro.classList.add('intro-hidden');document.body.classList.remove('overflow-hidden');window.setTimeout(()=>intro.remove(),520);document.removeEventListener('keydown',onKey)};
 const onKey=e=>{if(e.key==='Escape')close()};$('#skipIntro').onclick=close;document.addEventListener('keydown',onKey);timer=window.setTimeout(close,window.matchMedia('(prefers-reduced-motion: reduce)').matches?1600:4200);
}
showWelcomeIntro();

async function load(){
 const response=await fetch('/api/issues'+($('#filter').value?'?status='+$('#filter').value:''));
 let items=await response.json(),q=$('#search').value.toLowerCase();
 items=items.filter(i=>(i.title+' '+i.description+' '+i.location+' '+i.category).toLowerCase().includes(q));
 $('#count').textContent=items.length+' reports';$('#empty').classList.toggle('hidden',items.length!==0);
 $('#issues').innerHTML=items.map(i=>{const s=statuses[i.status]||statuses.REPORTED;return `<a href="/issue.html?id=${i.id}" class="block overflow-hidden rounded-2xl border bg-white hover:shadow-md">${i.imageUrl?`<img src="${esc(i.imageUrl)}" alt="Community issue photo" class="h-44 w-full object-cover">`:''}<div class="p-5"><div class="flex justify-between"><span class="rounded-full bg-slate-100 px-3 py-1 text-xs">${esc(i.category)}</span><span class="rounded-full ${s[1]} px-3 py-1 text-xs font-semibold">${s[0]}</span></div><h2 class="mt-3 text-lg font-bold">${esc(i.title)}</h2><p class="mt-2 text-base text-slate-600">${esc(i.description)}</p><div class="mt-4 flex justify-between border-t pt-3 text-sm text-slate-500"><span>${esc(i.location)}</span><span>${esc(i.reporterName)} · ${new Date(i.createdAt).toLocaleDateString()}</span></div></div></a>`}).join('');
}

fetch('/api/auth/me').then(r=>r.ok?r.json():null).then(u=>{if(!u)return;$('#nav').innerHTML=`<a href="/map.html" class="rounded-xl px-3 py-2 text-slate-600 hover:bg-slate-100">Issue map</a><a href="/contacts.html" class="rounded-xl px-3 py-2 text-slate-600 hover:bg-slate-100">Pune contacts</a><a href="/profile.html" class="flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-3 py-2 text-slate-700 hover:bg-slate-50">${u.profileImageUrl?`<img src="${esc(u.profileImageUrl)}" alt="" class="h-8 w-8 rounded-full object-cover">`:`<span class="grid h-8 w-8 place-items-center rounded-full bg-blue-100 text-sm font-bold text-blue-700">${esc(u.name.slice(0,1).toUpperCase())}</span>`}<span>${esc(u.name)}<span class="block text-xs font-normal text-slate-500">My profile</span></span></a>${u.role==='ADMIN'?'<a class="rounded-xl px-3 py-2 font-semibold text-blue-700 hover:bg-blue-50" href="/admin.html">Admin</a>':''}<button id="logout" class="rounded-xl border border-slate-200 px-4 py-2.5 text-slate-700 hover:bg-slate-50">Log out</button>`;$('#logout').onclick=async()=>{await fetch('/api/auth/logout',{method:'POST'});location.reload()}});

let reportMap=null,reportPin=null;
function setReportPin(lat,lng,source){
 const latValue=Number(lat),lngValue=Number(lng);
 $('#reportForm [name=latitude]').value=latValue;$('#reportForm [name=longitude]').value=lngValue;
 if(!reportPin)reportPin=L.marker([latValue,lngValue]).addTo(reportMap);else reportPin.setLatLng([latValue,lngValue]);
 reportMap.setView([latValue,lngValue],Math.max(reportMap.getZoom(),16));
 const location=$('#reportForm [name=location]');if(!location.value.trim()||location.value.startsWith('GPS pin:'))location.value=`GPS pin: ${latValue.toFixed(5)}, ${lngValue.toFixed(5)}`;
 $('#reportLocationStatus').textContent=`${source} · ${latValue.toFixed(5)}, ${lngValue.toFixed(5)}. This pin will be shared with the report.`;
}
function initReportMap(){
 if(!window.L){$('#reportLocationStatus').textContent='Map library did not load. Try again with an internet connection.';return false}
 if(!reportMap){reportMap=L.map('reportMap').setView([18.5204,73.8567],12);L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{maxZoom:19,attribution:'&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'}).addTo(reportMap);reportMap.on('click',e=>{setReportPin(e.latlng.lat,e.latlng.lng,'Map pin selected')})}
 window.setTimeout(()=>reportMap.invalidateSize(),120);return true;
}

$('#reportBtn').onclick=()=>{$('#reportModal').showModal();initReportMap()};
document.querySelectorAll('.close').forEach(b=>b.onclick=()=>$('#reportModal').close());
$('#useReportLocation').onclick=()=>{
 if(!navigator.geolocation){$('#reportLocationStatus').textContent='Location is not available in this browser.';return}
 $('#reportLocationStatus').textContent='Requesting location permission…';
 navigator.geolocation.getCurrentPosition(pos=>{if(!initReportMap())return;const {latitude,longitude,accuracy}=pos.coords;setReportPin(latitude,longitude,`Current GPS location (±${Math.round(accuracy)} m)`);reportMap.setView([latitude,longitude],16)},err=>{$('#reportLocationStatus').textContent=err.code===1?'Permission denied. You can still click the map to choose a point.':'Could not get GPS. Click the map to choose a point.'},{enableHighAccuracy:true,timeout:12000,maximumAge:30000});
};

const photo=$('#imageFile'),preview=$('#photoPreview');
photo.onchange=()=>{const f=photo.files[0];if(!f){preview.classList.add('hidden');return}preview.src=URL.createObjectURL(f);preview.classList.remove('hidden')};
$('#reportForm').onsubmit=async e=>{
 e.preventDefault();const body=Object.fromEntries(new FormData(e.target));body.sendToPmc=e.submitter?.value==='pmc';
 if(!body.latitude)delete body.latitude;if(!body.longitude)delete body.longitude;
 const file=photo.files[0];if(file){const fd=new FormData();fd.append('file',file);const up=await fetch('/api/uploads',{method:'POST',body:fd});if(!up.ok){alert('Photo upload failed. Use an image up to 5 MB.');return}body.imageUrl=(await up.json()).url}else body.imageUrl=null;
 const response=await fetch('/api/issues',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
 if(response.ok){const issue=await response.json();$('#reportModal').close();e.target.reset();preview.classList.add('hidden');if(reportPin){reportMap.removeLayer(reportPin);reportPin=null}$('#reportLocationStatus').textContent='Click the map to place a pin, or use GPS.';if(body.sendToPmc)alert(issue.pmcSubmittedAt?'Issue posted and emailed to PMC CARE. This does not confirm an official PMC ticket.':'Issue posted to CivicSignal, but the PMC email could not be sent. Open the issue details to retry.');load()}else alert('Could not publish report');
};
$('#filter').onchange=load;$('#search').oninput=load;load();
