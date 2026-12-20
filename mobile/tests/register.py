import subprocess as sp,tempfile,os,socket,ssl,re,pathlib,json
reg=str(pathlib.Path('register').resolve())
with tempfile.TemporaryDirectory() as t:
 os.chdir(t)
 sp.run('openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=127.0.0.1 -addext subjectAltName=IP:127.0.0.1 -keyout key.pem -out cert.pem'.split(),check=True,stderr=sp.DEVNULL)
 ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER);ctx.load_cert_chain('cert.pem','key.pem')
 for mode in (0,1,2):
  for result in (200,403):
   with socket.socket(type=socket.SOCK_DGRAM if mode==1 else socket.SOCK_STREAM) as s:
    s.settimeout(5);s.bind(('127.0.0.1',0))
    if mode!=1:s.listen(1)
    port=s.getsockname()[1]
    p=sp.Popen([reg,str(port),str(mode)],stdout=sp.PIPE,text=True)
    if mode!=1:
     c=s.accept()[0];c.settimeout(4)
     if mode==0:c=ctx.wrap_socket(c,server_side=True)
    for stage in (401,result):
     if mode==1: raw,addr=s.recvfrom(8192)
     else:
      raw=b''
      while b'\r\n\r\n' not in raw:
       piece=c.recv(8192);assert piece;raw+=piece
     lines=raw.decode().split('\r\n')
     assert lines[0].startswith('REGISTER ')
     h={k.lower():v.strip() for k,v in (l.split(':',1) for l in lines[1:] if ':' in l)}
     if stage==401:extra='WWW-Authenticate: Digest realm="local", nonce="lab-test", algorithm=MD5, qop="auth"'
     else:
      assert 'username="test-auth"' in h['authorization']
      import hashlib
      digest=lambda x:hashlib.md5(x.encode()).hexdigest()
      d=dict((k,v.strip('"')) for k,v in re.findall(r'(\w+)=("[^"]*"|[^, ]+)',h['authorization']))
      assert d['uri']==lines[0].split()[1]
      assert d['qop']=='auth'
      expected=digest(':'.join([digest('test-auth:local:local-only'),'lab-test',d['nc'],d['cnonce'],'auth',digest('REGISTER:'+d['uri'])]))
      assert expected==d['response']
      extra='Contact: '+h['contact']+';expires=180'
     msg=['SIP/2.0 '+str(stage)+' Test']+[k+': '+h[k.lower()] for k in ['Via','From','Call-ID','CSeq']]+['To: '+h['to']+';tag=lab',extra,'Content-Length: 0','','']
     payload='\r\n'.join(msg).encode()
     if mode==1:s.sendto(payload,addr)
     else:c.sendall(payload)
    data=p.communicate(timeout=6)[0]
    assert json.loads(data.strip().splitlines()[-1])[0]==result,data
    if mode!=1:c.close()
    print(['TLS','UDP','TCP'][mode],port,result,'PASS')
