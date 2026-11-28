package com.ipvio.stream

// TVMS (B-026): subscription end warning, connection limit, update address fallback.
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictAccount = """
Abo läuft bald ab¦Subscription ends soon¦Abonelik yakında bitiyor¦Pretplata uskoro ističe¦Pretplata uskoro istječe¦Pretplata uskoro ističe¦La suscripción termina pronto¦L'abonnement se termine bientôt¦L'abbonamento sta per scadere
Abo abgelaufen¦Subscription has ended¦Abonelik sona erdi¦Pretplata je istekla¦Pretplata je istekla¦Pretplata je istekla¦La suscripción ha terminado¦L'abonnement est terminé¦L'abbonamento è scaduto
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦Your subscription at {0} ended on {1}. Once you renew it with your provider, everything works again.¦{0} aboneliğiniz {1} tarihinde sona erdi. Sağlayıcınızda yeniledikten sonra her şey yeniden çalışır.¦Tvoja pretplata kod {0} istekla je {1}. Nakon produženja kod pružatelja sve ponovo radi.¦Tvoja pretplata kod {0} istekla je {1}. Nakon produljenja kod pružatelja sve ponovno radi.¦Tvoja pretplata kod {0} istekla je {1}. Posle produženja kod provajdera sve ponovo radi.¦Tu suscripción en {0} terminó el {1}. Cuando la renueves con tu proveedor, todo vuelve a funcionar.¦Votre abonnement chez {0} s'est terminé le {1}. Une fois renouvelé chez votre fournisseur, tout refonctionne.¦Il tuo abbonamento presso {0} è scaduto il {1}. Dopo il rinnovo presso il fornitore tutto torna a funzionare.
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Your subscription at {0} ends today or tomorrow ({1}). Renew it with your provider and everything keeps working as before.¦{0} aboneliğiniz bugün veya yarın ({1}) bitiyor. Sağlayıcınızda yenileyin, her şey eskisi gibi çalışmaya devam eder.¦Tvoja pretplata kod {0} ističe danas ili sutra ({1}). Produži je kod pružatelja i sve radi kao i do sada.¦Tvoja pretplata kod {0} istječe danas ili sutra ({1}). Produlji je kod pružatelja i sve radi kao i dosad.¦Tvoja pretplata kod {0} ističe danas ili sutra ({1}). Produži je kod provajdera i sve radi kao i do sada.¦Tu suscripción en {0} termina hoy o mañana ({1}). Renuévala con tu proveedor y todo seguirá funcionando como hasta ahora.¦Votre abonnement chez {0} se termine aujourd'hui ou demain ({1}). Renouvelez-le chez votre fournisseur et tout continue comme avant.¦Il tuo abbonamento presso {0} scade oggi o domani ({1}). Rinnovalo presso il fornitore e tutto continua come prima.
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Your subscription at {0} ends on {1} (in {2} days). Renew it with your provider and everything keeps working as before.¦{0} aboneliğiniz {1} tarihinde ({2} gün içinde) bitiyor. Sağlayıcınızda yenileyin, her şey eskisi gibi çalışmaya devam eder.¦Tvoja pretplata kod {0} ističe {1} (za {2} dana). Produži je kod pružatelja i sve radi kao i do sada.¦Tvoja pretplata kod {0} istječe {1} (za {2} dana). Produlji je kod pružatelja i sve radi kao i dosad.¦Tvoja pretplata kod {0} ističe {1} (za {2} dana). Produži je kod provajdera i sve radi kao i do sada.¦Tu suscripción en {0} termina el {1} (en {2} días). Renuévala con tu proveedor y todo seguirá funcionando como hasta ahora.¦Votre abonnement chez {0} se termine le {1} (dans {2} jours). Renouvelez-le chez votre fournisseur et tout continue comme avant.¦Il tuo abbonamento presso {0} scade il {1} (tra {2} giorni). Rinnovalo presso il fornitore e tutto continua come prima.
Dein Abo erlaubt {0} Verbindung¦Your subscription allows {0} connection¦Aboneliğiniz {0} bağlantıya izin veriyor¦Tvoja pretplata dopušta {0} vezu¦Tvoja pretplata dopušta {0} vezu¦Tvoja pretplata dozvoljava {0} vezu¦Tu suscripción permite {0} conexión¦Votre abonnement autorise {0} connexion¦Il tuo abbonamento consente {0} connessione
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦Multi view and the extra picture play several channels at once. Your provider does not allow that: extra pictures stay black, or the running picture stops.¦Çoklu görünüm ve ek görüntü aynı anda birden fazla kanal oynatır. Sağlayıcınız buna izin vermiyor: ek görüntüler siyah kalır veya oynayan görüntü durur.¦Višestruki prikaz i dodatna slika puštaju više kanala odjednom. Tvoj pružatelj to ne dopušta: dodatne slike ostaju crne ili se trenutna slika prekida.¦Višestruki prikaz i dodatna slika reproduciraju više kanala odjednom. Tvoj pružatelj to ne dopušta: dodatne slike ostaju crne ili se trenutna slika prekida.¦Višestruki prikaz i dodatna slika puštaju više kanala odjednom. Tvoj provajder to ne dozvoljava: dodatne slike ostaju crne ili se trenutna slika prekida.¦La vista múltiple y la imagen extra reproducen varios canales a la vez. Tu proveedor no lo permite: las imágenes extra quedan en negro o la imagen actual se corta.¦La multivue et l'image supplémentaire lisent plusieurs chaînes à la fois. Votre fournisseur ne le permet pas : les images supplémentaires restent noires ou l'image en cours s'arrête.¦La vista multipla e l'immagine extra riproducono più canali insieme. Il tuo fornitore non lo consente: le immagini extra restano nere o l'immagine attuale si interrompe.
Trotzdem öffnen¦Open anyway¦Yine de aç¦Ipak otvori¦Ipak otvori¦Ipak otvori¦Abrir de todos modos¦Ouvrir quand même¦Apri comunque
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦Your subscription allows only one connection at a time, so no extra picture is possible. Ask your provider for an account with more connections.¦Aboneliğiniz aynı anda yalnızca bir bağlantıya izin veriyor, bu yüzden ek görüntü mümkün değil. Sağlayıcınızdan daha fazla bağlantılı bir hesap isteyin.¦Tvoja pretplata dopušta samo jednu vezu odjednom, pa dodatna slika nije moguća. Traži od pružatelja pristup s više veza.¦Tvoja pretplata dopušta samo jednu vezu odjednom, pa dodatna slika nije moguća. Traži od pružatelja pristup s više veza.¦Tvoja pretplata dozvoljava samo jednu vezu odjednom, pa dodatna slika nije moguća. Traži od provajdera pristup sa više veza.¦Tu suscripción solo permite una conexión a la vez, así que no es posible una imagen extra. Pide a tu proveedor una cuenta con más conexiones.¦Votre abonnement n'autorise qu'une connexion à la fois, donc aucune image supplémentaire n'est possible. Demandez à votre fournisseur un accès avec plus de connexions.¦Il tuo abbonamento consente una sola connessione alla volta, quindi non è possibile un'immagine extra. Chiedi al fornitore un accesso con più connessioni.
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦The update address you entered does not give an update file. The app uses the built-in address instead.¦Girdiğiniz güncelleme adresi bir güncelleme dosyası vermiyor. Uygulama bunun yerine yerleşik adresi kullanıyor.¦Unesena adresa za ažuriranje ne daje datoteku ažuriranja. Aplikacija umjesto toga koristi ugrađenu adresu.¦Unesena adresa za ažuriranje ne daje datoteku ažuriranja. Aplikacija umjesto toga koristi ugrađenu adresu.¦Uneta adresa za ažuriranje ne daje fajl ažuriranja. Aplikacija umesto toga koristi ugrađenu adresu.¦La dirección de actualización que introdujiste no da un archivo de actualización. La app usa la dirección integrada.¦L'adresse de mise à jour saisie ne fournit pas de fichier de mise à jour. L'app utilise l'adresse intégrée à la place.¦L'indirizzo di aggiornamento inserito non fornisce un file di aggiornamento. L'app usa invece l'indirizzo integrato.
Endet in {0} Tagen¦Ends in {0} days¦{0} gün içinde bitiyor¦Ističe za {0} dana¦Istječe za {0} dana¦Ističe za {0} dana¦Termina en {0} días¦Se termine dans {0} jours¦Scade tra {0} giorni
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦At every start of the app, at most every 10 minutes. A new update appears in the bell at the top right.¦Uygulamanın her başlangıcında, en fazla 10 dakikada bir. Yeni güncelleme sağ üstteki zilde görünür.¦Pri svakom pokretanju aplikacije, najviše svakih 10 minuta. Novo ažuriranje pojavljuje se u zvonu gore desno.¦Pri svakom pokretanju aplikacije, najviše svakih 10 minuta. Novo ažuriranje pojavljuje se u zvonu gore desno.¦Pri svakom pokretanju aplikacije, najviše na svakih 10 minuta. Novo ažuriranje se pojavljuje u zvonu gore desno.¦En cada inicio de la app, como mucho cada 10 minutos. Una actualización nueva aparece en la campana de arriba a la derecha.¦À chaque démarrage de l'app, au plus toutes les 10 minutes. Une nouvelle mise à jour apparaît dans la cloche en haut à droite.¦A ogni avvio dell'app, al massimo ogni 10 minuti. Un nuovo aggiornamento compare nella campanella in alto a destra.
"""

val DictAccountNl = """
Abo läuft bald ab¦Abonnement loopt bijna af
Abo abgelaufen¦Abonnement verlopen
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦Je abonnement bij {0} is verlopen op {1}. Na verlenging bij je aanbieder werkt alles weer.
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Je abonnement bij {0} loopt vandaag of morgen af ({1}). Verleng het bij je aanbieder, dan werkt alles gewoon door.
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Je abonnement bij {0} loopt af op {1} (over {2} dagen). Verleng het bij je aanbieder, dan werkt alles gewoon door.
Dein Abo erlaubt {0} Verbindung¦Je abonnement staat {0} verbinding toe
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦Multiview en extra beeld spelen meerdere zenders tegelijk af. Je aanbieder staat dat niet toe: extra beelden blijven zwart, of het lopende beeld stopt.
Trotzdem öffnen¦Toch openen
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦Je abonnement staat maar één verbinding tegelijk toe, dus een extra beeld kan niet. Vraag je aanbieder om een abonnement met meer verbindingen.
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦Het ingevulde update-adres levert geen updatebestand. De app gebruikt in plaats daarvan het ingebouwde adres.
Endet in {0} Tagen¦Loopt af over {0} dagen
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦Bij elke start van de app, hooguit elke 10 minuten. Een nieuwe update verschijnt in de bel rechtsboven.
"""

val DictAccountAr = """
Abo läuft bald ab¦الاشتراك ينتهي قريبًا
Abo abgelaufen¦انتهى الاشتراك
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦انتهى اشتراكك لدى {0} في {1}. بعد التجديد لدى مزودك يعمل كل شيء مجددًا.
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦ينتهي اشتراكك لدى {0} اليوم أو غدًا ({1}). جدده لدى مزودك ليستمر كل شيء كما كان.
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦ينتهي اشتراكك لدى {0} في {1} (بعد {2} أيام). جدده لدى مزودك ليستمر كل شيء كما كان.
Dein Abo erlaubt {0} Verbindung¦اشتراكك يسمح بـ {0} اتصال
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦العرض المتعدد والصورة الإضافية يشغلان عدة قنوات معًا. مزودك لا يسمح بذلك: تبقى الصور الإضافية سوداء أو تتوقف الصورة الحالية.
Trotzdem öffnen¦فتح على أي حال
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦اشتراكك يسمح باتصال واحد فقط في الوقت نفسه، لذلك لا يمكن عرض صورة إضافية. اطلب من مزودك حسابًا بعدد اتصالات أكبر.
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦عنوان التحديث المُدخل لا يوفر ملف تحديث. يستخدم التطبيق العنوان المدمج بدلًا منه.
Endet in {0} Tagen¦ينتهي بعد {0} أيام
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦عند كل تشغيل للتطبيق، مرة كل 10 دقائق على الأكثر. يظهر التحديث الجديد في الجرس أعلى اليمين.
"""

val DictAccountPl = """
Abo läuft bald ab¦Subskrypcja wkrótce wygasa
Abo abgelaufen¦Subskrypcja wygasła
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦Twoja subskrypcja u {0} wygasła {1}. Po przedłużeniu u dostawcy wszystko znów działa.
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Twoja subskrypcja u {0} wygasa dziś lub jutro ({1}). Przedłuż ją u dostawcy, a wszystko będzie działać jak dotąd.
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦Twoja subskrypcja u {0} wygasa {1} (za {2} dni). Przedłuż ją u dostawcy, a wszystko będzie działać jak dotąd.
Dein Abo erlaubt {0} Verbindung¦Twoja subskrypcja pozwala na {0} połączenie
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦Widok wielokrotny i dodatkowy obraz odtwarzają kilka kanałów naraz. Twój dostawca na to nie pozwala: dodatkowe obrazy pozostają czarne albo bieżący obraz się przerywa.
Trotzdem öffnen¦Otwórz mimo to
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦Twoja subskrypcja pozwala tylko na jedno połączenie naraz, więc dodatkowy obraz nie jest możliwy. Poproś dostawcę o dostęp z większą liczbą połączeń.
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦Wpisany adres aktualizacji nie zwraca pliku aktualizacji. Aplikacja używa zamiast tego wbudowanego adresu.
Endet in {0} Tagen¦Wygasa za {0} dni
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦Przy każdym uruchomieniu aplikacji, najwyżej co 10 minut. Nowa aktualizacja pojawia się w dzwonku w prawym górnym rogu.
"""

val DictAccountZh = """
Abo läuft bald ab¦订阅即将到期
Abo abgelaufen¦订阅已到期
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦你在 {0} 的订阅已于 {1} 到期。在提供商处续订后即可恢复正常。
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦你在 {0} 的订阅将于今天或明天到期（{1}）。在提供商处续订后一切照常。
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦你在 {0} 的订阅将于 {1} 到期（{2} 天后）。在提供商处续订后一切照常。
Dein Abo erlaubt {0} Verbindung¦你的订阅允许 {0} 个连接
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦多画面和附加画面会同时播放多个频道。你的提供商不允许：附加画面会保持黑屏，或当前画面会中断。
Trotzdem öffnen¦仍然打开
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦你的订阅同一时间只允许一个连接，因此无法显示附加画面。请向提供商申请更多连接的账户。
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦填写的更新地址没有提供更新文件。应用改用内置地址。
Endet in {0} Tagen¦{0} 天后到期
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦每次启动应用时检查，最多每 10 分钟一次。新的更新会显示在右上角的铃铛中。
"""

val DictAccountPt = """
Abo läuft bald ab¦A subscrição termina em breve
Abo abgelaufen¦A subscrição terminou
Dein Abo bei {0} ist am {1} abgelaufen. Nach der Verlängerung bei deinem Anbieter läuft alles wieder.¦A sua subscrição em {0} terminou a {1}. Depois de renovar no fornecedor, tudo volta a funcionar.
Dein Abo bei {0} endet morgen oder heute ({1}). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦A sua subscrição em {0} termina hoje ou amanhã ({1}). Renove-a no fornecedor e tudo continua como antes.
Dein Abo bei {0} endet am {1} (in {2} Tagen). Verlängere es bei deinem Anbieter, dann läuft alles weiter wie bisher.¦A sua subscrição em {0} termina a {1} (daqui a {2} dias). Renove-a no fornecedor e tudo continua como antes.
Dein Abo erlaubt {0} Verbindung¦A sua subscrição permite {0} ligação
Mehrfachansicht und Zusatzbild spielen mehrere Sender gleichzeitig. Dein Anbieter erlaubt das nicht: weitere Bilder bleiben schwarz, oder das laufende Bild bricht ab.¦A vista múltipla e a imagem extra reproduzem vários canais ao mesmo tempo. O seu fornecedor não o permite: as imagens extra ficam pretas ou a imagem atual para.
Trotzdem öffnen¦Abrir mesmo assim
Dein Abo erlaubt nur eine Verbindung gleichzeitig, deshalb geht kein weiteres Bild. Frage deinen Anbieter nach einem Zugang mit mehr Verbindungen.¦A sua subscrição só permite uma ligação de cada vez, por isso não é possível uma imagem extra. Peça ao fornecedor um acesso com mais ligações.
Die eingetragene Update-Adresse liefert keine Update-Datei. Die App nutzt stattdessen die eingebaute Adresse.¦O endereço de atualização indicado não fornece um ficheiro de atualização. A app usa o endereço integrado.
Endet in {0} Tagen¦Termina daqui a {0} dias
Bei jedem Start der App, höchstens alle 10 Minuten. Ein neues Update erscheint in der Glocke oben rechts.¦A cada início da app, no máximo a cada 10 minutos. Uma nova atualização aparece no sino no canto superior direito.
"""
