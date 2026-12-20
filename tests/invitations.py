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
 for lang in ['index','en','de','ar','fr','ru','zh']:
  a=openapp('assets',lang,390 if lang=='index' else 320)
  a.evaluate("""()=>{
   window.mode='-';Object.assign(Box,{
    directAddress:()=>'2001:db8::1',optionsSave(){},
    invite:(id)=>{mode='Q';return 'QB2/2001:db8::1/'+id+'/'+'a'.repeat(32)+'/'+'b'.repeat(32)+'/D'},
    exportQR:(s,save)=>window.result=[s,save],
    decide:(id,b)=>mode=b?'A':'-',
    messages:()=>JSON.stringify({id:'200',online:mode==='P'||mode==='A'?'200,201':'200',pin:'a'.repeat(32),states:mode+'-------',numbers:'7,12,4321'})
   })
   book[0].number='7';book[1].number='12';book[1].name='Sara';book[2].number='4321';book[2].name='Ali'
   advanced()
  }""")
  a.locator('#pairBody button').last.click()
  a.evaluate("()=>{mock.remote=true;mock.lan=false;refresh();pollRoom();refresh()}")
  a.locator('.person').nth(1).click()
  a.click('#pairBody .solid')
  a.click('#pairBody .solid')
  assert a.evaluate('!result[1] && result[0].length>3000')
  a.locator('.actions button').last.click()
  assert a.evaluate('result[1]')
  a.evaluate('imageScan(result[0])')
  a.wait_for_function("window.joined?.startsWith('QB2/2001:db8::1/201/')")
  a.evaluate("go('home')")
  if lang=='index':a.screenshot(path='/tmp/qr.png')
  a.evaluate("mode='P';pollRoom();refresh()")
  if lang=='index':a.screenshot(path='/tmp/profile.png')
  a.click('#pairBody .solid')
  a.evaluate("""()=>{openThread('201');record('201','سلام، صدای من رو داری؟',false);record('201','سلام سارا، بله کاملاً واضحه.',true);record('201','عالیه، تماس تصویری رو هم امتحان کنیم؟',false)}""")
  if lang=='index':a.screenshot(path='/tmp/chats.png')
  assert a.evaluate('document.documentElement.scrollWidth<=innerWidth')
  assert not errors,errors
  print(lang,'OK',flush=True);a.close()
