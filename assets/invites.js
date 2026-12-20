let guestDirect=false
const ui=({
fa:"تنظیمات پیشرفته|مرکز مستقیم روی گوشی|آدرس گوشی یا دامنه|اعتبار دعوت (دقیقه)|مهلت تأیید (دقیقه)|ذخیره|دعوت یک‌بارمصرف|اشتراک‌گذاری|ذخیره تصویر|انتخاب از گالری|در انتظار تأیید|تأیید و ادامه|قطع دسترسی|دعوت فعال|لغو دعوت|پیام|صوتی|تصویری|این کد فقط یک اتصال می‌دهد. آن را تنها برای گیرنده بفرستید.|اتصال مستقیم به آدرس قابل‌دسترسی گوشی و TCP 5100 نیاز دارد. در صورت تغییر آدرس، دعوت تازه بسازید.|فعلاً فقط با میزبان در ارتباط است.|تا پایان همین اتصال|آدرس عمومی پیدا نشد|گفت‌وگوها|شماره داخلی|شروع مرکز مستقیم|اسکن کنید یا عکس دعوت را از گالری باز کنید.|ورود با دعوت|دوباره بساز|شبکه محلی|بدون خط شهری • صدا، تصویر و پیام",
en:"Advanced settings|Direct phone hub|Phone address or domain|Invite lifetime (min)|Approval timeout (min)|Save|One-use invite|Share|Save image|Choose from photos|Awaiting approval|Approve|Disconnect|Active invite|Cancel invite|Message|Audio|Video|One connection only. Send privately to the recipient.|Direct access requires a reachable phone address and TCP 5100. Reissue after an address change.|Host only until approved.|Until disconnect|No public address found|Chats|Extension|Start direct hub|Scan or choose an invitation image from photos.|Join by invitation|Regenerate|Local network|No trunk • Voice, video and chat",
ar:"إعدادات متقدمة|مركز مباشر على الهاتف|عنوان الهاتف أو النطاق|مدة الدعوة بالدقائق|مهلة الموافقة بالدقائق|حفظ|دعوة لمرة واحدة|مشاركة|حفظ الصورة|اختيار صورة|بانتظار الموافقة|موافقة|قطع الاتصال|دعوة نشطة|إلغاء الدعوة|رسالة|صوت|فيديو|اتصال واحد فقط. أرسلها للمستلم وحده.|يتطلب الاتصال عنوان هاتف متاح ومنفذ TCP 5100. جدد الدعوة عند تغيير العنوان.|المضيف فقط حتى الموافقة|حتى قطع الاتصال|لا يوجد عنوان عام|المحادثات|داخلي|تشغيل المركز المباشر|امسح الرمز أو اختر صورة الدعوة.|الانضمام بدعوة|تجديد|شبكة محلية|صوت وفيديو ورسائل بلا خط",
fr:"Réglages avancés|Centre direct sur mobile|Adresse ou domaine|Invitation (min)|Délai d’accord (min)|Enregistrer|Invitation unique|Partager|Enregistrer l’image|Choisir une photo|En attente|Autoriser|Déconnecter|Invitation active|Annuler l’invitation|Message|Audio|Vidéo|Une seule connexion. Envoi privé uniquement.|Adresse accessible et TCP 5100 requis. Renouveler si l’adresse change.|Hôte seul avant accord.|Jusqu’à déconnexion|Aucune adresse publique|Discussions|Poste|Démarrer le centre direct|Scanner ou ouvrir l’image reçue.|Rejoindre|Renouveler|Réseau local|Voix, vidéo et messages sans ligne",
de:"Erweiterte Einstellungen|Direkte Handy-Zentrale|Adresse oder Domain|Einladung (Min.)|Freigabefrist (Min.)|Speichern|Einmalige Einladung|Teilen|Bild speichern|Foto auswählen|Wartet auf Freigabe|Zulassen|Trennen|Einladung aktiv|Widerrufen|Nachricht|Audio|Video|Nur eine Verbindung. Privat versenden.|Erreichbare Adresse und TCP 5100 erforderlich. Bei Adresswechsel neu einladen.|Bis zur Freigabe nur Zentrale.|Bis zur Trennung|Keine öffentliche Adresse|Chats|Nebenstelle|Zentrale direkt starten|Code scannen oder Bild öffnen.|Beitreten|Erneuern|Lokales Netz|Sprache, Video und Chat ohne Amtsleitung",
zh:"高级设置|手机直连中心|手机地址或域名|邀请有效期（分钟）|审批时限（分钟）|保存|一次性邀请|分享|保存图片|从相册选择|等待批准|批准|断开|邀请有效|撤销邀请|消息|语音|视频|仅限一次连接，请私发给接收人。|需要可访问的手机地址与 TCP 5100。地址变化后重新邀请。|批准前只能联系主机。|直至断开|未找到公网地址|聊天|分机|开启直连中心|扫描或打开邀请图片。|接受邀请|重新生成|局域网|无需外线，可语音、视频和聊天",
ru:"Расширенные настройки|Прямой центр на телефоне|Адрес или домен|Срок приглашения (мин)|Ожидание решения (мин)|Сохранить|Разовое приглашение|Поделиться|Сохранить фото|Открыть фото|Ждёт решения|Разрешить|Отключить|Приглашение активно|Отозвать|Сообщение|Аудио|Видео|Одно подключение. Отправьте лично.|Нужен доступный адрес и TCP 5100. При смене адреса обновите код.|До одобрения доступен только центр.|До отключения|Нет публичного адреса|Чаты|Добавочный|Запустить центр|Сканируйте или откройте фото.|Войти|Обновить|Локальная сеть|Звонки, видео и чат без линии"
})[document.documentElement.lang.slice(0,2)].split('|')
let cfg=JSON.parse(Box.options?.()||'{}'),modes='',profileIndex=0,qrIndex=0,cache={},previous=''
const directAddr=()=>cfg.addr||Box.directAddress?.()||''
const btn=(label,fn,cls='')=>{let b=document.createElement('button');b.type='button';b.textContent=label;b.className=cls;b.onclick=fn;return b}
const addText=(el,t,tag='p',cls='')=>{let n=document.createElement(tag);n.className=cls;n.textContent=t;el.append(n);return n}
const ident=i=>String(200+i)
function advanced(){
 const w=pairLayer(ui[0])
 addText(w,ui[19])
 const addr=document.createElement('input');addr.dir='ltr';addr.placeholder=Box.directAddress?.()||ui[22];addr.value=cfg.addr||'';addr.maxLength=120
 addText(w,ui[2],'label').append(addr)
 function choice(label,v){
  let s=document.createElement('select')
  for(let i of [1,2,5,10,15,30,60])s.add(new Option(i,i))
  s.value=v;addText(w,label,'label').append(s);return s
 }
 const ttl=choice(ui[3],cfg.ttl||10),grace=choice(ui[4],cfg.grace||5)
 function save(){
  let host=addr.value.trim()
  if(host&&!/^[a-zA-Z0-9.:-]{2,120}$/.test(host))return alert(ui[2])
  cfg={addr:host,ttl:+ttl.value,grace:+grace.value};Box.optionsSave(JSON.stringify(cfg));closePair();return true
 }
 w.append(btn(ui[5],save,'solid'))
 if(!state.running)w.append(btn(ui[25],()=>{
  if(!save())return
  if(!directAddr()){alert(ui[22]);return advanced()}
  if(book.length<2||!directoryOK()){go('setup');return}
  c={...c,remoteOnly:true,directory:book.map(x=>({...x})),lan:check('lan'),wifi:$('net').value==='w',save:check('save')}
  Box.start(JSON.stringify(c));go('home')
 }))
}
function avatar(el,x,i){
 const a=addText(el,x.name?.trim()?.slice(0,1)||x.number.slice(-2),'span','avatar')
 a.style.background=['#1b625d','#267c70','#456797','#964f63','#865631'][i%5]
}
function status(i){return ({P:ui[10],Q:ui[13],A:dict[16]})[modes[i-1]]||dict[17]}
function showDirectory(live,lan,v){
 const entries=c.directory||book,mask=v[13]||0
 const sig=JSON.stringify([live,lan,mask,modes,entries.map(x=>[x.name,x.number]),!!roomPin,state.remote])
 if(sig===statusSig)return
 statusSig=sig
 const list=$('directory');list.replaceChildren()
 entries.forEach((x,i)=>{
  let row=btn('',()=>i&&live&&(lan||state.remote)?profile(i):go('setup'),'person')
  avatar(row,x,i)
  const desc=addText(row,'','span','desc')
  addText(desc,x.name||ui[24]+' '+x.number,'b')
  let label=i?status(i):dict[1]
  addText(desc,(x.name?x.number+'  ·  ':'')+label+(i&&mask&(1<<(i-1))?' · SIP ✓':''),'small',modes[i-1]==='P'?'pending':'')
  if(i&&live&&(lan||state.remote))addText(row,modes[i-1]==='P'?'●':modes[i-1]==='A'?'✓':'QR','span','action')
  list.append(row)
 })
 if(!live&&$('pairCode'))closePair()
}
function decide(i,allow){Box.decide(ident(i),allow);delete cache[i];closePair();pollRoom();refresh()}
function profile(i){
 let x=c.directory[i],m=modes[i-1],w=pairLayer(ui[24]+' '+x.number)
 profileIndex=i;w.dataset.profile=i
 avatar(w,x,i);addText(w,x.name||x.number,'h2');addText(w,status(i))
 if(m==='P'||m==='A'){
  const controls=addText(w,'','div','actions')
  for(const [j,label] of [ui[15],ui[16],ui[17]].entries())controls.append(btn(label,()=>{closePair();openThread(ident(i));if(j)videoCall(j===1)}))
  addText(w,m==='P'?ui[20]:ui[21])
  if(m==='P')w.append(btn(ui[11],()=>decide(i,true),'solid'))
  w.append(btn(ui[12],()=>decide(i,false),'deny'))
 }else{
  w.append(btn(ui[6],()=>showInvite(i),'solid'))
  if(m==='Q')w.append(btn(ui[14],()=>decide(i,false),'deny'))
 }
 if(state.lan){
  const details=addText(w,'','details');addText(details,'Qsip Plus · SIP · '+ui[29],'summary')
  addText(details,[state.ip+':5098 UDP',x.number,x.sip].join('\n'),'code').dir='ltr'
 }
}
function showInvite(i,force=false){
 let addr=state.remote?directAddr():''
 if(state.remote&&!addr){alert(ui[22]);return advanced()}
 let data=!force&&modes[i-1]==='Q'&&cache[i]||Box.invite(ident(i),addr,cfg.ttl||10,cfg.grace||5)
 if(!data)return alert(dict[17])
 cache[i]=data;pollRoom()
 const w=pairLayer(ui[6]+' · '+c.directory[i].number);w.dataset.qr=i
 const qr=qrcode(0,'M');qr.addData(data);qr.make()
 const n=qr.getModuleCount(),canvas=document.createElement('canvas'),size=12
 canvas.width=canvas.height=(n+8)*size;canvas.id='pairCode'
 const g=canvas.getContext('2d');g.fillStyle='white';g.fillRect(0,0,canvas.width,canvas.height);g.fillStyle='#071d21'
 for(let y=0;y<n;y++)for(let x=0;x<n;x++)if(qr.isDark(y,x))g.fillRect((x+4)*size,(y+4)*size,size,size)
 w.append(canvas);addText(w,(state.remote?ui[1]:ui[29])+' · '+ui[3]+' '+(cfg.ttl||10),'b');addText(w,ui[18])
 const actions=addText(w,'','div','actions')
 for(let j=0;j<2;j++)actions.append(btn(ui[7+j],()=>Box.exportQR(canvas.toDataURL().split(',')[1],!!j),j?'':'solid'))
 w.append(btn(ui[28],()=>showInvite(i,true)),btn(ui[14],()=>decide(i,false),'deny'))
}
function importPair(data){
 let f=data.split('/')
 if(f.length!==6||f[0]!=='QB2'||!/^20[1-8]$/.test(f[2])||![f[3],f[4]].every(v=>/^[0-9a-f]{32}$/.test(v))||!(f[5]==='-'&&privateHost(f[1])||f[5]==='D'&&/^[a-zA-Z0-9.:-]{2,120}$/.test(f[1])))return alert(dict[11])
 if(confirm(ui[27]+' • '+f[1]+'\n'+ui[21])){go('chat');guestDirect=f[5]==='D';Box.join(data);$('token').value=''}
}
function imageScan(data){
 let img=new Image()
 img.onload=()=>{
  let c=document.createElement('canvas');c.width=img.width;c.height=img.height
  let g=c.getContext('2d');g.drawImage(img,0,0)
  let qr=jsQR(g.getImageData(0,0,c.width,c.height).data,c.width,c.height)
  if(qr)importPair(qr.data);else alert(dict[11])
 }
 img.onerror=()=>alert(dict[11]);img.src='data:image/png;base64,'+data
}
function updateMembers(r){
 let next=r.states||''
 if(next===modes)return
 const w=$('pairBody'),i=+(w?.dataset.profile||w?.dataset.qr||0),before=modes
 modes=next
 for(let k=1;k<=8;k++)if(next[k-1]!=='Q')delete cache[k]
 if(i&&next[i-1]!==before[i-1]){if(state.running)profile(i);else closePair()}
}
$('alerts').before(btn(ui[0],advanced,'advanced'))
$('power').after(btn(ui[0],advanced,'advanced'))
$('guest').querySelector('p').textContent=ui[26]
$('guest').querySelector('b').textContent=ui[27]
$('scanQR').after(btn(ui[9],()=>Box.pickImage(),'advanced'))
$('token').placeholder='QB2/…'
$('chat').querySelector('h1').textContent=ui[23]
$('video').textContent=ui[17];$('video').before(btn(ui[16],()=>videoCall(true),'soundBtn'))
$('video').parentNode.classList.add('chatHead')
$('peer').before(addText(document.createElement('div'),'','span','avatar'))
$('peer').parentNode.firstChild.id='peerPic'
$('social').prepend(addText(document.createElement('div'),'','div','decision'))
function peerControls(){
 let id=$('peer').value,i=+id-200,d=document.querySelector('.decision');d.replaceChildren()
 if(!id)return
 let x=me==='200'?c.directory?.[i]:null
 txt('peerPic',x?.name?.slice(0,1)||extLabel(id).slice(-2))
 if(me==='200'&&modes[i-1]==='P')d.append(btn(ui[11],()=>decide(i,true)),btn(ui[12],()=>decide(i,false),'deny'))
}
const shortcut=btn(ui[27],()=>go('chat'),'light');shortcut.id='joinShortcut'
$('home').querySelector('article').after(shortcut)
