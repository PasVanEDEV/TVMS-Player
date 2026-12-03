package com.ipvio.stream

// TVMS (B-052): language question on large playlists, a selection far above the memory budget is refused.
// B-053: diagnostics row with the last stop for memory.
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictMemoryFit = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦Too large for this device. Choose fewer languages or "Live TV only".¦Bu cihaz için çok büyük. Daha az dil seçin veya "Yalnızca canlı TV".¦Preveliko za ovaj uređaj. Odaberi manje jezika ili "Samo live TV".¦Preveliko za ovaj uređaj. Odaberi manje jezika ili "Samo live TV".¦Preveliko za ovaj uređaj. Izaberi manje jezika ili "Samo live TV".¦Demasiado grande para este dispositivo. Elige menos idiomas o "Solo TV en directo".¦Trop volumineux pour cet appareil. Choisissez moins de langues ou « TV en direct uniquement ».¦Troppo grande per questo dispositivo. Scegli meno lingue o "Solo TV in diretta".
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦Too large for this device. Choose fewer languages.¦Bu cihaz için çok büyük. Daha az dil seçin.¦Preveliko za ovaj uređaj. Odaberi manje jezika.¦Preveliko za ovaj uređaj. Odaberi manje jezika.¦Preveliko za ovaj uređaj. Izaberi manje jezika.¦Demasiado grande para este dispositivo. Elige menos idiomas.¦Trop volumineux pour cet appareil. Choisissez moins de langues.¦Troppo grande per questo dispositivo. Scegli meno lingue.
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦Everything together is too large for this device. Choose the languages you speak.¦Hepsi birlikte bu cihaz için çok büyük. Konuştuğunuz dilleri seçin.¦Sve zajedno je preveliko za ovaj uređaj. Odaberi jezike koje govoriš.¦Sve zajedno je preveliko za ovaj uređaj. Odaberi jezike koje govoriš.¦Sve zajedno je preveliko za ovaj uređaj. Izaberi jezike koje govoriš.¦Todo junto es demasiado grande para este dispositivo. Elige los idiomas que hablas.¦L'ensemble est trop volumineux pour cet appareil. Choisissez les langues que vous parlez.¦Tutto insieme è troppo grande per questo dispositivo. Scegli le lingue che parli.
Letzter Speicher-Stopp¦Last memory stop¦Son bellek durdurması¦Posljednji prekid zbog memorije¦Posljednji prekid zbog memorije¦Poslednji prekid zbog memorije¦Última parada por memoria¦Dernier arrêt mémoire¦Ultimo arresto per memoria
"""

val DictMemoryFitNl = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦Te groot voor dit apparaat. Kies minder talen of "Alleen live-tv".
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦Te groot voor dit apparaat. Kies minder talen.
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦Alles samen is te groot voor dit apparaat. Kies de talen die je spreekt.
Letzter Speicher-Stopp¦Laatste geheugenstop
"""

val DictMemoryFitAr = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦كبير جدًا لهذا الجهاز. اختر لغات أقل أو "البث المباشر فقط".
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦كبير جدًا لهذا الجهاز. اختر لغات أقل.
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦المحتوى كله كبير جدًا لهذا الجهاز. اختر اللغات التي تتحدثها.
Letzter Speicher-Stopp¦آخر توقف بسبب الذاكرة
"""

val DictMemoryFitPl = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦Za dużo jak na to urządzenie. Wybierz mniej języków lub „Tylko TV na żywo”.
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦Za dużo jak na to urządzenie. Wybierz mniej języków.
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦Wszystko razem to za dużo jak na to urządzenie. Wybierz języki, którymi mówisz.
Letzter Speicher-Stopp¦Ostatnie zatrzymanie z powodu pamięci
"""

val DictMemoryFitZh = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦对本设备来说过大。请少选几种语言，或选择“仅直播电视”。
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦对本设备来说过大。请少选几种语言。
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦全部内容对本设备来说过大。请选择你会说的语言。
Letzter Speicher-Stopp¦上次因内存停止
"""

val DictMemoryFitPt = """
Zu groß für dieses Gerät. Wähle weniger Sprachen oder „Nur Live TV“.¦Demasiado grande para este aparelho. Escolhe menos idiomas ou "Só TV em direto".
Zu groß für dieses Gerät. Wähle weniger Sprachen.¦Demasiado grande para este aparelho. Escolhe menos idiomas.
Alles zusammen ist zu groß für dieses Gerät. Wähle die Sprachen, die du sprichst.¦Tudo junto é demasiado grande para este aparelho. Escolhe os idiomas que falas.
Letzter Speicher-Stopp¦Última paragem por memória
"""
