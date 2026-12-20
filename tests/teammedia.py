from playwright.sync_api import sync_playwright
from pathlib import Path
from PIL import Image
import time,os,subprocess
wire=None
if os.getenv("WIRE"):
 wire=subprocess.Popen(["bash","tests/teamwire.sh","forward"],text=True,stdin=subprocess.PIPE,stdout=subprocess.PIPE)
 while True:
  status=wire.stdout.readline().strip()
  if status=="READY":break
  if not status:raise RuntimeError("Room test failed")
  print(status)
 print("Routing messages and media through Room.java using TLS",flush=True)
with sync_playwright() as p:
 b=p.chromium.launch(executable_path=os.getenv("CHROME","/tmp/chrome-headless-shell-linux64/chrome-headless-shell"),args=['--no-sandbox','--disable-features=WebRtcHideLocalIpsWithMdns','--allow-loopback-in-peer-connection','--use-fake-device-for-media-stream','--use-fake-ui-for-media-stream','--autoplay-policy=no-user-gesture-required'])
 errors=[]
 def new(id):
  a=b.new_page(viewport={'width':390,'height':820})
  a.on('pageerror',lambda e:errors.append(str(e)))
  a.set_default_timeout(3500)
  a.add_init_script("""window.mock={};window.incoming=[];window.tx=[];window.Box={read:()=>'{}',start:x=>{window.cfg=JSON.parse(x);mock={running:true,ip:'192.168.1.20',kind:'Wi-Fi',lan:true,v:[1,200,0,1,1,0,0,'',0,0,-1,[200,200,403,200,200],[0,1,0,0,0]]}},status:()=>JSON.stringify(mock),command:x=>window.sent=x,post:(to,body)=>tx.push([to,body]),messages:()=>JSON.stringify({id:'%s',online:'200,201',items:incoming.splice(0)})}"""%id)
  d=Path('assets' if id=='200' else 'mobile/android/assets/team')
  js='invites' if id=='200' else 'client'
  body=(d/'index.html').read_text().replace('/*INVITES*/',(d/(js+'.js')).read_text()).replace('/*INVITE_STYLE*/',(d/(js+'.css')).read_text()).replace('/*PAIR_LIB*/',Path('assets/pair-lib.js').read_text())
  a.route('https://box.invalid/',lambda route:route.fulfill(content_type='text/html',body=body))
  a.goto('https://box.invalid/')
  return a
 x,y=new('200'),new('201')
 x.click('#nsetup');x.click('#menu4');x.check('#isp')
 for i in range(5):
  if i:x.click('#add')
  k=str(i or '')
  x.fill('#host'+k,'sip.example.com');x.fill('#num'+k,'0215555000'+str(i+1));x.fill('#pass'+k,'sample')
  x.select_option('#route'+k,str(200+i%3))
 assert x.is_hidden('#add')
 x.click('#apply');x.evaluate('refresh()')
 assert x.evaluate('window.cfg.lines.length===5&&window.cfg.lines[4].route===201')
 def shot(a,n):
  a.evaluate('scrollTo(0,0)');a.wait_for_timeout(120);a.screenshot(path='/tmp/rtc'+str(n)+'.png')
 shot(x,0)
 x.click('#ndial');x.select_option('#pick','1');x.fill('#digits','02155555555')
 x.once('dialog',lambda d:d.accept());x.click('#call');assert x.evaluate("sent==='9202155555555'")
 print('UI five lines and handset selection OK',flush=True)
 x.click('#nchat');x.evaluate('pollRoom()');y.evaluate('pollRoom()');assert not errors,errors
 def relay():
  for src,dst,name,target in [(x,y,'200','201'),(y,x,'201','200')]:
   for to,data in src.evaluate('tx.splice(0)'):
    assert to==target
    packet=name+data
    if wire:
     wire.stdin.write(packet+'\n');wire.stdin.flush();packet=wire.stdout.readline().rstrip('\n')
     assert packet==name+data
    dst.evaluate('(s)=>{incoming.push(s);pollRoom()}',packet)
  time.sleep(.06)
 def until(ok):
  for _ in range(100):
   relay()
   if ok():return
  print(errors,[a.evaluate("[document.hidden,document.querySelector('#chatnote').textContent,session?.pc?.iceConnectionState,session?.pc?.localDescription?.sdp.split('\\n').filter(v=>v.includes('candidate')),session?.pc?.remoteDescription?.sdp.length]") for a in (x,y)]);raise AssertionError()
 x.fill('#msg','سلام، تصویر رو هم تست کنیم؟');x.click('#send');relay()
 assert 'تصویر' in y.inner_text('#chatlog')
 y.fill('#msg','بله، آماده‌ام.');y.click('#send');relay()
 assert 'آماده' in x.inner_text('#chatlog')
 shot(x,1)
 for a in (x,y):
  a.evaluate("""window.RTCPeerConnection=class {
    constructor(){this.iceGatheringState='complete';this.iceConnectionState='connected'}
    addTrack(){} close(){} setRemoteDescription(){}
    createAnswer(){return {type:'answer',sdp:'a=candidate:test'}}
    createOffer(){return {type:'offer',sdp:'a=candidate:test'}}
    setLocalDescription(d){this.localDescription=d}
  }; true""")
 x.evaluate("cfg.imageFormat='WebP'");y.evaluate("cfg.imageFormat='WebP'");x.click('#video');until(lambda:y.is_visible('#accept'));y.click('#accept')
 until(lambda:y.evaluate("!!session?.pc?.localDescription"))
 for a in (x,y):a.evaluate("window.tracks=session.stream.getTracks();session.pc.oniceconnectionstatechange()")
 mode='Simulated ICE'
 x.evaluate("""()=>{let p=session.pc;window.simulate=v=>{Object.defineProperty(p,'iceConnectionState',{value:v,configurable:true});p.oniceconnectionstatechange()};simulate('disconnected');simulate('connected')}""")
 for i in range(90):relay()
 assert not x.evaluate("session.relay||false")
 x.evaluate("simulate('disconnected')")
 until(lambda:all(a.evaluate("!!(session?.relay && session.receivedAudio && document.querySelector('#still').naturalWidth>0)") for a in (x,y)))
 print("Video fallback after simulated ICE interruption OK")
 x.click('#cam');assert x.evaluate('!session.stream.getVideoTracks()[0].enabled');x.click('#cam')
 x.click('#mute');assert x.evaluate('!session.stream.getAudioTracks()[0].enabled')
 x.click('#hang');relay()
 assert all(a.evaluate("!session && tracks.every(t=>t.readyState==='ended')") for a in (x,y))
 assert not errors,errors
 print(mode,'Persian chat, consent, two-way video + audio, mute and camera release OK')
 x.evaluate("cfg.pcm='16'");y.evaluate("cfg.pcm='16'");x.click('.soundBtn');until(lambda:y.is_visible('#accept'));y.click('#accept')
 until(lambda:all(a.evaluate("!!(session?.receivedAudio && session.stream.getVideoTracks().length===0)") for a in (x,y)))
 x.click('#hang');relay()
 assert not errors,errors
 print('Two-way audio without camera stream OK')
 b.close()
 if wire:wire.stdin.close();wire.wait(timeout=5)
