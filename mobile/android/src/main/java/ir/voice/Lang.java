package ir.voice;
import android.content.Context;
final class Lang {
 static volatile int idx=-1;
 static String[] all={"en","ar","fr","de","zh","ru","fa"};
 static int find(String s){return java.util.Arrays.asList(all).indexOf(s);}
 static void init(Context ctx){idx=find(ctx.getSharedPreferences("lang",0).getString("code",java.util.Locale.getDefault().getLanguage()));}
 static boolean save(Context ctx,String c){return find(c)>=0 && ctx.getSharedPreferences("lang",0).edit().putString("code",c).commit();}
 static String file(){return (idx<0||idx==6?"index":all[idx])+".html";}
 static String canonical(String s){for(String k:Phone.kinds)if(s.equals(t(k)))return k;return s;}
 static String t(String x){
  if(idx<0||idx==6||x==null)return x;
  switch(x){
   case "\nفقط پس از تطبیق این مقدار با مدیر از کانالی مستقل تأیید کنید. حساب‌های فعلی از برنامه خارج می‌شوند و فقط اتصال امن به همین سرور مجاز می‌شود.": return new String[]{"\nConfirm only after checking this value with admin over another channel. Accounts will disconnect and only this server will be allowed securely.","\nأكد فقط بعد مطابقة القيمة مع المدير بقناة مستقلة. ستخرج الحسابات ويسمح فقط باتصال آمن بهذا الخادم.","\nVérifiez cette valeur avec l’admin par un autre canal avant validation. Comptes déconnectés, seul ce serveur sécurisé sera autorisé.","\nErst über anderen Kanal mit Admin abgleichen. Konten werden getrennt. Nur dieser Server ist gesichert zugelassen.","\n请通过独立渠道与管理员核对此值后再确认。将断开所有账户，之后仅允许安全连接此服务器。","\nСверьте значение с администратором по другому каналу. Аккаунты отключатся. Разрешено будет только защищённое подключение к этому серверу."}[idx];
   case "historyMsg('انتخابگر فایل پیدا نشد')": return new String[]{"historyMsg('File picker missing')","historyMsg('منتقي الملفات غير موجود')","historyMsg('Sélecteur absent')","historyMsg('Dateiauswahl fehlt')","historyMsg('无文件选择器')","historyMsg('Нет выбора файлов')"}[idx];
   case "historyMsg('خطای خواندن یا ذخیرهٔ سابقه')": return new String[]{"historyMsg('History read or save failed')","historyMsg('فشلت قراءة السجل أو حفظه')","historyMsg('Erreur de lecture ou sauvegarde')","historyMsg('Verlaufsfehler')","historyMsg('记录读写失败')","historyMsg('Ошибка чтения или записи журнала')"}[idx];
   case "historyMsg('فایل معتبر XML با ریشه calls و ردیف‌های call انتخاب کنید.')": return new String[]{"historyMsg('Select XML with calls root and call rows.')","historyMsg('اختر XML بجذر calls وعناصر call.')","historyMsg('XML avec racine calls et lignes call.')","historyMsg('XML mit Wurzel calls und Einträgen call wählen.')","historyMsg('选择根节点为 calls、条目为 call 的 XML。')","historyMsg('Выберите XML с корнем calls и записями call.')"}[idx];
   case "note('ابتدا تماس را پایان دهید')": return new String[]{"note('End call first')","note('أنه المكالمة أولًا')","note('Terminez l’appel')","note('Erst auflegen')","note('请先挂断')","note('Сначала завершите звонок')"}[idx];
   case "note('این گزینه در گوشی در دسترس نیست')": return new String[]{"note('Unavailable on device')","note('غير متاح بالجهاز')","note('Indisponible ici')","note('Hier nicht verfügbar')","note('本机不支持')","note('Недоступно на устройстве')"}[idx];
   case "note('برای ضبط فقط یک تماس فعال لازم است')": return new String[]{"note('Recording requires one active call')","note('يلزم اتصال نشط واحد للتسجيل')","note('Un seul appel actif requis')","note('Genau ein aktives Gespräch nötig')","note('录音需要一通活动通话')","note('Для записи нужен один активный звонок')"}[idx];
   case "note('برنامهٔ مناسب در گوشی پیدا نشد')": return new String[]{"note('No compatible app')","note('لا تطبيق مناسب')","note('Aucune application adaptée')","note('Keine passende App')","note('无可用应用')","note('Нет подходящего приложения')"}[idx];
   case "note('تغییر سطح صدا ممکن نشد')": return new String[]{"note('Cannot change volume')","note('تعذر تغيير الصوت')","note('Volume non modifiable')","note('Lautstärkefehler')","note('无法调整音量')","note('Ошибка регулировки громкости')"}[idx];
   case "note('حذف ناموفق بود')": return new String[]{"note('Delete failed')","note('فشل الحذف')","note('Suppression impossible')","note('Löschen fehlgeschlagen')","note('删除失败')","note('Ошибка удаления')"}[idx];
   case "note('حساب ذخیره شده باز نشد')": return new String[]{"note('Cannot open saved account')","note('تعذر فتح الحساب المحفوظ')","note('Compte enregistré inaccessible')","note('Gespeichertes Konto nicht verfügbar')","note('无法打开已保存账户')","note('Не удалось открыть аккаунт')"}[idx];
   case "note('خواندن این مخاطب ممکن نشد')": return new String[]{"note('Cannot read contact')","note('تعذرت قراءة جهة الاتصال')","note('Contact illisible')","note('Kontakt nicht lesbar')","note('无法读取联系人')","note('Ошибка чтения контакта')"}[idx];
   case "note('در حین تماس حذف ممکن نیست')": return new String[]{"note('Cannot remove during call')","note('تعذر الحذف أثناء الاتصال')","note('Suppression impossible en appel')","note('Löschen im Gespräch unmöglich')","note('通话中无法删除')","note('Удаление во время звонка невозможно')"}[idx];
   case "note('درخواست تماس انجام نشد • ": return new String[]{"note('Call request failed • ","note('فشل طلب المكالمة • ","note('Échec de l’appel • ","note('Anruf fehlgeschlagen • ","note('呼叫失败 • ","note('Ошибка вызова • "}[idx];
   case "note('دسترسی به کلید دستگاه ممکن نیست')": return new String[]{"note('Device key unavailable')","note('مفتاح الجهاز غير متاح')","note('Clé indisponible')","note('Geräteschlüssel fehlt')","note('设备密钥不可用')","note('Ключ недоступен')"}[idx];
   case "note('ذخیره پروفایل انجام نشد')": return new String[]{"note('Profile save failed')","note('فشل حفظ الملف')","note('Profil non enregistré')","note('Profil nicht gespeichert')","note('配置保存失败')","note('Ошибка сохранения профиля')"}[idx];
   case "note('ذخیرهٔ امن در دسترس نیست')": return new String[]{"note('Secure storage unavailable')","note('التخزين الآمن غير متاح')","note('Stockage sécurisé indisponible')","note('Sicherer Speicher fehlt')","note('安全存储不可用')","note('Защищённое хранилище недоступно')"}[idx];
   case "note('ذخیرهٔ فایل انجام نشد')": return new String[]{"note('File save failed')","note('فشل حفظ الملف')","note('Échec de sauvegarde')","note('Speichern fehlgeschlagen')","note('文件保存失败')","note('Файл не сохранён')"}[idx];
   case "note('ساخت فایل درخواست ناموفق بود')": return new String[]{"note('Request creation failed')","note('فشل إنشاء الطلب')","note('Création impossible')","note('Antrag fehlgeschlagen')","note('创建请求失败')","note('Ошибка создания запроса')"}[idx];
   case "note('شماره‌ای برنگشت')": return new String[]{"note('No number returned')","note('لا رقم مستلم')","note('Aucun numéro')","note('Keine Nummer')","note('未返回号码')","note('Номер не получен')"}[idx];
   case "note('ضبط شروع شد')": return new String[]{"note('Recording started')","note('بدأ التسجيل')","note('Enregistrement lancé')","note('Aufnahme läuft')","note('开始录音')","note('Запись начата')"}[idx];
   case "note('ضبط پایان یافت • بخش ضبط‌ها')": return new String[]{"note('Recording ended • See recordings')","note('انتهى التسجيل • راجع التسجيلات')","note('Terminé • Voir les enregistrements')","note('Beendet • Siehe Aufnahmen')","note('录音结束 • 查看录音')","note('Запись завершена • См. записи')"}[idx];
   case "note('فایل درخواست عمومی ذخیره شد')": return new String[]{"note('Public request saved')","note('حُفظ الطلب العام')","note('Demande publique enregistrée')","note('Öffentlicher Antrag gespeichert')","note('已保存公开请求')","note('Открытый запрос сохранён')"}[idx];
   case "note('فضای کافی وجود ندارد')": return new String[]{"note('Insufficient storage')","note('مساحة غير كافية')","note('Espace insuffisant')","note('Speicher voll')","note('空间不足')","note('Недостаточно места')"}[idx];
   case "note('نسخهٔ فایل ذخیره شد')": return new String[]{"note('Copy saved')","note('حُفظت نسخة')","note('Copie enregistrée')","note('Kopie gespeichert')","note('副本已保存')","note('Копия сохранена')"}[idx];
   case "note('وضعیت اعلان در تنظیمات اندروید قابل تغییر است')": return new String[]{"note('Manage alerts in Android settings')","note('إدارة التنبيهات من إعدادات أندرويد')","note('Gérez les alertes dans Android')","note('Hinweise in Android verwalten')","note('在 Android 设置中管理通知')","note('Настройте уведомления в Android')"}[idx];
   case "note('پردازش صوتی انتخابی در این دستگاه فعال نشد')": return new String[]{"note('Selected audio processing unavailable')","note('معالجة الصوت المختارة غير متاحة')","note('Traitement audio indisponible')","note('Audioverarbeitung nicht verfügbar')","note('所选音频处理不可用')","note('Обработка звука недоступна')"}[idx];
   case "note('پروفایل معتبر این دستگاه را انتخاب کنید. تاریخ اعتبار و کلید را بررسی کنید.')": return new String[]{"note('Check device profile, expiry and key.')","note('تحقق من ملف الجهاز والصلاحية والمفتاح.')","note('Vérifiez profil, validité et clé.')","note('Profil, Gültigkeit und Schlüssel prüfen.')","note('检查设备配置、有效期和密钥。')","note('Проверьте профиль, срок и ключ.')"}[idx];
   case "note('پوشهٔ مقصد در دسترس نیست')": return new String[]{"note('Folder unavailable')","note('المجلد غير متاح')","note('Dossier indisponible')","note('Ordner fehlt')","note('目录不可用')","note('Папка недоступна')"}[idx];
   case "stopped();note('پخش ناموفق بود')": return new String[]{"stopped();note('Playback failed')","stopped();note('فشل التشغيل')","stopped();note('Lecture impossible')","stopped();note('Wiedergabefehler')","stopped();note('播放失败')","stopped();note('Ошибка воспроизведения')"}[idx];
   case "برای پاسخ برنامه را باز کنید": return new String[]{"Open app to answer","افتح التطبيق للرد","Ouvrez pour répondre","App zum Annehmen öffnen","打开应用接听","Откройте для ответа"}[idx];
   case "بی‌پاسخ": return new String[]{"Missed","فائتة","Manqué","Verpasst","未接","Пропущенный"}[idx];
   case "تأیید هویت سرور": return new String[]{"Verify server identity","تحقق من هوية الخادم","Vérifier le serveur","Serveridentität prüfen","验证服务器身份","Проверка сервера"}[idx];
   case "تطبیق دادم": return new String[]{"Verified","تم التحقق","Vérifié","Geprüft","已核对","Проверено"}[idx];
   case "تماس ورودی Qsip": return new String[]{"Qsip incoming call","اتصال Qsip وارد","Appel entrant Qsip","Qsip-Anruf","Qsip 来电","Входящий Qsip"}[idx];
   case "تماس‌های ورودی": return new String[]{"Incoming calls","المكالمات الواردة","Appels entrants","Eingehende Anrufe","来电","Входящие вызовы"}[idx];
   case "خروجی": return new String[]{"Outgoing","صادر","Sortant","Ausgehend","呼出","Исходящий"}[idx];
   case "رد شده": return new String[]{"Rejected","مرفوض","Refusé","Abgelehnt","已拒接","Отклонён"}[idx];
   case "سایر": return new String[]{"Other","أخرى","Autre","Sonstige","其他","Другое"}[idx];
   case "لغو": return new String[]{"Cancel","إلغاء","Annuler","Abbrechen","取消","Отмена"}[idx];
   case "مسدود": return new String[]{"Blocked","محظور","Bloqué","Blockiert","已拦截","Заблокирован"}[idx];
   case "ناشناس": return new String[]{"Unknown","مجهول","Inconnu","Unbekannt","未知","Неизвестно"}[idx];
   case "ورودی": return new String[]{"Incoming","وارد","Entrant","Eingehend","呼入","Входящий"}[idx];
   case "پاسخ در دستگاه دیگر": return new String[]{"Answered elsewhere","رد بجهاز آخر","Répondu ailleurs","Anderswo angenommen","其他设备已接听","Принят на другом устройстве"}[idx];
   case "پیام‌گیر": return new String[]{"Voicemail","بريد صوتي","Messagerie","Mailbox","语音信箱","Голосовая почта"}[idx];
   case "گوشی": return new String[]{"Phone","الهاتف","Téléphone","Telefon","手机","Телефон"}[idx];
   default:return x;
  }
 }
}
