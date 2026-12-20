"""Offline design exercise. Does not provision a phone or handle SIP secrets."""
import hashlib
import secrets
import threading
import time
from urllib.parse import urlsplit, parse_qs

class Invitation:
    def __init__(self, extension, now=time.monotonic):
        if extension not in ('201','202'):
            raise ValueError('LAN extensions only')
        self.extension=extension
        self.now=now
        self.lock=threading.Lock()
        self.expires=0
        self.digest=None
        self.pending=None

    def issue(self):
        token=secrets.token_urlsafe(32)
        with self.lock:
            self.digest=hashlib.sha256(token.encode()).digest()
            self.expires=self.now()+90
            self.pending=None
        # Reserved, non-routable example origin. No credential in the query.
        return 'https://pair.example.invalid/qsip/v1#invite='+token

    def claim(self,uri,device_key_id):
        u=urlsplit(uri)
        if (u.scheme,u.netloc,u.path,u.query)!=('https','pair.example.invalid','/qsip/v1',''):
            return False
        try:
            params=parse_qs(u.fragment,strict_parsing=True,max_num_fields=1)
            raw=params['invite'][0]
        except (ValueError,KeyError,IndexError):
            return False
        if not device_key_id or len(raw)!=43:
            return False
        with self.lock:
            if self.now()>=self.expires or self.digest is None:
                return False
            if not secrets.compare_digest(self.digest,hashlib.sha256(raw.encode()).digest()):
                return False
            self.digest=None
            self.pending=device_key_id
            return True

    def approve(self,verified_key_id):
        # A real gateway must verify proof of possession before this step.
        with self.lock:
            if not self.pending or self.now()>=self.expires or self.pending!=verified_key_id:
                return None
            self.pending=None
            return self.extension

    def revoke(self):
        with self.lock:
            self.digest=self.pending=None

if __name__=='__main__':
    from reportlab.graphics.barcode.qr import QrCodeWidget
    from reportlab.graphics.shapes import Drawing
    from reportlab.graphics import renderSVG
    ticket=Invitation('201')
    address=ticket.issue()
    widget=QrCodeWidget(address,barWidth=320,barHeight=320,barLevel='M')
    drawing=Drawing(320,320)
    drawing.add(widget)
    renderSVG.drawToFile(drawing,'example.qr.svg')
    assert ticket.claim(address,'demo-key')
    assert ticket.approve('demo-key')=='201'
    print('Demo QR rendered and consumed locally. No live server or account.')
