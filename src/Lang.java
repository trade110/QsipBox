package ir.qsip.box;
import android.content.Context;
final class Lang {
 static volatile int idx=-1;
 static String[] all={"en","ar","fr","de","zh","ru","fa"};
 static int find(String s){return java.util.Arrays.asList(all).indexOf(s);}
 static void init(Context ctx){idx=find(ctx.getSharedPreferences("lang",0).getString("code",java.util.Locale.getDefault().getLanguage()));}
 static boolean save(Context ctx,String c){return find(c)>=0 && ctx.getSharedPreferences("lang",0).edit().putString("code",c).commit();}
 static String file(){return (idx<0||idx==6?"index":all[idx])+".html";}
 static String t(String x){
  if(idx<0||idx==6||x==null)return x;
  switch(x){
   case "آدرس شبکه تغییر کرد. دوباره روشن کنید.": return new String[]{"Address changed. Restart PBX.","تغير العنوان. أعد التشغيل.","Adresse modifiée. Redémarrez.","Adresse geändert. Neu starten.","地址已变。请重启交换机。","Адрес изменён. Перезапустите АТС."}[idx];
   case "اتصال به شبکه انتخابی ممکن نشد": return new String[]{"Cannot bind to network","تعذر ربط الشبكة","Réseau inaccessible","Netzbindung fehlgeschlagen","无法绑定网络","Не удалось подключиться к сети"}[idx];
   case "اتصال قطع شد. شبکه و کد اختصاصی داخلی را بررسی کنید.": return new String[]{"Disconnected. Check network and personal code.","انقطع الاتصال. تحقق من الشبكة والرمز الخاص.","Déconnecté. Vérifiez réseau et code personnel.","Getrennt. Netz und Code prüfen.","已断开。检查网络和个人码。","Связь потеряна. Проверьте сеть и код."}[idx];
   case "اجرای مرکز تلفن متوقف شد": return new String[]{"PBX stopped","توقف السنترال","Standard arrêté","Anlage gestoppt","交换机已停止","АТС остановлена"}[idx];
   case "اندروید اجازه اجرای مرکز تلفن را نداد": return new String[]{"Android blocked PBX startup","منع أندرويد تشغيل السنترال","Android a bloqué le démarrage","Android blockiert den Start","Android 阻止启动","Android запретил запуск АТС"}[idx];
   case "این شبکه آدرس IPv4 ندارد": return new String[]{"No IPv4 address","لا يوجد عنوان IPv4","Adresse IPv4 absente","Keine IPv4-Adresse","无 IPv4 地址","Нет адреса IPv4"}[idx];
   case "اینترنت تغییر کرد. برای جلوگیری از تغییر مسیر، مرکز متوقف شد.": return new String[]{"Network changed. PBX stopped to prevent rerouting.","تغيرت الشبكة. توقف السنترال لمنع تغيير المسار.","Réseau modifié. Standard arrêté pour éviter un déroutage.","Netzwechsel. Anlage zum Schutz vor Umleitung gestoppt.","网络已更改。为避免改道已停止交换机。","Сеть сменилась. АТС остановлена во избежание смены маршрута."}[idx];
   case "برای پاسخ به داخلی ۲۰۰ بزنید": return new String[]{"Tap to answer on 200","اضغط للرد على 200","Touchez pour répondre sur 200","Tippen für Annahme auf 200","点按在 200 接听","Нажмите для ответа на 200"}[idx];
   case "تماس ورودی": return new String[]{"Incoming call","مكالمة واردة","Appel entrant","Eingehender Anruf","来电","Входящий вызов"}[idx];
   case "خاموش": return new String[]{"Off","متوقف","Arrêt","Aus","关闭","Выкл."}[idx];
   case "خطا در ذخیره یا شروع سرویس": return new String[]{"Save or startup failed","تعذر الحفظ أو التشغيل","Échec de sauvegarde ou démarrage","Speichern oder Start fehlgeschlagen","保存或启动失败","Ошибка сохранения или запуска"}[idx];
   case "خطای شروع مرکز تلفن • ": return new String[]{"PBX startup error • ","خطأ تشغيل السنترال • ","Erreur de démarrage • ","Startfehler • ","启动错误 • ","Ошибка запуска • "}[idx];
   case "داخلی آفلاین است یا شماره و خط خروجی مجاز نیست": return new String[]{"Offline or number/line not allowed","غير متصل أو الرقم أو الخط غير مسموح","Hors ligne ou numéro ou ligne interdits","Offline oder Nummer bzw. Leitung gesperrt","分机离线或号码、线路未授权","Нет связи или номер либо линия запрещены"}[idx];
   case "داخلی‌های محلی به وای‌فای خصوصی با محدوده مناسب نیاز دارند": return new String[]{"Extensions need private Wi-Fi with a valid subnet","يلزم واي فاي خاص بنطاق مناسب","Wi-Fi privé avec sous-réseau valide requis","Privates WLAN mit passendem Subnetz nötig","需要有效子网的私人 Wi-Fi","Нужна частная Wi-Fi сеть с подходящей подсетью"}[idx];
   case "درخواست انجام نشد • ": return new String[]{"Request failed • ","فشل الطلب • ","Échec de requête • ","Anfrage fehlgeschlagen • ","请求失败 • ","Ошибка запроса • "}[idx];
   case "راه‌اندازی ارتباط داخلی ممکن نشد": return new String[]{"Internal connection failed","تعذر الربط الداخلي","Échec de liaison interne","Interne Verbindung fehlgeschlagen","内部连接失败","Ошибка внутренней связи"}[idx];
   case "راه‌اندازی کامل نشد • ": return new String[]{"Setup incomplete • ","إعداد ناقص • ","Configuration incomplète • ","Einrichtung unvollständig • ","设置未完成 • ","Настройка не завершена • "}[idx];
   case "ساخت کلید ارتباط داخلی ممکن نشد": return new String[]{"Internal key creation failed","تعذر إنشاء المفتاح الداخلي","Échec de création de clé","Schlüsselerstellung fehlgeschlagen","内部密钥创建失败","Ошибка создания ключа"}[idx];
   case "شبکه مستقیم اپراتور در دسترس نیست": return new String[]{"Direct carrier network unavailable","شبكة المشغل المباشرة غير متاحة","Réseau direct indisponible","Direktes Anbieternetz fehlt","运营商直连网络不可用","Прямая сеть оператора недоступна"}[idx];
   case "مجوز میکروفون برای داخلی ۲۰۰ لازم است": return new String[]{"Microphone required for 200","يلزم إذن الميكروفون لرقم 200","Accès micro requis pour 200","Mikrofonzugriff für 200 nötig","200 需要麦克风权限","Для 200 нужен микрофон"}[idx];
   case "مرکز تلفن روشن است": return new String[]{"PBX running","السنترال يعمل","Standard actif","Anlage läuft","交换机运行中","АТС работает"}[idx];
   case "مرکز تلفن": return new String[]{"PBX","السنترال","Standard","Telefonanlage","电话交换机","АТС"}[idx];
   case "نوع اینترنت انتخابی با شبکه فعال گوشی یکسان نیست": return new String[]{"Active network differs from selection","الشبكة النشطة مختلفة عن الاختيار","Réseau actif différent du choix","Aktives Netz weicht von Auswahl ab","当前网络与选择不符","Активная сеть не совпадает с выбранной"}[idx];
   case "وای‌فای خصوصی و آدرس مرکز را بررسی کنید": return new String[]{"Check private Wi-Fi and PBX address","تحقق من الشبكة وعنوان السنترال","Vérifiez Wi-Fi privé et adresse du standard","Privates WLAN und Adresse prüfen","检查私人 Wi-Fi 和交换机地址","Проверьте Wi-Fi и адрес АТС"}[idx];
   default:return x;
  }
 }
}
