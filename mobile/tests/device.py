import os, ssl,socket,hashlib,json,base64,tempfile,sys,subprocess as sp
from pathlib import Path
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.hazmat.primitives import serialization as ser, hashes
root=Path.cwd()
sys.path.insert(0,str(root/'server'))
import qsip_admin as admin
with tempfile.TemporaryDirectory() as temp:
 os.chdir(temp)
 admin.init('127.0.0.1',5062)
 key=ec.generate_private_key(ec.SECP256R1())
 pub=key.public_key().public_bytes(ser.Encoding.DER,ser.PublicFormat.SubjectPublicKeyInfo)
 B=lambda x:base64.b64encode(x).decode()
 Path('phone.json').write_text(json.dumps({'public':B(pub),'signature':B(key.sign(pub,ec.ECDSA(hashes.SHA256())))}))
 try:admin.issue('phone.json','201','wrong')
 except ValueError:print('wrong fingerprint refused')
 else:raise AssertionError()
 admin.issue('phone.json','201',hashlib.sha256(pub).hexdigest())
 profile=json.loads(next(Path().glob('qsip-201-*.json')).read_text())
 Path('client.pem').write_text(profile['cert'])
 Path('client.key').write_bytes(admin.private(key))
 ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
 ctx.load_cert_chain('pbx/tls.pem','pbx/tls.key')
 ctx.load_verify_locations('pbx/approved-ca.pem')
 ctx.verify_mode=ssl.CERT_REQUIRED
 for approved in (1,0,2):
  if approved==2:
   admin.revoke(hashlib.sha256(pub).hexdigest())
   ctx=ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
   ctx.load_cert_chain('pbx/tls.pem','pbx/tls.key')
   ctx.load_verify_locations('pbx/approved-ca.pem')
   ctx.verify_mode=ssl.CERT_REQUIRED
  with socket.socket() as s:
   s.bind(('127.0.0.1',0));s.listen(2);s.settimeout(5)
   p=sp.Popen([root/'device',str(s.getsockname()[1]),str(approved)],stdout=sp.PIPE,text=True)
   try:
    c=s.accept()[0];c.settimeout(3)
    with ctx.wrap_socket(c,server_side=True) as t:
     assert approved==1 and t.getpeercert()
     raw=t.recv(8192).decode();assert raw.startswith('REGISTER ')
     h={k.lower():v.strip() for k,v in (l.split(':',1) for l in raw.split('\r\n')[1:] if ':' in l)}
     msg=['SIP/2.0 200 OK']+[k+': '+h[k.lower()] for k in ['Via','From','Call-ID','CSeq']]+['To: '+h['to']+';tag=lab','Contact: '+h['contact']+';expires=180','Content-Length: 0','','']
     t.sendall('\r\n'.join(msg).encode())
     output=p.communicate(timeout=6)[0]
     assert p.returncode==0 and '[200,' in output,output
     print('PASS mTLS device registration and rejection of host change / UDP downgrade')
   except ssl.SSLError as e:
    output=p.communicate(timeout=5)[0]
    assert approved!=1 and 'CERTIFICATE' in str(e) and '[200,' not in output,(output,e)
    print('PASS revoked device rejected' if approved==2 else 'PASS client without device certificate rejected')
   finally:
    if p.poll() is None:p.kill()
