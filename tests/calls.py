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
  launch('operator','peer 555001 - 31000');launch('box','box')
  launch('bad','peer 201 wrong-password 36000')
  wait('bad',lambda v:v[0]==403);assert act('box')[3]==0
  print('invalid secret refused',flush=True)
  launch('201','peer 201 test-extension-A 32000');launch('202','peer 202 test-extension-B 33000')
  print(wait('box',lambda v:v[1]==200 and v[3]==v[4]==1),flush=True)
  flow('201','202','202')
  flow('operator','555001','201')
  flow('201','02155555555','operator')
  act('202','200');wait('box',lambda v:v[5]==1);act('box','answer');wait('box',lambda v:v[5]==3);act('box','end');wait('202',lambda v:not v[1]);print('handset answered and ended')
  act('box','201');wait('201',lambda v:v[1]==3);act('201','answer');wait('box',lambda v:v[5]==3);act('201','end');wait('box',lambda v:not v[5]);print('handset outgoing passed')
 finally:
  for p in ps.values():
   if p.poll() is None:p.kill()
   p.wait()
 os.environ['BLOCK_OUT']='1'
 for local in [False,True]:
  ps.clear()
  try:
   if local:os.environ['LOCAL_ONLY']='1'
   else:launch('operator','peer 555001 - 31000')
   launch('box','box');launch('201','peer 201 test-extension-A 32000');launch('202','peer 202 test-extension-B 33000')
   wait('box',lambda v:v[1]==(0 if local else 200) and v[3] and v[4])
   act('201','02155555555');time.sleep(.5)
   assert not act('201')[1] and not act('box')[5]
   if not local:assert not act('operator')[1]
   print('external denied, local only =',local)
   if local:flow('201','202','202')
   ps['box'].communicate('quit\n',timeout=6)
   assert ps['box'].returncode==0
  finally:
   for p in ps.values():
    if p.poll() is None:p.kill()
    p.wait()
 ps.clear()
 del os.environ['LOCAL_ONLY'],os.environ['BLOCK_OUT']
 os.environ['MULTI']='1'
 try:
  for i in range(1,4):launch('op'+str(i),'peer 55500%d - %d'%(i,30000+i*1000))
  launch('box','box')
  launch('201','peer 201 test-extension-A 35000');launch('202','peer 202 test-extension-B 36000')
  wait('box',lambda v:v[11]==[200]*5 and v[3] and v[4])
  print('five registered')
  flow('op2','555002','202')
  flow('201','9202155555555','op2')
  act('op1','555004');wait('box',lambda v:v[5]==1 and v[10]==3);act('box','end');wait('op1',lambda v:not v[1]);time.sleep(.2)
  print('shared registrar DID route OK')
  for i in (1,2,3):
   act('op'+str(i),'55500'+str(i))
   peer=str(200+i) if i<3 else 'box'
   wait(peer,lambda v:v[5]==1 if peer=='box' else v[1]==3)
   act(peer,'answer');wait('op'+str(i),lambda v:v[1]==5)
  assert act('box')[12]==[1,1,1,0,0]
  act('op2','end');wait('box',lambda v:v[12]==[1,0,1,0,0])
  act('op1','end');act('op3','end');wait('box',lambda v:not any(v[12]))
  print('three concurrent SIP sessions, independent hangup OK')
  act('box','9202155555555');wait('op2',lambda v:v[1]==3);act('op2','answer');wait('box',lambda v:v[5]==3)
  print('handset line 2 OK')
 finally:
  for p in ps.values():
   if p.poll() is None:p.kill()
   p.wait()
