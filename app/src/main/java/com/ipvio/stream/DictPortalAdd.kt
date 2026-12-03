package com.ipvio.stream

// TVMS (B-046, B-047): portal texts for the state of playlists added from the portal (waiting, loading, outcome)
// for deselecting all categories, and the "TV is busy" answer (B-050).
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictPortalAdd = """
Wartet, bis die laufende Ladung fertig ist: {0}¦Waiting until the current load is finished: {0}¦Devam eden yükleme bitene kadar bekliyor: {0}¦Čeka dok se trenutno učitavanje ne završi: {0}¦Čeka dok se trenutno učitavanje ne završi: {0}¦Čeka dok se trenutno učitavanje ne završi: {0}¦Esperando a que termine la carga actual: {0}¦En attente de la fin du chargement en cours : {0}¦In attesa che finisca il caricamento in corso: {0}
Wird auf dem Fernseher geladen: {0}¦Loading on the TV: {0}¦TV'de yükleniyor: {0}¦Učitava se na TV-u: {0}¦Učitava se na TV-u: {0}¦Učitava se na TV-u: {0}¦Cargando en la TV: {0}¦Chargement sur la TV : {0}¦Caricamento sulla TV: {0}
Der Fernseher lädt gerade eine Playlist.¦The TV is loading a playlist.¦TV şu anda bir oynatma listesi yüklüyor.¦TV trenutno učitava playlistu.¦TV trenutno učitava playlistu.¦TV trenutno učitava plejlistu.¦La TV está cargando una lista.¦La TV charge une playlist.¦La TV sta caricando una playlist.
Hinzugefügt: {0}¦Added: {0}¦Eklendi: {0}¦Dodano: {0}¦Dodano: {0}¦Dodato: {0}¦Añadida: {0}¦Ajoutée : {0}¦Aggiunta: {0}
Nicht hinzugefügt: {0}¦Not added: {0}¦Eklenmedi: {0}¦Nije dodano: {0}¦Nije dodano: {0}¦Nije dodato: {0}¦No añadida: {0}¦Non ajoutée : {0}¦Non aggiunta: {0}
Alle abwählen¦Deselect all¦Tüm seçimi kaldır¦Poništi sve¦Poništi sve¦Poništi sve¦Deseleccionar todo¦Tout désélectionner¦Deseleziona tutto
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦The TV is loading a playlist. Try again in a moment.¦TV şu anda bir oynatma listesi yüklüyor. Birazdan tekrar deneyin.¦TV trenutno učitava playlistu. Pokušaj ponovo za trenutak.¦TV trenutno učitava playlistu. Pokušaj ponovno za trenutak.¦TV trenutno učitava plejlistu. Pokušaj ponovo za trenutak.¦La TV está cargando una lista. Inténtalo de nuevo en un momento.¦La TV charge une playlist. Réessayez dans un instant.¦La TV sta caricando una playlist. Riprova tra un attimo.
"""

val DictPortalAddNl = """
Wartet, bis die laufende Ladung fertig ist: {0}¦Wacht tot het huidige laden klaar is: {0}
Wird auf dem Fernseher geladen: {0}¦Wordt op de TV geladen: {0}
Der Fernseher lädt gerade eine Playlist.¦De TV laadt nu een playlist.
Hinzugefügt: {0}¦Toegevoegd: {0}
Nicht hinzugefügt: {0}¦Niet toegevoegd: {0}
Alle abwählen¦Alles deselecteren
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦De TV laadt nu een playlist. Probeer het zo opnieuw.
"""

val DictPortalAddAr = """
Wartet, bis die laufende Ladung fertig ist: {0}¦بانتظار انتهاء التحميل الجاري: {0}
Wird auf dem Fernseher geladen: {0}¦جارٍ التحميل على التلفاز: {0}
Der Fernseher lädt gerade eine Playlist.¦التلفاز يحمّل قائمة تشغيل الآن.
Hinzugefügt: {0}¦تمت الإضافة: {0}
Nicht hinzugefügt: {0}¦لم تتم الإضافة: {0}
Alle abwählen¦إلغاء تحديد الكل
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦التلفاز يحمّل قائمة تشغيل الآن. حاول مرة أخرى بعد لحظات.
"""

val DictPortalAddPl = """
Wartet, bis die laufende Ladung fertig ist: {0}¦Czeka na zakończenie bieżącego wczytywania: {0}
Wird auf dem Fernseher geladen: {0}¦Wczytywanie na TV: {0}
Der Fernseher lädt gerade eine Playlist.¦TV wczytuje teraz playlistę.
Hinzugefügt: {0}¦Dodano: {0}
Nicht hinzugefügt: {0}¦Nie dodano: {0}
Alle abwählen¦Odznacz wszystko
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦TV wczytuje teraz playlistę. Spróbuj ponownie za chwilę.
"""

val DictPortalAddZh = """
Wartet, bis die laufende Ladung fertig ist: {0}¦等待当前加载完成：{0}
Wird auf dem Fernseher geladen: {0}¦正在电视上加载：{0}
Der Fernseher lädt gerade eine Playlist.¦电视正在加载播放列表。
Hinzugefügt: {0}¦已添加：{0}
Nicht hinzugefügt: {0}¦未添加：{0}
Alle abwählen¦全部取消选择
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦电视正在加载播放列表。请稍后再试。
"""

val DictPortalAddPt = """
Wartet, bis die laufende Ladung fertig ist: {0}¦A aguardar o fim do carregamento atual: {0}
Wird auf dem Fernseher geladen: {0}¦A carregar na TV: {0}
Der Fernseher lädt gerade eine Playlist.¦A TV está a carregar uma lista.
Hinzugefügt: {0}¦Adicionada: {0}
Nicht hinzugefügt: {0}¦Não adicionada: {0}
Alle abwählen¦Desmarcar tudo
Der Fernseher lädt gerade eine Playlist. Versuche es gleich noch einmal.¦A TV está a carregar uma lista. Tenta novamente daqui a pouco.
"""
