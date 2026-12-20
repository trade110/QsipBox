from playwright.sync_api import sync_playwright
from pathlib import Path
from PIL import Image
import os
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv("CHROME","/tmp/chrome-headless-shell-linux64/chrome-headless-shell"),args=['--no-sandbox'])
 errors=[]
 def openapp(d,lang,width):
  d=Path(d)
  a=b.new_page(viewport={'width':width,'height':820})
  a.set_default_timeout(3000)
  a.on('pageerror',lambda e: (print(e),errors.append(str(e))))
  a.on('dialog',lambda d:d.accept())
  a.add_init_script("""window.SIP={init(){},connect:v=>window.account=JSON.parse(v)};window.mock={};window.Box={read:()=>'{}',status:()=>JSON.stringify(mock),messages:()=>mock.running?JSON.stringify({id:'200',online:'200,201',pin:'a'.repeat(32),numbers:'7,12,4321'}):'{}',join:x=>window.joined=x,start:x=>{window.cfg=JSON.parse(x);mock={running:true,v:[1,0,0,1,0,0,0,'',0,0,-1,[],[],1],kind:'Wi-Fi',ip:'192.168.1.23',lan:window.cfg.lan}},command:x=>window.sent=x}""")
  a.route("https://box.invalid/",lambda route:route.fulfill(content_type='text/html',body=(d/(lang+'.html')).read_text().replace('/*INVITES*/',(d/'invites.js').read_text()).replace('/*INVITE_STYLE*/',(d/'invites.css').read_text()).replace('/*PAIR_LIB*/',(d/'pair-lib.js').read_text()).replace('url(vazir.ttf)','url(data:font/ttf;base64,'+__import__('base64').b64encode((d/'vazir.ttf').read_bytes()).decode()+')')))
  a.goto('https://box.invalid/')
  assert not errors,errors
  return a
 a=openapp('assets','index',390)
 a.set_default_timeout(12000)
 a.evaluate("""()=>{window.ready=false;window.mode='-';window.saved={};Object.assign(Box,{
  saveBook:()=>true,optionsSave:v=>window.saved=JSON.parse(v),
  start:v=>{window.initial=JSON.parse(v);mock={running:true,boxOnly:true,ip:'192.168.5.14',lan:true,v:[1]};setTimeout(()=>window.ready=true,600)},
  messages:()=>mock.running?JSON.stringify({id:'200',states:mode+'-------',online:'200',pin:'a'.repeat(32),ready:window.ready}):'{}',
  ticket:()=>window.lastTicket,
  invite:(id,addr,t,g)=>{if(!window.ready)throw Error('early');window.mode='Q';return window.lastTicket='QB2/192.168.5.14/'+id+'/'+crypto.randomUUID().replaceAll('-','')+'/'+'b'.repeat(32)+'/-'},
  exportQR:(data,save)=>window.savedQR=data})}""")
 a.click('#nsetup')
 a.screenshot(path='/tmp/menu07.png')
 a.click('#menu2');a.fill('#extNum','۴۵۶۷');a.fill('#extName','واحد فروش');a.click('#pairBody .solid')
 assert a.evaluate("book[3].number==='4567'")
 a.screenshot(path='/tmp/ext07.png')
 a.click('#nsetup');a.click('#menu5')
 a.click('.codecItem:nth-child(2) button:first-of-type')
 assert a.evaluate("saved.sipOrder==='UAGO'")
 a.screenshot(path='/tmp/audio07.png')
 a.click('#nsetup');a.click('#menu6');a.select_option('#optimageFormat','WebP')
 a.click('#nsetup');a.click('#menu7');a.click('#optalerts')
 assert a.evaluate("saved.alerts===false&&saved.imageFormat==='WebP'")
 a.click('#nhome')
 a.click('[data-slot="1"]');a.click('#pairBody .solid')
 a.wait_for_selector('#pairCode')
 a.click('.actions .solid');a.evaluate("imageScan(savedQR)")
 a.wait_for_function("window.joined===window.lastTicket")
 assert a.evaluate("initial.localBox && initial.directory[3].number==='4567'")
 a.screenshot(path='/tmp/show07.png')
 a.evaluate("requestQR(1,true)")
 assert a.evaluate('window.joined!==window.lastTicket')
 assert not errors,errors
 print('PASS: Persian extension, codec order, video, message settings, delayed startup, generated QR PNG roundtrip and reissue')
