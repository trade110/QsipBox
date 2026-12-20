from playwright.sync_api import sync_playwright
from pathlib import Path
import os,base64
with sync_playwright() as pw:
 b=pw.chromium.launch(executable_path=os.getenv('CHROME'),args=['--no-sandbox','--use-fake-device-for-media-stream','--use-fake-ui-for-media-stream'])
 def runpage(where,lang):
  d=Path(where);root=d.parent if d.name=='team' else d
  prefix='client' if d.name=='team' else 'invites'
  src=(d/(lang+'.html')).read_text().replace('/*PAIR_LIB*/',(root/'pair-lib.js').read_text()).replace('url(vazir.ttf)','url(data:font/ttf;base64,'+base64.b64encode((root/'vazir.ttf').read_bytes()).decode()+')')
  if (d/(prefix+'.js')).exists():src=src.replace('/*INVITES*/',(d/(prefix+'.js')).read_text()).replace('/*INVITE_STYLE*/',(d/(prefix+'.css')).read_text())
  page=b.new_page(viewport={'width':375,'height':800})
  page.set_default_timeout(6000)
  page.on('pageerror',lambda e:errors.append(str(e)))
  page.on('dialog',lambda d:d.accept())
  page.route('https://test.invalid/',lambda route:route.fulfill(content_type='text/html',body=src))
  page.add_init_script("""window.scans=[];window.SIP={init(){},team(v){scans.push(v)}};window.Box={messages:()=>'{}',read:()=>'{}',status:()=>'{}',join(v){scans.push(v)},greetingSeconds:()=>10,optionsSave:x=>window.opts=JSON.parse(x)}""")
  page.goto('https://test.invalid/')
  return page
 errors=[]
 host=runpage('assets','index')
 host.click('#nsetup');host.click('#menu37');host.select_option('#ivrMode','2')
 host.screenshot(path='/tmp/host08.png')
 host.click('#pairBody .solid')
 assert host.evaluate('opts.center.mode===2&&opts.center.members.length===2')
 for l in ['index','en','ar','fr','de','ru','zh']:
  phone=runpage('mobile/android/assets',l)
  team=runpage('mobile/android/assets/team',l)
  assert not errors,errors
  phone.click('#team')
  if l=='index':
   phone.screenshot(path='/tmp/plus09.png');team.screenshot(path='/tmp/team09.png')
  for ip,mode in [('192.168.12.100','-'),('2001:db8:1::1','D')]:
   code='QB2/'+ip+'/201/'+'a'*32+'/'+'b'*32+'/'+mode
   png=host.evaluate("x=>paintQR(x).toDataURL().split(',')[1]",code)
   phone.evaluate('x=>importPair(x)',code)
   assert phone.evaluate('scans.at(-1)')==code
   team.evaluate('x=>imageScan(x)',png)
   team.wait_for_function('x=>scans.at(-1)===x',arg=code)
  assert not errors,errors
  print(l,'local and direct QR accepted on both Plus entry points',flush=True)
  phone.close();team.close()
 b.close()
