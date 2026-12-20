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
  a.add_init_script("""window.SIP={init(){},connect:v=>window.account=JSON.parse(v)};window.mock={};window.Box={read:()=>'{}',status:()=>JSON.stringify(mock),messages:()=>mock.running?JSON.stringify({id:'200',online:'200,201',pin:'a'.repeat(32),numbers:'7,12,4321'}):'{}',join:x=>window.joined=x,start:x=>{window.cfg=JSON.parse(x);mock={running:true,v:[1,0,0,1,0,0,0,'',0,0,-1,[],[],1],kind:'Wi-Fi',ip:'192.168.1.23',lan:cfg.lan}},command:x=>window.sent=x}""")
  a.route("https://box.invalid/",lambda route:route.fulfill(content_type='text/html',body=(d/(lang+'.html')).read_text().replace('/*PAIR_LIB*/',(d/'pair-lib.js').read_text()).replace('url(vazir.ttf)','url(data:font/ttf;base64,'+__import__('base64').b64encode((d/'vazir.ttf').read_bytes()).decode()+')')))
  a.goto('https://box.invalid/')
  assert not errors,errors
  return a
 def decode(a):
  return a.evaluate("""async()=>{let img=new Image();img.src='data:image/svg+xml;charset=utf-8,'+encodeURIComponent(document.querySelector('#pairCode svg').outerHTML);await img.decode();let c=document.createElement('canvas');c.width=c.height=600;let g=c.getContext('2d');g.drawImage(img,0,0,600,600);return jsQR(g.getImageData(0,0,600,600).data,600,600).data}""")
 for l in ['index','en','ar','zh','ru','de','fr']:
  a=openapp('assets',l,390 if l=='index' else 320)
  a.click('#manage')
  def fill(i,n):a.locator('#desk .deskRow').nth(i).locator('input').first.fill(n)
  fill(0,'۷');fill(1,'12');fill(2,'12')
  a.click('#apply');assert a.is_visible('#bad')
  fill(2,'4321')
  a.click('#newDesk');fill(3,'12345678')
  if l=='index':
   a.evaluate("scrollTo(0,0)");a.screenshot(path='/tmp/editor.png')
  assert a.evaluate('document.documentElement.scrollWidth<=innerWidth')
  a.click('#quick');a.evaluate('refresh();pollRoom()')
  assert a.evaluate("!cfg.lines.length && cfg.directory[3].number==='12345678'")
  if l=='index':a.screenshot(path='/tmp/home.png')
  a.locator('.deskInfo button').first.click()
  if l=='index':a.screenshot(path='/tmp/sipqr.png')
  svg=a.evaluate("""async()=>{let img=new Image();img.src='data:image/svg+xml;charset=utf-8,'+encodeURIComponent(document.querySelector('#pairCode svg').outerHTML);await img.decode();let c=document.createElement('canvas');c.width=c.height=320;let g=c.getContext('2d');g.drawImage(img,0,0,320,320);return Array.from(g.getImageData(0,0,320,320).data.filter((v,i)=>i%4===0))}""")
  data=decode(a);assert data.startswith('QSIP1/192.168.1.23/12/')
  a.locator('.pairTabs button').last.click()
  chat=decode(a);assert chat.startswith('192.168.1.23/201/') and data.split('/')[-1] not in chat
  a.evaluate('closePair()');a.click('#ndial');a.fill('#digits','۱۲۳۴۵۶۷۸');a.click('#call')
  assert a.evaluate("sent==='12345678'")
  a.close()
  guest=openapp('assets',l,320);guest.click('#nchat');guest.evaluate('(s)=>importPair(s)',chat)
  assert guest.evaluate('joined')==chat;guest.close()
  t=openapp('mobile/android/assets',l,320);t.click('#badge')
  t.evaluate('''async svg=>{
   let img=new ImageData(new Uint8ClampedArray(svg.flatMap(v=>[v,v,v,255])),320,320)
   let cv=document.createElement('canvas');cv.width=cv.height=320
   let g=cv.getContext('2d');window.drawqr=setInterval(()=>g.putImageData(img,0,0),70)
   navigator.mediaDevices.getUserMedia=async()=>cv.captureStream(12)
  }''',svg)
  t.click('#scanQR')
  t.wait_for_selector("#pairLayer",state="detached",timeout=8000)
  t.evaluate('clearInterval(drawqr)')
  assert t.input_value('#ext')=='12' and t.input_value('#port')=='5098' and not t.is_checked('#privateNet')
  t.check('#privateNet');t.click('#join')
  assert t.evaluate("account.port===5098&&account.mode===1&&account.ext==='12'")
  t.close();assert not errors,errors
  print(l,'PASS',flush=True)
 b.close()
