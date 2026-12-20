import socket,subprocess as sp,re
with socket.socket(type=socket.SOCK_DGRAM) as s:
 s.bind(('127.0.0.1',0));s.settimeout(4)
 p=sp.Popen(['./multi',str(s.getsockname()[1])],stdout=sp.PIPE,text=True)
 ids=set()
 while len(ids)<4:
  raw,addr=s.recvfrom(16384)
  h={k.lower():v.strip() for k,v in (l.split(':',1) for l in raw.decode().split('\r\n')[1:] if ':' in l)}
  ext=re.search('sip:(20[1-4])@',h['to'])[1]
  ids.add(ext)
  msg=['SIP/2.0 200 OK']+[k+': '+h[k.lower()] for k in ['Via','From','Call-ID','CSeq']]+['To: '+h['to']+';tag=test','Contact: '+h['contact']+';expires=180','Content-Length: 0','','']
  s.sendto('\r\n'.join(msg).encode(),addr)
 out=p.communicate(timeout=8)[0]
 print(out[-250:]);assert p.returncode==0 and '[200,-1,200,200]' in out
 print('4 registrations, switch and removal passed')
