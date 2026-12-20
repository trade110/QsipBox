# Qsip Box Plus 0.5.0 and Qsip Plus 0.8.0

This is the Android test build published with the matching GitHub update feed. Use the included version notes in preference to older guides.

## راه‌اندازی بدون ترانک

۱. گوشی‌ها را به یک وای‌فای خصوصی با امکان ارتباط مستقیم دستگاه‌ها وصل کنید. باکس را فقط روی میزبان به‌عنوان مرکز روشن کنید. وی‌پی‌ان و جداسازی کلاینت‌های وای‌فای ممکن است مانع اتصال شوند.

۲. در «راه‌اندازی» و «مدیریت داخلی‌ها» ردیف ستاره‌دار برای میزبان است. حداکثر هشت مهمان اضافه کنید. شماره‌ها بین یک تا هشت رقم، یکتا و بدون صفر اول هستند. برای ماندن تنظیمات پس از خروج، ذخیرهٔ رمزگذاری‌شده را قبل از روشن کردن فعال کنید. گزینهٔ «فقط داخلی، بدون خط شهری» با وای‌فای و بدون خط اپراتور مرکز را روشن می‌کند. برای تغییر شماره‌ها ابتدا مرکز را متوقف کنید. پس از تغییر، کد جدید را به کاربر مربوط بدهید. حذف یا تعویض رمز با روشن کردن دوبارهٔ مرکز اعمال می‌شود.

۳. روی صفحهٔ خانه کنار هر مهمان QR را بزنید. برای تماس صوتی از زبانهٔ Qsip Plus روی میزبان و اسکن QR در صفحهٔ حساب‌های SIP روی موبایل مهمان استفاده کنید. حساب خالی انتخاب کنید. آدرس و شماره را بررسی کنید و در صورت پذیرش ارتباط بدون رمزنگاری فقط در شبکهٔ مورد اعتماد، گزینهٔ مربوط را تیک بزنید و اتصال را انتخاب کنید. در صورت بسته شدن کامل برنامه ممکن است لازم باشد دوباره متصل شوید. برای پیام و تصویر در گوشی مهمان از گفت‌وگوی Box و کد جداگانهٔ Box استفاده کنید. برای ویدئو برنامه باز باشد.

۴. QRها رمز دارند و یک‌بارمصرف نیستند. با بستن صفحهٔ QR اعتبار رمز پایان نمی‌یابد. تصویر کد را عمومی نکنید. برای تعویض رمزهای هر مهمان از علامت ↻ استفاده کنید. کدها به آدرس محلی میزبان وابسته‌اند. با تغییر آدرس آن‌ها را دوباره اسکن کنید. هیچ پورتی را به اینترنت باز نکنید.

## Implementation and tests

The host and guests use editable numbers. Internal slot IDs 200–208 are stable routing references, not mandatory extension numbers. Carrier destinations refer to slots. Up to three independent voice calls, one per endpoint and trunk. No queues, IVR or public Internet access. The SIP code contains an RFC1918 address, extension and password. Voice uses UDP 5098 and unencrypted RTP. Chat QR credentials are separate and include a TLS certificate pin. The host can access relayed media. No end-to-end guarantee.

Run the native build from BUILD.md with no BASE_APK on Box. The mobile build uses the unchanged native voice library from Qsip 0.7.0 Plus or a rebuild from mobile/core. The repository vendor archives can be fetched with vendor-src/fetch.sh. Both package scripts require your own signing key. The release key is excluded.

Run make PJ=/path/to/host/pjproject box peer then python tests/directory.py and python tests/calls.py in sequence. Use PLAN=1 make PJ=/path/to/host/pjproject QSIP_CORE=$PWD/mobile/core interop. Run bash tests/many-room.sh for chat. Set CHROME and run python tests/pair-directory.py for the UI and camera simulation. Tests use synthetic credentials, loopback audio and simulated video. They do not certify physical devices or real carrier lines.

Offline QR libraries are qrcode-generator 1.4.4 and jsQR 1.4.0. Their licenses are included in assets.
