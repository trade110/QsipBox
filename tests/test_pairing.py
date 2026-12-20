from concurrent.futures import ThreadPoolExecutor
from examples.pairing_demo import Invitation
clock=[0]
t=Invitation('201',lambda:clock[0])
uri=t.issue()
assert 'password' not in uri and '201@' not in uri
assert not t.claim(uri.replace('https:', 'http:'),'phone')
assert not t.claim(uri.replace('invalid','com'),'phone')
assert not t.claim(uri+'&invite=abc','phone')
assert not t.claim(uri+'a','phone')
with ThreadPoolExecutor(8) as pool:
    assert sum(pool.map(lambda _:t.claim(uri,'phone'),range(30)))==1
assert not t.approve('other')
assert t.approve('phone')=='201'
assert not t.approve('phone')
uri=t.issue()
clock[0]=90
assert not t.claim(uri,'phone')
uri=t.issue()
assert t.claim(uri,'phone')
clock[0]+=90
assert not t.approve('phone')
uri=t.issue()
t.revoke()
assert not t.claim(uri,'phone')
print('PASS: one claim under contention, binding, replay, expiry, revoke, URL checks')
