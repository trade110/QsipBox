# Qsip 0.9.0 • Android ARM64

در «دربارهٔ Qsip» با لمس شمارهٔ تماس، شماره‌گیر سیستم باز می‌شود. آغاز تماس با کاربر است. این بسته سورس است و روی گوشی آزمایش نشده است.
نسخه آزمایشی با شناسه ir.qsip.mobile5.plus برای نصب در کنار نسخه قبلی. رابط محلی WebView و هسته PJSIP است. از WebView به‌روز استفاده کنید. برای آزمایش به حساب داخلی غیرمدیریتی نیاز دارید. فوروارد پنل وب به لپ‌تاپ به تنهایی مسیر سیگنال و صدای گوشی را تأمین نمی‌کند.

## تنظیمات نسخهٔ ۰٫۵

راهنمای فعال‌سازی گواهی در server/README-fa.md است. بدون تنظیم سمت سرور و بستن راه‌های دسترسی جایگزین، محدودسازی گوشی اجرا نمی‌شود. هویت دستگاه وابسته به کلید نرم‌افزاری نصب است. این نسخه خودکار تنظیمات سرور شما را تغییر نمی‌دهد. فقط در محیط آزمایشی استفاده شود. اتصال عادی TLS و SRTP به‌طور پیش‌فرض فعال است. ورود با UDP یا TCP بدون رمزگذاری تا انتخاب صریح حالت قدیمی غیرفعال است. پس از نصب پروفایل معتبر روی گوشی، از مسیر قدیمی نمی‌توان استفاده کرد.

بخش تماس، مزاحم نشوید، تطبیق دقیق یا انتهای شماره، پیش‌شمارهٔ خروجی، صندوق صوتی و هدایت ۳۰۲ را ارائه می‌دهد. پذیرش هدایت به سرور بستگی دارد. نام نمایشی برای رابط محلی است. کلیدهای PRACK، تایمر و تنظیمات مرتبط با کدک با اتصال مجدد اعمال می‌شوند. تنظیمات صوتی مشترک‌اند و قابلیت مؤثر به کدک و سخت‌افزار بستگی دارد. ضبط خودکار تنها در نشست جاری و با رضایت قبلی طرف‌ها برای تماس تکی در نظر گرفته شده است. نگهداری فایل‌ها پیش‌فرض بدون حذف است. انتخاب مدت نگهداری با تأیید کاربر ضبط‌های قدیمی داخل برنامه را پاک می‌کند. اعلان محلی فقط تا زمان اجرای موتور تماس عمل می‌کند. پاسخ خودکار، اینترکام، IMS کامل، ویدئو و بیدار کردن برنامه با Push پیاده نشده‌اند.

From this directory run make PJ=/absolute/path/to/pjproject-2.17 device and python tests/device.py with cryptography installed. The device test exercises the native client on Linux with a local Python TLS peer. It does not test Android Keystore, an actual Asterisk host or physical handsets.

## سابقه و تنظیمات اتصال
نسخهٔ جدید جداگانه نصب می‌شود. داده‌های خصوصی نسخه‌های قبلی از جمله ضبط‌ها منتقل نمی‌شوند. پیش از حذف نسخهٔ قدیمی، فایل‌های لازم را خروجی بگیرید.

پس از فعال‌سازی اختیاری حالت قدیمی در امنیت، در تنظیمات «تنظیم مانند PortSIP • UDP» را برای حساب‌های UDP انتخاب کنید. سرور به قالب 201@pbx.example.com یا 201@pbx.example.com:5070 پذیرفته می‌شود. فیلدهای شماره، دامنه و پورت جدا می‌شوند. پورت ۵۰۶۰ پیش‌فرض UDP است. شماره پورت واقعی را از تنظیمات سرویس‌دهنده بگیرید. شروع محدودهٔ محلی RTP برابر ۱۰۰۰۰ و زمان ثبت ۳۰۰ ثانیه است. RTP با SIP متفاوت است. در اینترنت از TLS همراه SRTP با تنظیمات سازگار یا VPN استفاده کنید. UDP ساده رمزگذاری ندارد. با خطای ۴۰۳، نام احراز هویت و مجوز حساب را بررسی کنید. در صورت عدم پاسخ از سرور، نوع ارتباط، پورت و مسیر دسترسی گوشی را بررسی کنید. هیچ رمز یا نشانی سروری در برنامه تعبیه نشده است.

در بخش تماس‌ها، ورود از گوشی فقط بعد از تأیید شما و اعطای مجوز اندروید انجام می‌شود. همهٔ ردیف‌های ارائه‌شده توسط سیستم شامل شماره، نوع، تاریخ، مدت و نام ذخیره‌شده در صورت وجود وارد پایگاه دادهٔ خصوصی برنامه می‌شوند. محدودیت ۲۰۰ ردیف حذف شده است. جست‌وجو و صفحه‌بندی ۶۰تایی فعال است. گزارش تماس‌های حذف‌شده یا متعلق به برنامه‌ای که آن‌ها را فقط در حافظهٔ خصوصی‌اش ذخیره می‌کند، قابل دسترس نیست. سوابق درون برنامه جداگانه رمزگذاری نمی‌شوند و با حذف برنامه از بین می‌روند.

اگر اندروید دسترسی را نداد، از فایل XML گزارش تماس با ریشهٔ calls استفاده کنید. فیلد date برحسب میلی‌ثانیه از مبدأ یونیکس، duration به ثانیه و type مطابق CallLog اندروید است. نمونه
```xml
<calls count="1"><call number="201" date="1780000000000" type="1" duration="42" contact_name="نمونه" /></calls>
```
کلید حذف تکرار ترکیب زمان، شماره، مدت، نوع و منبع است. حذف سابقه در برنامه فقط نسخهٔ محلی را پاک می‌کند. هنگام تماس فعال، دو نشانگر سطح لحظه‌ای میکروفون و بلندگو را از پل صوتی PJSIP می‌گیرند. تنظیم شدت از صفر تا دویست درصد در برنامه ذخیره می‌شود و روی صدای سیستم‌عامل اثر ندارد.

محدودهٔ آزمون شامل هستهٔ لینوکس، سیگنال مصنوعی، سرور محلی آزمایشی و رابط شبیه‌سازی‌شده است. رجیستر با پاسخ واقعی Digest در تست محلی بررسی شده است. مجوز گزارش تماس، خواندن XML با API اندروید، نصب روی گوشی، صدای سخت‌افزاری و سرور مشتری آزمایش نشده‌اند.

## کار با نسخهٔ جدید
در تنظیمات، چهار جایگاه مستقل وجود دارد. هر بار یک جایگاه را انتخاب و مشخصات داخلی را وارد کنید. نقطهٔ سبز نتیجهٔ ثبت آن داخلی را نشان می‌دهد. در صفحهٔ شماره‌گیر روی خط موردنظر بزنید تا تماس از همان خط انجام شود. انتخاب کدک در هستهٔ مشترک اعمال می‌شود. خط خروجی را پیش از تماس انتخاب کنید. برای حساب‌های بدون TLS پس از اجرای مجدد برنامه تأیید شبکهٔ خصوصی لازم است.

برای وارد کردن مخاطب، از بخش مخاطبین شماره را از برنامهٔ مخاطبین اندروید انتخاب و ذخیره کنید. سابقهٔ برنامه نوبت‌های تماس را با شماره، جهت، داخلی و مدت نگه می‌دارد. تماس‌های هم‌زمان ممکن است به‌صورت یک نوبت ثبت شوند و تماس‌های بسیار کوتاه ممکن است ثبت نشوند. 

با رضایت همه طرف‌ها، حین یک تماس فعال روی ضبط بزنید. نگه داشتن تماس، قطع تماس یا توقف دستی ضبط را تمام می‌کند. ضبط مختص تماس Qsip است. حتماً فایل را پس از تماس بازبینی کنید. بخش ضبط‌ها امکان پخش، حذف و ذخیرهٔ کپی با انتخابگر فایل سیستم دارد. WAV بدون رمزگذاری در فضای خصوصی اپ ذخیره می‌شود. قبل از حذف اپ از فایل‌های لازم کپی بگیرید. نسخهٔ خروجی با حذف ضبط داخل اپ پاک نمی‌شود. برای تست از اطلاعات غیرحساس استفاده کنید.

Additional tests from project root: make PJ=/absolute/path/to/pjproject-2.17 multi && python tests/multi.py. Test source substitutes a local audio fixture for the microphone. The WebView bridge is simulated in UI tests. The system picker, storage and physical microphone need device testing.

در تنظیمات دامنه یا IPv4 بدون پورت، پورت SIP واقعی، داخلی و رمز را وارد کنید. شناسه احراز هویت اختیاری است. گزینه TLS نیازمند گواهی معتبر و SRTP از نوع SDES است. UDP و TCP بدون رمزنگاری فقط برای شبکه خصوصی یا VPN هستند. برای استفاده در اینترنت عمومی پورت جدید باز نکنید. نام حساب به همراه رمز تنها با انتخاب کاربر با Android Keystore و AES-GCM نگهداری می‌شود. مخاطبین و سابقه محلی در فضای برنامه هستند و جداگانه رمزگذاری نمی‌شوند. هنگام افزودن خط دوم هر دو نفر ممکن است صدای شما را بشنوند.

در حالت پیش‌زمینه تست کنید. اعلان پس‌زمینه، محدودیت سخت‌افزاری گوشی و پنل سرور پیاده نشده‌اند. روی ایزابل واقعی و گوشی فیزیکی آزمایش نشده است. تست ثبت از پاسخ‌های مصنوعی SIP استفاده می‌کند.  تست رابط از شبیه‌ساز رابط جاوااسکریپت استفاده می‌کند.

Run make PJ=/absolute/path/to/pjproject-2.17 register then python tests/register.py. From android run CHROME=/path/to/chrome python ../tests/ui.py with Playwright. Do not use the debug signing setup for release.
## Rebuild

Original app sources are provided under GPL-2.0-or-later. See COPYING and individual dependency licenses inside vendor-src. Review third-party licensing, security updates and signing before distribution. CA data from https://curl.se/ca/cacert.pem (Mozilla CA store). Do not ship the lab signing key. The APK is signed with a disposable local test key.

Linux host test uses PJPROJECT 2.17, OpenSSL and libopus development packages. Extract vendor-src/new.tgz into a clean directory. Run ./configure --disable-video --disable-sound followed by make dep and make -j4 lib. Verify Opus and SSL detection. From this project run make PJ=/absolute/path/to/pjproject-2.17 test. Needs python3, openssl CLI and loopback port 5061 free.

Android Linux build uses a clean absolute WORK directory. Extract NDK r27c, build tools 35, platform 35 and JDK 21.0.2 as android-ndk-r27c, android-15, android-35 and jdk-21.0.2 directly under WORK. Install Perl, make and zip. From project root run

```sh
export WORK="$(mktemp -d)"
# Place toolchains described above in WORK before continuing.
cp vendor-src/new.tgz "$WORK/"
tar xzf vendor-src/openssl.tgz -C "$WORK"
mkdir "$WORK/oa"
tar xzf vendor-src/opus.tar.gz -C "$WORK/oa" --strip-components=1
cd android
bash native.sh
bash package.sh
```

For later edits use bash rebuild.sh under android with the same WORK. The key is local and disposable. Reinstalling a build signed with another key requires removing the previous lab app.


[راهنمای اتصال به باکس](../DIRECT-0.8.fa.md)
