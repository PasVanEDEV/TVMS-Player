package com.ipvio.stream

// TVMS (B-027): portal texts for choosing a TV guide channel and an own logo per channel.
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictGuideLink = """
Ohne TV-Guide¦Without TV guide¦TV rehberi olmayanlar¦Bez TV vodiča¦Bez TV vodiča¦Bez TV vodiča¦Sin guía de TV¦Sans guide TV¦Senza guida TV
Kein Programm¦No programme¦Program yok¦Nema programa¦Nema programa¦Nema programa¦Sin programación¦Aucun programme¦Nessun programma
Sender im TV-Guide suchen¦Search a channel in the TV guide¦TV rehberinde kanal ara¦Traži kanal u TV vodiču¦Traži kanal u TV vodiču¦Traži kanal u TV vodiču¦Buscar un canal en la guía de TV¦Rechercher une chaîne dans le guide TV¦Cerca un canale nella guida TV
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦Choose the TV guide channel whose programme this channel should show.¦Bu kanalın programını göstereceği TV rehberi kanalını seçin.¦Odaberi kanal iz TV vodiča čiji program ovaj kanal treba prikazivati.¦Odaberi kanal iz TV vodiča čiji program ovaj kanal treba prikazivati.¦Izaberi kanal iz TV vodiča čiji program ovaj kanal treba da prikazuje.¦Elige el canal de la guía de TV cuya programación debe mostrar este canal.¦Choisissez la chaîne du guide TV dont ce canal doit afficher le programme.¦Scegli il canale della guida TV di cui questo canale deve mostrare il programma.
Auswählen¦Choose¦Seç¦Odaberi¦Odaberi¦Izaberi¦Elegir¦Choisir¦Scegli
TV-Guide verknüpft¦TV guide linked¦TV rehberi bağlandı¦TV vodič povezan¦TV vodič povezan¦TV vodič povezan¦Guía de TV vinculada¦Guide TV associé¦Guida TV collegata
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦TV guide linked. It is loading again; the programme appears in a few minutes.¦TV rehberi bağlandı. Yeniden yükleniyor; program birkaç dakika içinde görünür.¦TV vodič povezan. Ponovo se učitava; program se pojavljuje za nekoliko minuta.¦TV vodič povezan. Ponovno se učitava; program se pojavljuje za nekoliko minuta.¦TV vodič povezan. Ponovo se učitava; program se pojavljuje za nekoliko minuta.¦Guía de TV vinculada. Se está cargando de nuevo; la programación aparece en unos minutos.¦Guide TV associé. Il se recharge ; le programme apparaît dans quelques minutes.¦Guida TV collegata. Si sta ricaricando; il programma compare tra qualche minuto.
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦The TV guide has not loaded yet. Try again in a few minutes.¦TV rehberi henüz yüklenmedi. Birkaç dakika sonra tekrar deneyin.¦TV vodič još nije učitan. Pokušaj ponovo za nekoliko minuta.¦TV vodič još nije učitan. Pokušaj ponovno za nekoliko minuta.¦TV vodič još nije učitan. Pokušaj ponovo za nekoliko minuta.¦La guía de TV aún no se ha cargado. Inténtalo de nuevo en unos minutos.¦Le guide TV n'est pas encore chargé. Réessayez dans quelques minutes.¦La guida TV non è ancora caricata. Riprova tra qualche minuto.
Alle Sender haben einen TV-Guide.¦All channels have a TV guide.¦Tüm kanalların TV rehberi var.¦Svi kanali imaju TV vodič.¦Svi kanali imaju TV vodič.¦Svi kanali imaju TV vodič.¦Todos los canales tienen guía de TV.¦Toutes les chaînes ont un guide TV.¦Tutti i canali hanno la guida TV.
Bildadresse (https://…)¦Picture address (https://…)¦Resim adresi (https://…)¦Adresa slike (https://…)¦Adresa slike (https://…)¦Adresa slike (https://…)¦Dirección de la imagen (https://…)¦Adresse de l'image (https://…)¦Indirizzo dell'immagine (https://…)
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦Paste the address of a picture (PNG or JPG). The logo appears everywhere on the TV.¦Bir resmin adresini yapıştırın (PNG veya JPG). Logo TV'de her yerde görünür.¦Zalijepi adresu slike (PNG ili JPG). Logo se pojavljuje svuda na TV-u.¦Zalijepi adresu slike (PNG ili JPG). Logo se pojavljuje svugdje na TV-u.¦Nalepi adresu slike (PNG ili JPG). Logo se pojavljuje svuda na TV-u.¦Pega la dirección de una imagen (PNG o JPG). El logo aparece en toda la TV.¦Collez l'adresse d'une image (PNG ou JPG). Le logo apparaît partout sur la TV.¦Incolla l'indirizzo di un'immagine (PNG o JPG). Il logo compare ovunque sulla TV.
Logo des Anbieters¦Provider's logo¦Sağlayıcının logosu¦Logo pružatelja¦Logo pružatelja¦Logo provajdera¦Logo del proveedor¦Logo du fournisseur¦Logo del fornitore
Logo gespeichert¦Logo saved¦Logo kaydedildi¦Logo sačuvan¦Logo spremljen¦Logo sačuvan¦Logo guardado¦Logo enregistré¦Logo salvato
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦Not a valid picture address. It must start with http:// or https://.¦Geçerli bir resim adresi değil. http:// veya https:// ile başlamalı.¦Nije valjana adresa slike. Mora počinjati s http:// ili https://.¦Nije valjana adresa slike. Mora počinjati s http:// ili https://.¦Nije ispravna adresa slike. Mora počinjati sa http:// ili https://.¦No es una dirección de imagen válida. Debe empezar por http:// o https://.¦Adresse d'image non valide. Elle doit commencer par http:// ou https://.¦Indirizzo dell'immagine non valido. Deve iniziare con http:// o https://.
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦The app's settings on the TV. Changes apply at once.¦Uygulamanın TV'deki ayarları. Değişiklikler hemen geçerli olur.¦Postavke aplikacije na TV-u. Promjene vrijede odmah.¦Postavke aplikacije na TV-u. Promjene vrijede odmah.¦Podešavanja aplikacije na TV-u. Promene važe odmah.¦Los ajustes de la app en la TV. Los cambios se aplican al instante.¦Les réglages de l'app sur la TV. Les changements s'appliquent tout de suite.¦Le impostazioni dell'app sulla TV. Le modifiche valgono subito.
Eigene XMLTV-Adresse¦Own XMLTV address¦Kendi XMLTV adresi¦Vlastita XMLTV adresa¦Vlastita XMLTV adresa¦Sopstvena XMLTV adresa¦Dirección XMLTV propia¦Adresse XMLTV personnelle¦Indirizzo XMLTV personale
TV-Guide geladen: {0} Sender mit Programm¦TV guide loaded: {0} channels with programme¦TV rehberi yüklendi: programı olan {0} kanal¦TV vodič učitan: {0} kanala s programom¦TV vodič učitan: {0} kanala s programom¦TV vodič učitan: {0} kanala sa programom¦Guía de TV cargada: {0} canales con programación¦Guide TV chargé : {0} chaînes avec programme¦Guida TV caricata: {0} canali con programma
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦Not a valid address. It must start with http:// or https://.¦Geçerli bir adres değil. http:// veya https:// ile başlamalı.¦Nije valjana adresa. Mora počinjati s http:// ili https://.¦Nije valjana adresa. Mora počinjati s http:// ili https://.¦Nije ispravna adresa. Mora počinjati sa http:// ili https://.¦No es una dirección válida. Debe empezar por http:// o https://.¦Adresse non valide. Elle doit commencer par http:// ou https://.¦Indirizzo non valido. Deve iniziare con http:// o https://.
"""

val DictGuideLinkNl = """
Ohne TV-Guide¦Zonder TV-gids
Kein Programm¦Geen programma
Sender im TV-Guide suchen¦Zoek een zender in de TV-gids
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦Kies de zender uit de TV-gids waarvan deze zender het programma moet tonen.
Auswählen¦Kiezen
TV-Guide verknüpft¦TV-gids gekoppeld
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦TV-gids gekoppeld. Hij wordt opnieuw geladen, het programma verschijnt over een paar minuten.
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦De TV-gids is nog niet geladen. Probeer het over een paar minuten opnieuw.
Alle Sender haben einen TV-Guide.¦Alle zenders hebben een TV-gids.
Bildadresse (https://…)¦Afbeeldingsadres (https://…)
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦Plak het adres van een afbeelding (PNG of JPG). Het logo verschijnt overal op de TV.
Logo des Anbieters¦Logo van de aanbieder
Logo gespeichert¦Logo opgeslagen
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦Geen geldig afbeeldingsadres. Het moet beginnen met http:// of https://.
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦De instellingen van de app op de TV. Wijzigingen gelden meteen.
Eigene XMLTV-Adresse¦Eigen XMLTV-adres
TV-Guide geladen: {0} Sender mit Programm¦TV-gids geladen: {0} zenders met programma
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦Geen geldig adres. Het moet beginnen met http:// of https://.
"""

val DictGuideLinkAr = """
Ohne TV-Guide¦بدون دليل تلفاز
Kein Programm¦لا يوجد برنامج
Sender im TV-Guide suchen¦ابحث عن قناة في دليل التلفاز
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦اختر قناة دليل التلفاز التي يجب أن تعرض هذه القناة برنامجها.
Auswählen¦اختيار
TV-Guide verknüpft¦تم ربط دليل التلفاز
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦تم ربط دليل التلفاز. يُعاد تحميله الآن، وسيظهر البرنامج خلال بضع دقائق.
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦لم يتم تحميل دليل التلفاز بعد. حاول مرة أخرى بعد بضع دقائق.
Alle Sender haben einen TV-Guide.¦جميع القنوات لديها دليل تلفاز.
Bildadresse (https://…)¦عنوان الصورة (https://…)
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦الصق عنوان صورة (PNG أو JPG). يظهر الشعار في كل مكان على التلفاز.
Logo des Anbieters¦شعار المزود
Logo gespeichert¦تم حفظ الشعار
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦عنوان صورة غير صالح. يجب أن يبدأ بـ http:// أو https://.
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦إعدادات التطبيق على التلفاز. تسري التغييرات فورًا.
Eigene XMLTV-Adresse¦عنوان XMLTV خاص
TV-Guide geladen: {0} Sender mit Programm¦تم تحميل دليل التلفاز: {0} قناة لها برنامج
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦عنوان غير صالح. يجب أن يبدأ بـ http:// أو https://.
"""

val DictGuideLinkPl = """
Ohne TV-Guide¦Bez przewodnika TV
Kein Programm¦Brak programu
Sender im TV-Guide suchen¦Szukaj kanału w przewodniku TV
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦Wybierz kanał z przewodnika TV, którego program ma pokazywać ten kanał.
Auswählen¦Wybierz
TV-Guide verknüpft¦Przewodnik TV połączony
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦Przewodnik TV połączony. Wczytuje się ponownie; program pojawi się za kilka minut.
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦Przewodnik TV nie jest jeszcze wczytany. Spróbuj ponownie za kilka minut.
Alle Sender haben einen TV-Guide.¦Wszystkie kanały mają przewodnik TV.
Bildadresse (https://…)¦Adres obrazu (https://…)
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦Wklej adres obrazu (PNG lub JPG). Logo pojawi się wszędzie na telewizorze.
Logo des Anbieters¦Logo dostawcy
Logo gespeichert¦Logo zapisane
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦Nieprawidłowy adres obrazu. Musi zaczynać się od http:// lub https://.
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦Ustawienia aplikacji na telewizorze. Zmiany działają od razu.
Eigene XMLTV-Adresse¦Własny adres XMLTV
TV-Guide geladen: {0} Sender mit Programm¦Przewodnik TV wczytany: {0} kanałów z programem
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦Nieprawidłowy adres. Musi zaczynać się od http:// lub https://.
"""

val DictGuideLinkZh = """
Ohne TV-Guide¦没有电视指南
Kein Programm¦无节目
Sender im TV-Guide suchen¦在电视指南中搜索频道
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦选择此频道要显示其节目的电视指南频道。
Auswählen¦选择
TV-Guide verknüpft¦已关联电视指南
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦已关联电视指南。正在重新加载，节目将在几分钟后显示。
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦电视指南尚未加载。请几分钟后重试。
Alle Sender haben einen TV-Guide.¦所有频道都有电视指南。
Bildadresse (https://…)¦图片地址（https://…）
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦粘贴图片地址（PNG 或 JPG）。该标志会显示在电视上的所有位置。
Logo des Anbieters¦提供商的标志
Logo gespeichert¦标志已保存
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦图片地址无效。必须以 http:// 或 https:// 开头。
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦电视上的应用设置。更改立即生效。
Eigene XMLTV-Adresse¦自定义 XMLTV 地址
TV-Guide geladen: {0} Sender mit Programm¦电视指南已加载：{0} 个频道有节目
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦地址无效。必须以 http:// 或 https:// 开头。
"""

val DictGuideLinkPt = """
Ohne TV-Guide¦Sem guia de TV
Kein Programm¦Sem programação
Sender im TV-Guide suchen¦Procurar um canal no guia de TV
Wähle den Sender aus dem TV-Guide, dessen Programm dieser Sender zeigen soll.¦Escolha o canal do guia de TV cuja programação este canal deve mostrar.
Auswählen¦Escolher
TV-Guide verknüpft¦Guia de TV associado
TV-Guide verknüpft. Er wird neu geladen, das Programm erscheint in ein paar Minuten.¦Guia de TV associado. Está a carregar de novo; a programação aparece dentro de alguns minutos.
Der TV-Guide ist noch nicht geladen. Versuche es in ein paar Minuten noch einmal.¦O guia de TV ainda não carregou. Tente de novo dentro de alguns minutos.
Alle Sender haben einen TV-Guide.¦Todos os canais têm guia de TV.
Bildadresse (https://…)¦Endereço da imagem (https://…)
Füge die Adresse eines Bildes ein (PNG oder JPG). Das Logo erscheint überall auf dem Fernseher.¦Cole o endereço de uma imagem (PNG ou JPG). O logótipo aparece em todo o lado na TV.
Logo des Anbieters¦Logótipo do fornecedor
Logo gespeichert¦Logótipo guardado
Keine gültige Bildadresse. Sie muss mit http:// oder https:// beginnen.¦Endereço de imagem inválido. Tem de começar por http:// ou https://.
Die Einstellungen der App auf dem Fernseher. Änderungen gelten sofort.¦As definições da app na TV. As alterações aplicam-se de imediato.
Eigene XMLTV-Adresse¦Endereço XMLTV próprio
TV-Guide geladen: {0} Sender mit Programm¦Guia de TV carregado: {0} canais com programação
Keine gültige Adresse. Sie muss mit http:// oder https:// beginnen.¦Endereço inválido. Tem de começar por http:// ou https://.
"""
