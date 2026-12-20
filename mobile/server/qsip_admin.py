"""Local Issabel administrator tool. Generates files only, never touches live configuration."""
import os, ipaddress, argparse, datetime as dt, base64, json, re
from pathlib import Path
from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization as ser
from cryptography.hazmat.primitives.asymmetric import ec,rsa
from cryptography.x509.oid import NameOID, ExtendedKeyUsageOID as EKU
os.umask(0o077)
def save(path,data):
    with open(path,'xb') as f:f.write(data)
def private(key):
    return key.private_bytes(ser.Encoding.PEM,ser.PrivateFormat.PKCS8,ser.NoEncryption())
def cert(name,key,signer,ca=None,host=None,days=30):
    now=dt.datetime.utcnow()
    sub=x509.Name([x509.NameAttribute(NameOID.COMMON_NAME,name)])
    b=x509.CertificateBuilder().subject_name(sub).issuer_name(ca.subject if ca else sub).public_key(key).serial_number(x509.random_serial_number()).not_valid_before(now-dt.timedelta(minutes=5)).not_valid_after(now+dt.timedelta(days=days))
    b=b.add_extension(x509.BasicConstraints(ca is None,0 if ca is None else None),True)
    b=b.add_extension(x509.KeyUsage(True,False,bool(host),False,False,ca is None,ca is None,False,False),True)
    if ca:
        b=b.add_extension(x509.ExtendedKeyUsage([EKU.SERVER_AUTH if host else EKU.CLIENT_AUTH]),False)
    if host:
        try: san=x509.IPAddress(ipaddress.ip_address(host))
        except ValueError: san=x509.DNSName(host)
        b=b.add_extension(x509.SubjectAlternativeName([san]),False)
    return b.sign(signer,hashes.SHA256())
def init(host,port):
    if not re.fullmatch(r'[A-Za-z0-9.-]{1,240}',host) or not 1<=port<=65535:raise ValueError('host/port')
    Path('authority').mkdir(mode=0o700)
    Path('pbx').mkdir(mode=0o700)
    Path('authority/active').mkdir(mode=0o700)
    for role in ('server','device'):
        key=ec.generate_private_key(ec.SECP256R1())
        root=cert('Qsip '+role+' root',key.public_key(),key,days=1825)
        if role=='server':save('authority/'+role+'.key',private(key))
        save('authority/'+role+'.pem',root.public_bytes(ser.Encoding.PEM))
        if role=='server':
            sk=rsa.generate_private_key(public_exponent=65537,key_size=3072)
            save('pbx/tls.key',private(sk))
            save('pbx/tls.pem',cert('Qsip PBX',sk.public_key(),key,root,host,365).public_bytes(ser.Encoding.PEM))
        else:save('pbx/approved-ca.pem',root.public_bytes(ser.Encoding.PEM))
    save('authority/server.json',json.dumps(dict(host=host,port=port)).encode())
    save('pbx/transport.sample',f"""[qsip-secure]
type=transport
protocol=tls
bind=0.0.0.0:{port}
cert_file=/etc/asterisk/qsip/tls.pem
priv_key_file=/etc/asterisk/qsip/tls.key
ca_list_file=/etc/asterisk/qsip/approved-ca.pem
verify_client=yes
require_client_cert=yes
verify_server=yes
method=tlsv1_2

; Apply to each mobile endpoint through Issabel persistent configuration.
; transport=qsip-secure
; media_encryption=sdes
; media_encryption_optimistic=no
; direct_media=no
; rewrite_contact=yes
; rtp_symmetric=yes
; force_rport=yes
; Keep unique SIP digest credentials for every extension.
""".encode())
def issue(request,ext,expected):
    if not re.fullmatch('[0-9]{1,32}',ext):raise ValueError('extension')
    req=json.loads(Path(request).read_text())
    pub=base64.b64decode(req['public'],validate=True)
    key=ser.load_der_public_key(pub)
    if not isinstance(key,ec.EllipticCurvePublicKey) or key.curve.name!='secp256r1':raise ValueError('device key')
    key.verify(base64.b64decode(req['signature'],validate=True),pub,ec.ECDSA(hashes.SHA256()))
    import hashlib
    fp=hashlib.sha256(pub).hexdigest()
    if expected.lower().replace(':','')!=fp:raise ValueError('Confirm the full fingerprint shown on the phone')
    signer=ec.generate_private_key(ec.SECP256R1())
    ca=cert('Qsip enrollment '+fp[:16],signer.public_key(),signer,days=35)
    leaf=cert('qsip-'+ext,key,signer,ca)
    profile=json.loads(Path('authority/server.json').read_text())
    profile.update(ext=ext,ca=Path('authority/server.pem').read_text(),cert=leaf.public_bytes(ser.Encoding.PEM).decode())
    target='qsip-'+ext+'-'+fp[:12]+'-'+format(leaf.serial_number,'x')+'.json'
    save(target,json.dumps(profile).encode())
    trust=Path('authority/active')/(fp+'.pem')
    trust.write_bytes(ca.public_bytes(ser.Encoding.PEM))
    refresh()
    print('profile',target,'SHA-256',hashlib.sha256(Path(target).read_bytes()).hexdigest())
def refresh():
    data=Path('authority/device.pem').read_bytes()
    for path in sorted(Path('authority/active').glob('*.pem')):data+=path.read_bytes()
    tmp=Path('pbx/approved-ca.tmp');tmp.write_bytes(data);tmp.replace('pbx/approved-ca.pem')
def revoke(fp):
    fp=fp.lower().replace(':','')
    if not re.fullmatch('[0-9a-f]{64}',fp):raise ValueError('full fingerprint required')
    (Path('authority/active')/(fp+'.pem')).unlink()
    refresh()
    print('Trust bundle updated locally. Deploy it and restart the protected transport to close old connections.')
if __name__=='__main__':
    p=argparse.ArgumentParser()
    cmd=p.add_subparsers(dest='cmd')
    q=cmd.add_parser('init');q.add_argument('host');q.add_argument('--port',type=int,default=5062)
    q=cmd.add_parser('issue');q.add_argument('request');q.add_argument('extension');q.add_argument('fingerprint')
    q=cmd.add_parser('revoke');q.add_argument('fingerprint')
    a=p.parse_args()
    if a.cmd=='init':init(a.host,a.port)
    elif a.cmd=='issue':issue(a.request,a.extension,a.fingerprint)
    elif a.cmd=='revoke':revoke(a.fingerprint)
    else:p.print_help()
