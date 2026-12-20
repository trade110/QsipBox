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
with tempfile.TemporaryDirectory() as d:
 os.chdir(d)
 with wave.open('tone.wav','wb') as w:
  w.setparams((1,2,16000,0,'NONE',''));w.writeframes(array.array('h',[int(11000*math.sin(i*math.pi/16)) for i in range(80000)]).tobytes())
 try:
  os.environ.update(LOCAL_ONLY='1',PLAN='1',CENTER='2')
  launch('box','box')
  ids=['12','4321','12345678','99999','66']
  for i,num in enumerate(ids):launch(num,'peer '+num+' test-extension-'+chr(65+i)+' '+str(32000+100*i))
  wait('box',lambda v:v[13]==31)
  for j,who in enumerate(ids[2:]):
   act(who,'700');wait(who,lambda v:v[1]==5 and v[2]==1)
   time.sleep(.25)
   if j==0:
    act(who,'rec');time.sleep(.65);act(who,'stop');time.sleep(.15)
    with wave.open('result.wav','rb') as w:
     data=array.array('h',w.readframes(w.getnframes()));assert max(data)>1000
    print('IVR audio received',flush=True)
   act(who,'key2')
   if j==0:
    wait('4321',lambda v:v[1]==3);act('4321','answer');wait('4321',lambda v:v[1]==5)
   else:wait('box',lambda v:v[14]==j)
  print('Two callers waiting for selected busy agent',flush=True)
  for j,who in enumerate(ids[2:]):
   act('4321','end');wait(who,lambda v:not v[1])
   if j<2:
    wait('4321',lambda v:v[1]==3);act('4321','answer');wait('4321',lambda v:v[1]==5)
  print('DTMF routing, FIFO order and call cleanup passed')
 finally:
  for p in ps.values():
   if p.poll() is None:p.kill()
   p.wait()
