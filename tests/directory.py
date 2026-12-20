import os,subprocess as sp,json,time,tempfile,math,wave,array
root=os.getcwd()
ps={}
def launch(name,args):
 p=sp.Popen([root+'/'+s if i==0 else s for i,s in enumerate(args.split())],stdin=sp.PIPE,stdout=sp.PIPE,text=True)
 ps[name]=p
 while True:
  s=p.stdout.readline()
  if not s or 'failed' in s:raise RuntimeError((name,s))
  if 'READY' in s:break
def act(name,cmd='status'):
 p=ps[name];p.stdin.write(cmd+'\n');p.stdin.flush()
 while True:
  s=p.stdout.readline()
  if not s:raise RuntimeError(name)
  if s.startswith('['):return json.loads(s)
  if s.startswith('rc '):
   assert s.strip()=='rc 0',(name,cmd,s)
   return
def wait(key,f):
 for _ in range(65):
  v=act(key)
  if f(v):return v
  time.sleep(.04)
 raise AssertionError((key,{k:act(k) for k in ps}))
def flow(a,n,b):
 act(a,n);wait(b,lambda v:v[1] in (2,3));act(b,'answer')
 wait('box',lambda v:v[5]==3)
 for src,dst in [(a,b),(b,a)]:
  act(src,'play');act(dst,'rec');time.sleep(.82);act(dst,'stop');act(src,'stop');time.sleep(.14)
  with wave.open('result.wav','rb') as w:
   data=array.array('h',w.readframes(w.getnframes()));r=w.getframerate()
   val=abs(sum(x*complex(math.cos(i*1000*math.pi/r),math.sin(i*1000*math.pi/r)) for i,x in enumerate(data)))/len(data)
   assert val>100,val
   print(src,dst,'500 Hz',int(val),flush=True)
  os.remove('result.wav')
 act(a,'end');wait('box',lambda v:not v[5]);wait(b,lambda v:not v[1]);time.sleep(.16)
with tempfile.TemporaryDirectory() as d:
 os.chdir(d)
 with wave.open('tone.wav','wb') as w:
  w.setparams((1,2,16000,0,'NONE',''));w.writeframes(array.array('h',[int(11000*math.sin(i*math.pi/16)) for i in range(16000)]).tobytes())
 try:
  os.environ.update(LOCAL_ONLY='1',PLAN='1')
  launch('box','box')
  ids=['12','4321','12345678','99999','66','890','9511','910001']
  for i,num in enumerate(ids):launch(num,'peer '+num+' test-extension-'+chr(65+i)+' '+str(32000+100*i))
  wait('box',lambda v:v[13]==255)
  print("8 extensions registered, no trunk")
  flow('12','4321','4321')
  flow('12345678','910001','910001')
  act('99999','7');wait('box',lambda v:v[5]==1);act('box','answer');wait('box',lambda v:v[5]==3);act('box','end');wait('99999',lambda v:not v[1])
  act('box','12345678');wait('12345678',lambda v:v[1]==3);act('12345678','answer');wait('box',lambda v:v[5]==3);act('box','end')
  print("Host and long extension bidirectional OK")
 finally:
  for p in ps.values():
   if p.poll() is None:p.kill()
   p.wait()
