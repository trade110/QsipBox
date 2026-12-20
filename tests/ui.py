from playwright.sync_api import sync_playwright
from pathlib import Path
from PIL import Image
import os
with sync_playwright() as p:
 b=p.chromium.launch(executable_path=os.getenv('CHROME','/tmp/chrome-headless-shell-linux64/chrome-headless-shell'),args=['--no-sandbox'])
 for w,h in [(320,568),(390,820)]:
  a=b.new_page(viewport={'width':w,'height':h})
  errors=[]
  a.on('pageerror',lambda e:errors.append(str(e)))
  a.set_default_timeout(2600)
  a.add_init_script("""window.mock={}; window.Box={read:()=>'{}',status:()=>JSON.stringify(mock),start:x=>{window.cfg=JSON.parse(x);mock={running:true,v:[1,cfg.host?200:0,0,1,0,0,0,'',0,0],ip:'192.168.1.23',kind:cfg.wifi?'Wi-Fi':'SIM',lan:cfg.lan}},command:x=>{window.sent=x;if(x==='stop')mock={}}}""")
  a.goto(Path('assets/index.html').resolve().as_uri())
  def shot(n):
   assert not errors,errors
   assert a.evaluate('document.documentElement.scrollWidth<=innerWidth')
   if w==390:
    a.evaluate('window.scrollTo(0,0)');a.wait_for_timeout(100);a.screenshot(path='/tmp/pb'+str(n)+'.png')
  a.click('#power');a.check('#save');a.click('#apply')
  a.wait_for_selector('#access');shot(0)
  a.click('summary');assert a.evaluate("cfg.a!==cfg.b && cfg.a.length===18 && cfg.lines.length===0")
  a.click('#ndial');a.fill('#digits','۲۰۱');shot(1);a.click('#call');assert a.evaluate("sent==='201'")
  a.evaluate("mock.v.splice(5,5,1,0,'202',0,1);refresh()");a.click('#answer');assert a.evaluate("sent==='answer'")
  a.evaluate('mock.v[5]=3;refresh()');a.click('#end');assert a.evaluate("sent==='end'")
  a.evaluate('mock.v[5]=0;refresh()');a.click('#power');a.evaluate('refresh()')
  a.click('#nsetup');a.select_option('#net','m');a.click('#apply');assert a.is_visible('#bad')
  a.fill('#host','sip.example.com');a.fill('#num','۰۲۱۱۲۳۴۵۶۷۸');a.fill('#pass','demo-only');shot(2)
  a.click('#apply');a.evaluate('refresh()');assert a.evaluate("!cfg.lan&&!cfg.wifi&&cfg.lines[0].number==='02112345678'&&cfg.lines[0].route===200")
  assert not errors,errors
  print('UI OK',w,h);a.close()
 b.close()
 image=Image.new('RGB',(1218,844),'#c7d9d5')
 for i,n in enumerate([2,1,0]):image.paste(Image.open('/tmp/pb%d.png'%n),(12+i*402,12))
 image.save('../QsipBox-0.2.0-preview.png')
