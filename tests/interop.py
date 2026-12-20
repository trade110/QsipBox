"""Exercise both real C cores on loopback. Null audio, no provider or handset."""
import json, os, subprocess, time, signal
signal.alarm(30)
procs=[]
def start(name):
    p=subprocess.Popen(['./'+name],env=dict(os.environ,LOCAL_ONLY='1'),stdin=subprocess.PIPE,stdout=subprocess.PIPE,text=True)
    procs.append(p)
    for line in p.stdout:
        if line.strip()=='READY': return p
    raise RuntimeError(name)
def ask(p,command):
    print(command,file=p.stdin,flush=True)
    for line in p.stdout:
        if line.startswith('['): return json.loads(line)
        if line.startswith('rc '):
            assert line.strip()=='rc 0', (command,line)
            return
    raise RuntimeError(command)
def wait(p,predicate):
    for _ in range(100):
        data=ask(p,'status')
        if predicate(data):return data
        time.sleep(.04)
    raise AssertionError(data)
try:
    box=start('box')
    phone=start('qsip-client')
    wait(phone,lambda v:v[0]==200)
    plan='PLAN' in os.environ
    wait(box,lambda v:v[13]&4 if plan else v[3]==1)
    print('Qsip registered using UDP Digest')
    for outgoing in (True,False):
        if outgoing:
            ask(phone,'call')
            wait(box,lambda v:v[5]==1)
            ask(box,'answer')
        else:
            ask(box,'12345678' if plan else '201')
            wait(phone,lambda v:v[3]==1)
            ask(phone,'answer')
        codec=wait(phone,lambda v:v[4] and v[10])[10]
        wait(box,lambda v:v[5]==3)
        print('phone -> box' if outgoing else 'box -> phone',codec,'confirmed')
        ask(phone if outgoing else box,'end')
        wait(box,lambda v:v[5]==0)
        wait(phone,lambda v:v[2]==0)
        time.sleep(.25)
finally:
    for p in reversed(procs):
        if p.poll() is None:p.kill()
        p.wait()
