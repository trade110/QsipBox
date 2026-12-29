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
function importPair(data){
 data=data.trim()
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
function preferCodecs(pc){
 for(const t of pc.getTransceivers?.()||[]){
  const kind=t.sender.track?.kind,key=cfg[kind+'Codec']
  if(!kind||!key||key==='auto'||!t.setCodecPreferences)continue
  try{
   const all=RTCRtpReceiver.getCapabilities(kind).codecs
   const match=c=>c.mimeType.toLowerCase()===(kind+'/'+key).toLowerCase()
   if(all.some(match))t.setCodecPreferences([...all.filter(match),...all.filter(c=>!match(c))])
  }catch(e){}
 }
}
function setBitrate(pc){
 for(let sender of pc.getSenders?.()||[])if(sender.track?.kind==='video'){
  try{const p=sender.getParameters();if(p.encodings?.length){p.encodings[0].maxBitrate=1000*(+cfg.kbps||1024);sender.setParameters(p).catch(()=>{})}}catch(e){}
 }
}

const reasons=({
fa:'اتصال به مرکز روی TCP 5100 برقرار نشد. آدرس و دسترسی اینترنت گوشی مرکزی را بررسی کنید.|ارتباط امن با مرکز تأیید نشد. دعوت تازه از مدیر بگیرید.|مرکز ورود را تأیید نکرد. ممکن است کد منقضی یا مصرف شده باشد.|ارتباط قطع شد. برای اتصال دوباره دعوت تازه بگیرید.|این دعوت مخصوص وای‌فای محلی است. برای دو سیم‌کارت از مدیر دعوت مرکز مستقیم بگیرید.',
en:'Cannot reach the host on TCP 5100. Check the address and network.|Secure connection failed.|No admission. Ask for a fresh invite.|Disconnected. Request a new invitation.|Wi-Fi only. Request a direct invitation for mobile data.',
ar:'تعذر الوصول إلى المركز عبر TCP 5100|تعذر التحقق من الاتصال الآمن|اطلب دعوة جديدة|انقطع الاتصال. اطلب دعوة جديدة|هذه الدعوة لشبكة محلية. اطلب دعوة مباشرة.',
fr:'Centre inaccessible sur TCP 5100|Échec de la connexion sécurisée|Demandez une autre invitation|Déconnecté. Renouvelez l’invitation.|Wi-Fi local uniquement. Demandez une invitation directe.',
de:'Zentrale über TCP 5100 nicht erreichbar|Sichere Verbindung fehlgeschlagen|Neue Einladung anfordern|Verbindung beendet. Neue Einladung anfordern.|Nur WLAN. Direkte Einladung anfordern.',
ru:'Центр недоступен по TCP 5100|Сбой защищённого соединения|Запросите новое приглашение|Связь прервана. Нужен новый код.|Только Wi-Fi. Запросите прямое приглашение.',
zh:'无法通过 TCP 5100 联系主机|安全连接失败|请请求新的邀请|连接已断开，请重新邀请|仅限局域网。请请求直连邀请。'
})[document.documentElement.lang.slice(0,2)].split('|')
function updateMembers(r){
 const i=['network','tls','ticket','ended','local'].indexOf(r.issue)
 if(i>=0)r.issue=reasons[i]
 else if(['timeout','route','connect','dns'].includes(r.issue)){
  const fa={timeout:'پاسخی از مرکز روی TCP 5100 نرسید. آدرس فعلی Box و دسترسی ورودی شبکه را بررسی کنید.',route:'گوشی به آدرس مرکز مسیر ندارد. سازگاری IPv4 و IPv6 دو شبکه را بررسی کنید.',connect:'اتصال TCP برقرار نشد. روشن بودن مرکز مستقیم و آدرس دعوت را بررسی کنید.',dns:'نام یا آدرس مرکز پیدا نشد. آدرس دعوت را بررسی کنید.'}
  r.issue=document.documentElement.lang.startsWith('fa')?fa[r.issue]:reasons[0]+' ('+r.issue+')'
 }
}
let page='chat',c={},state={}
function go(){page='chat'}
function back(){if($('pairLayer')){closePair();return true}if(session){endVideo();return true}return false}
book=[{number:'Qsip'}]
$('token').type='password'
$('token').autocomplete='off'
$('guest').querySelector('label').hidden=true
$('join').hidden=true
pollRoom()
setInterval(()=>{if(session)pollRoom()},40)
setInterval(()=>{if(!session)pollRoom()},280)
