import subprocess as sp, tempfile, wave, math, array, os, pathlib
probe=str(pathlib.Path('probe').resolve())
with tempfile.TemporaryDirectory() as work:
 os.chdir(work)
 sp.run('openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=127.0.0.1 -addext subjectAltName=IP:127.0.0.1 -keyout key.pem -out cert.pem'.split(),check=True,stderr=sp.DEVNULL)
 with wave.open('in.wav','wb') as w:
    w.setparams((1,2,16000,0,'NONE',''))
    w.writeframes(array.array('h',[int(11000*math.sin(i*math.pi/16)) for i in range(16000)]).tobytes())
 with wave.open('mic.wav','wb') as w:
    w.setparams((1,2,16000,0,'NONE',''))
    w.writeframes(array.array('h',[int(7000*math.sin(i*math.pi/10)) for i in range(16000)]).tobytes())
 for a,b,codec in [(0,0,'opus'),(3,0,'PCMA'),(4,0,'PCMU'),(6,0,'G722'),(1,5,'opus'),(2,2,'PCMA'),(7,0,'iLBC'),(8,0,'GSM'),(9,0,'speex')]:
    with sp.Popen([probe,'1',str(a)],stdout=sp.PIPE,text=True) as server:
     try:
        for line in server.stdout:
            if 'READY' in line: break
        else: raise RuntimeError('no listener')
        client=sp.run([probe,'0',str(b)],capture_output=True,text=True,timeout=10)
        output=server.communicate(timeout=10)[0]
        assert server.returncode==client.returncode==0,(client,output)
        for s in [client.stdout,output]:assert '• '+codec.lower() in s.lower(),s
        with wave.open('out.wav') as w:
            v=array.array('h',w.readframes(w.getnframes()))
            rate=w.getframerate()
            power=abs(sum(x*complex(math.cos(i*1000*math.pi/rate),math.sin(i*1000*math.pi/rate)) for i,x in enumerate(v)))/len(v)
            assert power>200,power
            local=abs(sum(x*complex(math.cos(i*1600*math.pi/rate),math.sin(i*1600*math.pi/rate)) for i,x in enumerate(v)))/len(v)
            assert local>200,local
            print(a,b,codec,'TLS + SRTP | WAV remote 500Hz, local 800Hz amplitudes',round(power),round(local),flush=True)
        os.remove('out.wav')
     finally:
        if server.poll() is None:server.kill()
 sp.run('openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=other -keyout other.key -out other.pem'.split(),check=True,stderr=sp.DEVNULL)
 for kind in ['codec mismatch','untrusted TLS']:
    with sp.Popen([probe,'1','3'],stdout=sp.PIPE,text=True) as server:
     try:
        for line in server.stdout:
            if 'READY' in line:break
        else: raise RuntimeError('no listener')
        env=dict(os.environ,NEGATIVE='1')
        if kind=='untrusted TLS': env['BAD_CA']='1'
        c=sp.run([probe,'0','4' if kind=='codec mismatch' else '3'],env=env,capture_output=True,text=True,timeout=10)
        assert c.returncode==9 and 'CONFIRMED' not in c.stdout,(c,kind)
        print(kind,'no active stream')
     finally:
        if server.poll() is None: server.kill()
