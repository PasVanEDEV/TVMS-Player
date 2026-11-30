package com.ipvio.stream

// TVMS (B-039): texts of the portal's management cards (API keys, storage, profiles, PIN, reset) in PortalPage.
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictPortalAdmin = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦Keys for film information, ratings and subtitles. The portal never shows a stored key: an empty field keeps the stored key.¦Film bilgileri, puanlar ve altyazılar için anahtarlar. Portal kayıtlı anahtarları asla göstermez: boş bir alan kayıtlı anahtarı korur.¦Ključevi za informacije o filmovima, ocjene i titlove. Portal nikad ne prikazuje spremljeni ključ: prazno polje zadržava spremljeni ključ.¦Ključevi za informacije o filmovima, ocjene i titlove. Portal nikad ne prikazuje spremljeni ključ: prazno polje zadržava spremljeni ključ.¦Ključevi za informacije o filmovima, ocene i titlove. Portal nikad ne prikazuje sačuvani ključ: prazno polje zadržava sačuvani ključ.¦Claves para información de películas, valoraciones y subtítulos. El portal nunca muestra una clave guardada: un campo vacío conserva la clave guardada.¦Clés pour les infos de films, les notes et les sous-titres. Le portail n'affiche jamais une clé enregistrée : un champ vide garde la clé enregistrée.¦Chiavi per informazioni sui film, valutazioni e sottotitoli. Il portale non mostra mai una chiave salvata: un campo vuoto mantiene la chiave salvata.
Nicht eingetragen¦Not set¦Girilmedi¦Nije uneseno¦Nije uneseno¦Nije uneto¦Sin configurar¦Non renseignée¦Non impostata
Alle Schlüssel von diesem Fernseher entfernen?¦Remove all keys from this TV?¦Tüm anahtarlar bu TV'den kaldırılsın mı?¦Ukloniti sve ključeve s ovog TV-a?¦Ukloniti sve ključeve s ovog TV-a?¦Ukloniti sve ključeve sa ovog TV-a?¦¿Quitar todas las claves de esta TV?¦Supprimer toutes les clés de cette TV ?¦Rimuovere tutte le chiavi da questa TV?
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦Restart the app once afterwards so every area loads the information.¦Ardından uygulamayı bir kez yeniden başlatın, böylece tüm bölümler bilgileri yükler.¦Nakon toga jednom ponovo pokreni aplikaciju da svi dijelovi učitaju informacije.¦Nakon toga jednom ponovno pokreni aplikaciju da svi dijelovi učitaju informacije.¦Nakon toga jednom ponovo pokreni aplikaciju da svi delovi učitaju informacije.¦Después reinicia la app una vez para que todas las secciones carguen la información.¦Redémarrez ensuite l'application une fois pour que toutes les parties chargent les infos.¦Poi riavvia l'app una volta perché tutte le sezioni carichino le informazioni.
Wirklich löschen?¦Really delete?¦Gerçekten silinsin mi?¦Zaista obrisati?¦Zaista obrisati?¦Zaista obrisati?¦¿Borrar de verdad?¦Vraiment supprimer ?¦Eliminare davvero?
Sicherung herunterladen oder einspielen¦Download or restore a backup¦Yedeği indir veya geri yükle¦Preuzmi ili vrati sigurnosnu kopiju¦Preuzmi ili vrati sigurnosnu kopiju¦Preuzmi ili vrati rezervnu kopiju¦Descargar o restaurar una copia de seguridad¦Télécharger ou restaurer une sauvegarde¦Scarica o ripristina un backup
Kopiert¦Copied¦Kopyalandı¦Kopirano¦Kopirano¦Kopirano¦Copiado¦Copié¦Copiato
Die Verbindung mit Trakt trennen?¦Disconnect from Trakt?¦Trakt bağlantısı kesilsin mi?¦Prekinuti vezu s Traktom?¦Prekinuti vezu s Traktom?¦Prekinuti vezu sa Traktom?¦¿Desconectar de Trakt?¦Se déconnecter de Trakt ?¦Disconnettere da Trakt?
Installieren auf dem Fernseher: Glocke oben rechts.¦Install it on the TV: bell at the top right.¦TV'de yükleyin: sağ üstteki zil.¦Instaliraj na TV-u: zvono gore desno.¦Instaliraj na TV-u: zvono gore desno.¦Instaliraj na TV-u: zvono gore desno.¦Instálala en la TV: campana arriba a la derecha.¦Installez-la sur la TV : cloche en haut à droite.¦Installala sulla TV: campanella in alto a destra.
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦Delete this profile with its history, favourites and settings?¦Bu profil geçmişi, favorileri ve ayarlarıyla birlikte silinsin mi?¦Obrisati ovaj profil s historijom, favoritima i postavkama?¦Obrisati ovaj profil s poviješću, favoritima i postavkama?¦Obrisati ovaj profil sa istorijom, omiljenima i podešavanjima?¦¿Borrar este perfil con su historial, favoritos y ajustes?¦Supprimer ce profil avec son historique, ses favoris et ses réglages ?¦Eliminare questo profilo con cronologia, preferiti e impostazioni?
Profil wechseln? Die App startet auf dem Fernseher neu.¦Switch profile? The app restarts on the TV.¦Profil değiştirilsin mi? Uygulama TV'de yeniden başlar.¦Promijeniti profil? Aplikacija se ponovo pokreće na TV-u.¦Promijeniti profil? Aplikacija se ponovno pokreće na TV-u.¦Promeniti profil? Aplikacija se ponovo pokreće na TV-u.¦¿Cambiar de perfil? La app se reinicia en la TV.¦Changer de profil ? L'application redémarre sur la TV.¦Cambiare profilo? L'app si riavvia sulla TV.
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦The active profile is protected with a PIN. Enter the PIN to manage profiles.¦Etkin profil bir PIN ile korunuyor. Profilleri yönetmek için PIN'i girin.¦Aktivni profil je zaštićen PIN-om. Unesi PIN za upravljanje profilima.¦Aktivni profil je zaštićen PIN-om. Unesi PIN za upravljanje profilima.¦Aktivni profil je zaštićen PIN-om. Unesi PIN za upravljanje profilima.¦El perfil activo está protegido con un PIN. Introduce el PIN para gestionar los perfiles.¦Le profil actif est protégé par un code PIN. Saisissez le PIN pour gérer les profils.¦Il profilo attivo è protetto da un PIN. Inserisci il PIN per gestire i profili.
Die App startet auf dem Fernseher neu.¦The app restarts on the TV.¦Uygulama TV'de yeniden başlar.¦Aplikacija se ponovo pokreće na TV-u.¦Aplikacija se ponovno pokreće na TV-u.¦Aplikacija se ponovo pokreće na TV-u.¦La app se reinicia en la TV.¦L'application redémarre sur la TV.¦L'app si riavvia sulla TV.
Wirklich alle Einstellungen zurücksetzen?¦Really reset all settings?¦Tüm ayarlar gerçekten sıfırlansın mı?¦Zaista vratiti sve postavke?¦Zaista vratiti sve postavke?¦Zaista vratiti sva podešavanja?¦¿Restablecer de verdad todos los ajustes?¦Vraiment réinitialiser tous les réglages ?¦Ripristinare davvero tutte le impostazioni?
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦Last question: this cannot be undone. Continue?¦Son soru: bu geri alınamaz. Devam edilsin mi?¦Posljednje pitanje: ovo se ne može poništiti. Nastaviti?¦Posljednje pitanje: ovo se ne može poništiti. Nastaviti?¦Poslednje pitanje: ovo se ne može poništiti. Nastaviti?¦Última pregunta: esto no se puede deshacer. ¿Continuar?¦Dernière question : c'est irréversible. Continuer ?¦Ultima domanda: non si può annullare. Continuare?
"""

val DictPortalAdminNl = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦Sleutels voor filminformatie, beoordelingen en ondertitels. Het portaal toont een opgeslagen sleutel nooit: een leeg veld houdt de opgeslagen sleutel.
Nicht eingetragen¦Niet ingesteld
Alle Schlüssel von diesem Fernseher entfernen?¦Alle sleutels van deze tv verwijderen?
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦Start de app daarna één keer opnieuw, zodat alle onderdelen de informatie laden.
Wirklich löschen?¦Echt verwijderen?
Sicherung herunterladen oder einspielen¦Back-up downloaden of terugzetten
Kopiert¦Gekopieerd
Die Verbindung mit Trakt trennen?¦Verbinding met Trakt verbreken?
Installieren auf dem Fernseher: Glocke oben rechts.¦Installeren op de tv: bel rechtsboven.
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦Dit profiel met geschiedenis, favorieten en instellingen verwijderen?
Profil wechseln? Die App startet auf dem Fernseher neu.¦Van profiel wisselen? De app start opnieuw op de tv.
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦Het actieve profiel is beveiligd met een pincode. Voer de pincode in om profielen te beheren.
Die App startet auf dem Fernseher neu.¦De app start opnieuw op de tv.
Wirklich alle Einstellungen zurücksetzen?¦Echt alle instellingen terugzetten?
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦Laatste vraag: dit kan niet ongedaan worden gemaakt. Doorgaan?
"""

val DictPortalAdminAr = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦مفاتيح لمعلومات الأفلام والتقييمات والترجمات. لا تعرض البوابة أي مفتاح محفوظ أبدًا: الحقل الفارغ يُبقي المفتاح المحفوظ.
Nicht eingetragen¦غير مُدخل
Alle Schlüssel von diesem Fernseher entfernen?¦إزالة كل المفاتيح من هذا التلفاز؟
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦أعد تشغيل التطبيق مرة واحدة بعد ذلك لتحمّل كل الأقسام المعلومات.
Wirklich löschen?¦هل تريد الحذف فعلًا؟
Sicherung herunterladen oder einspielen¦تنزيل نسخة احتياطية أو استعادتها
Kopiert¦تم النسخ
Die Verbindung mit Trakt trennen?¦قطع الاتصال بـ Trakt؟
Installieren auf dem Fernseher: Glocke oben rechts.¦ثبّته على التلفاز: الجرس في أعلى اليمين.
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦حذف هذا الملف الشخصي مع سجله ومفضلته وإعداداته؟
Profil wechseln? Die App startet auf dem Fernseher neu.¦تبديل الملف الشخصي؟ سيُعاد تشغيل التطبيق على التلفاز.
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦الملف الشخصي النشط محمي برمز PIN. أدخل الرمز لإدارة الملفات الشخصية.
Die App startet auf dem Fernseher neu.¦سيُعاد تشغيل التطبيق على التلفاز.
Wirklich alle Einstellungen zurücksetzen?¦هل تريد فعلًا إعادة ضبط كل الإعدادات؟
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦سؤال أخير: لا يمكن التراجع عن هذا. متابعة؟
"""

val DictPortalAdminPl = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦Klucze do informacji o filmach, ocen i napisów. Portal nigdy nie pokazuje zapisanego klucza: puste pole zachowuje zapisany klucz.
Nicht eingetragen¦Nie ustawiono
Alle Schlüssel von diesem Fernseher entfernen?¦Usunąć wszystkie klucze z tego telewizora?
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦Potem uruchom aplikację ponownie, aby wszystkie sekcje wczytały informacje.
Wirklich löschen?¦Na pewno usunąć?
Sicherung herunterladen oder einspielen¦Pobierz lub przywróć kopię zapasową
Kopiert¦Skopiowano
Die Verbindung mit Trakt trennen?¦Odłączyć od Trakt?
Installieren auf dem Fernseher: Glocke oben rechts.¦Zainstaluj na telewizorze: dzwonek w prawym górnym rogu.
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦Usunąć ten profil wraz z historią, ulubionymi i ustawieniami?
Profil wechseln? Die App startet auf dem Fernseher neu.¦Zmienić profil? Aplikacja uruchomi się ponownie na telewizorze.
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦Aktywny profil jest chroniony kodem PIN. Wpisz PIN, aby zarządzać profilami.
Die App startet auf dem Fernseher neu.¦Aplikacja uruchomi się ponownie na telewizorze.
Wirklich alle Einstellungen zurücksetzen?¦Na pewno zresetować wszystkie ustawienia?
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦Ostatnie pytanie: tego nie można cofnąć. Kontynuować?
"""

val DictPortalAdminZh = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦用于影片信息、评分和字幕的密钥。门户从不显示已保存的密钥：留空则保留已保存的密钥。
Nicht eingetragen¦未设置
Alle Schlüssel von diesem Fernseher entfernen?¦从这台电视上删除所有密钥？
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦之后请重启一次应用，以便所有区域加载信息。
Wirklich löschen?¦确定删除？
Sicherung herunterladen oder einspielen¦下载或恢复备份
Kopiert¦已复制
Die Verbindung mit Trakt trennen?¦断开与 Trakt 的连接？
Installieren auf dem Fernseher: Glocke oben rechts.¦在电视上安装：右上角的铃铛。
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦删除此个人资料及其历史记录、收藏和设置？
Profil wechseln? Die App startet auf dem Fernseher neu.¦切换个人资料？应用将在电视上重新启动。
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦当前个人资料受 PIN 保护。请输入 PIN 以管理个人资料。
Die App startet auf dem Fernseher neu.¦应用将在电视上重新启动。
Wirklich alle Einstellungen zurücksetzen?¦确定重置所有设置？
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦最后确认：此操作无法撤销。继续？
"""

val DictPortalAdminPt = """
Schlüssel für Film-Infos, Wertungen und Untertitel. Das Portal zeigt gespeicherte Schlüssel nie an: Ein leeres Feld behält den gespeicherten Schlüssel.¦Chaves para informações de filmes, classificações e legendas. O portal nunca mostra uma chave guardada: um campo vazio mantém a chave guardada.
Nicht eingetragen¦Não definida
Alle Schlüssel von diesem Fernseher entfernen?¦Remover todas as chaves desta TV?
Starte die App danach einmal neu, damit alle Bereiche die Infos laden.¦Depois reinicie a app uma vez para que todas as secções carreguem as informações.
Wirklich löschen?¦Apagar mesmo?
Sicherung herunterladen oder einspielen¦Transferir ou restaurar uma cópia de segurança
Kopiert¦Copiado
Die Verbindung mit Trakt trennen?¦Desligar do Trakt?
Installieren auf dem Fernseher: Glocke oben rechts.¦Instale na TV: sino no canto superior direito.
Dieses Profil mit Verlauf, Favoriten und Einstellungen löschen?¦Apagar este perfil com o histórico, os favoritos e as definições?
Profil wechseln? Die App startet auf dem Fernseher neu.¦Mudar de perfil? A app reinicia na TV.
Das aktive Profil ist mit einer PIN geschützt. Gib die PIN ein, um Profile zu verwalten.¦O perfil ativo está protegido com um PIN. Introduza o PIN para gerir os perfis.
Die App startet auf dem Fernseher neu.¦A app reinicia na TV.
Wirklich alle Einstellungen zurücksetzen?¦Repor mesmo todas as definições?
Letzte Frage: Das lässt sich nicht rückgängig machen. Fortfahren?¦Última pergunta: isto não pode ser desfeito. Continuar?
"""
