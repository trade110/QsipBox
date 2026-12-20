from pathlib import Path
from xml.etree import ElementTree as ET
import re
root=Path(__file__).resolve().parents[1]/'android'
html=(root/'assets/index.html').read_text()
about=html.split('<section id="about"')[1].split('</section>')[0]
assert about.count('ساخته شده برای انحصار شکنی در جهان')==1
phone='+989122272694'
assert re.search(r'<bdi dir="ltr"[^>]*>'+re.escape(phone)+'</bdi>',about)
assert "SIP.device('contactNumber')" in about
java=(root/'src/main/java/ir/voice/Phone.java').read_text()
action=java.split('if(op.equals("contactNumber")){')[1].split('return;')[0]
assert 'Intent.ACTION_DIAL' in action and '"tel","'+phone+'"' in action
manifest=ET.parse(root/'AndroidManifest.xml').getroot()
assert manifest.attrib['{http://schemas.android.com/apk/res/android}versionName'] in about
assert 'android.permission.CALL_PHONE' not in (root/'AndroidManifest.xml').read_text()
print('About number, LTR, dial intent, manifest OK')
