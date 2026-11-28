package com.ipvio.stream

// TVMS (B-023): texts for hiding and renaming single live channels (TV and phone page).
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian. Dutch, Arabic, Polish, Chinese, Portuguese: own columns below.
// Drafted, not reviewed by a native speaker.
val DictTvms = """
Sender umbenennen …¦Rename channel …¦Kanalı yeniden adlandır …¦Preimenuj kanal …¦Preimenuj kanal …¦Preimenuj kanal …¦Renombrar canal …¦Renommer la chaîne …¦Rinomina canale …
Sender umbenennen¦Rename channel¦Kanalı yeniden adlandır¦Preimenuj kanal¦Preimenuj kanal¦Preimenuj kanal¦Renombrar canal¦Renommer la chaîne¦Rinomina canale
Originalnamen wiederherstellen¦Restore original name¦Orijinal adı geri yükle¦Vrati izvorni naziv¦Vrati izvorni naziv¦Vrati izvorni naziv¦Restaurar nombre original¦Rétablir le nom d'origine¦Ripristina nome originale
Sender ausblenden¦Hide channel¦Kanalı gizle¦Sakrij kanal¦Sakrij kanal¦Sakrij kanal¦Ocultar canal¦Masquer la chaîne¦Nascondi canale
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦Channel hidden. To bring it back: Settings > Genres & categories.¦Kanal gizlendi. Geri getirmek için: Ayarlar > Türler ve kategoriler.¦Kanal sakriven. Vraćanje: Postavke > Žanrovi i kategorije.¦Kanal sakriven. Vraćanje: Postavke > Žanrovi i kategorije.¦Kanal sakriven. Vraćanje: Podešavanja > Žanrovi i kategorije.¦Canal oculto. Para recuperarlo: Ajustes > Géneros y categorías.¦Chaîne masquée. Pour la retrouver : Réglages > Genres et catégories.¦Canale nascosto. Per ripristinarlo: Impostazioni > Generi e categorie.
Ausgeblendete Sender¦Hidden channels¦Gizlenen kanallar¦Sakriveni kanali¦Sakriveni kanali¦Sakriveni kanali¦Canales ocultos¦Chaînes masquées¦Canali nascosti
Umbenannte Sender¦Renamed channels¦Yeniden adlandırılan kanallar¦Preimenovani kanali¦Preimenovani kanali¦Preimenovani kanali¦Canales renombrados¦Chaînes renommées¦Canali rinominati
Keine Sender ausgeblendet.¦No channels hidden.¦Gizlenen kanal yok.¦Nema sakrivenih kanala.¦Nema sakrivenih kanala.¦Nema sakrivenih kanala.¦No hay canales ocultos.¦Aucune chaîne masquée.¦Nessun canale nascosto.
Keine Sender umbenannt.¦No channels renamed.¦Yeniden adlandırılan kanal yok.¦Nema preimenovanih kanala.¦Nema preimenovanih kanala.¦Nema preimenovanih kanala.¦No hay canales renombrados.¦Aucune chaîne renommée.¦Nessun canale rinominato.
Alle einblenden¦Show all¦Hepsini göster¦Prikaži sve¦Prikaži sve¦Prikaži sve¦Mostrar todos¦Tout afficher¦Mostra tutti
Originalnamen¦Original name¦Orijinal ad¦Izvorni naziv¦Izvorni naziv¦Izvorni naziv¦Nombre original¦Nom d'origine¦Nome originale
Originalname¦Original name¦Orijinal ad¦Izvorni naziv¦Izvorni naziv¦Izvorni naziv¦Nombre original¦Nom d'origine¦Nome originale
Nicht in der geladenen Playlist¦Not in the loaded playlist¦Yüklenen listede yok¦Nije u učitanoj listi¦Nije u učitanom popisu¦Nije u učitanoj listi¦No está en la lista cargada¦Absente de la playlist chargée¦Non presente nella playlist caricata
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦Hide single channels in Live TV: hold OK on a channel > “Hide channel”. You can rename a channel there too. Bring them back here.¦Tek tek kanalları Canlı TV'de gizlersin: bir kanalda OK'a basılı tut > “Kanalı gizle”. Orada kanalı yeniden adlandırabilirsin de. Buradan geri getirirsin.¦Pojedinačne kanale skrivaš u Live TV: drži OK na kanalu > „Sakrij kanal“. Tamo kanal možeš i preimenovati. Ovdje ih vraćaš.¦Pojedinačne kanale skrivaš u Live TV: drži OK na kanalu > „Sakrij kanal“. Tamo kanal možeš i preimenovati. Ovdje ih vraćaš.¦Pojedinačne kanale skrivaš u Live TV: drži OK na kanalu > „Sakrij kanal“. Tamo kanal možeš i da preimenuješ. Ovde ih vraćaš.¦Oculta canales sueltos en TV en directo: mantén OK en un canal > “Ocultar canal”. Allí también puedes renombrarlo. Aquí los recuperas.¦Masque des chaînes une par une dans la TV en direct : maintiens OK sur une chaîne > « Masquer la chaîne ». Tu peux aussi la renommer là. Tu les retrouves ici.¦Nascondi singoli canali in TV in diretta: tieni premuto OK su un canale > “Nascondi canale”. Lì puoi anche rinominarlo. Qui li ripristini.
Sender ausblenden und umbenennen¦Hide and rename channels¦Kanalları gizle ve yeniden adlandır¦Sakrij i preimenuj kanale¦Sakrij i preimenuj kanale¦Sakrij i preimenuj kanale¦Ocultar y renombrar canales¦Masquer et renommer des chaînes¦Nascondi e rinomina canali
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦Search for a channel or open a category under “Live TV categories”. Hidden and renamed channels are listed here.¦Bir kanal ara veya “Canlı TV kategorileri” altında bir kategori aç. Gizlenen ve yeniden adlandırılan kanallar burada.¦Potraži kanal ili otvori kategoriju pod „Live TV kategorije“. Sakriveni i preimenovani kanali su ovdje.¦Potraži kanal ili otvori kategoriju pod „Live TV kategorije“. Sakriveni i preimenovani kanali su ovdje.¦Potraži kanal ili otvori kategoriju pod „Live TV kategorije“. Sakriveni i preimenovani kanali su ovde.¦Busca un canal o abre una categoría en “Categorías de TV en directo”. Aquí están los canales ocultos y renombrados.¦Cherche une chaîne ou ouvre une catégorie dans « Catégories TV en direct ». Les chaînes masquées et renommées sont ici.¦Cerca un canale o apri una categoria in “Categorie TV in diretta”. Qui trovi i canali nascosti e rinominati.
"""

val DictTvmsNl = """
Sender umbenennen …¦Zender hernoemen …
Sender umbenennen¦Zender hernoemen
Originalnamen wiederherstellen¦Oorspronkelijke naam terugzetten
Sender ausblenden¦Zender verbergen
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦Zender verborgen. Terughalen: Instellingen > Genres & categorieën.
Ausgeblendete Sender¦Verborgen zenders
Umbenannte Sender¦Hernoemde zenders
Keine Sender ausgeblendet.¦Geen zenders verborgen.
Keine Sender umbenannt.¦Geen zenders hernoemd.
Alle einblenden¦Alles tonen
Originalnamen¦Oorspronkelijke naam
Originalname¦Oorspronkelijke naam
Nicht in der geladenen Playlist¦Niet in de geladen playlist
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦Losse zenders verberg je in Live TV: houd OK ingedrukt op een zender > „Zender verbergen”. Daar kun je een zender ook hernoemen. Hier haal je ze terug.
Sender ausblenden und umbenennen¦Zenders verbergen en hernoemen
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦Zoek een zender of open een categorie onder „Live TV-categorieën”. Verborgen en hernoemde zenders staan hier.
"""

val DictTvmsAr = """
Sender umbenennen …¦إعادة تسمية القناة …
Sender umbenennen¦إعادة تسمية القناة
Originalnamen wiederherstellen¦استعادة الاسم الأصلي
Sender ausblenden¦إخفاء القناة
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦تم إخفاء القناة. لاستعادتها: الإعدادات > الأنواع والفئات.
Ausgeblendete Sender¦القنوات المخفية
Umbenannte Sender¦القنوات المعاد تسميتها
Keine Sender ausgeblendet.¦لا توجد قنوات مخفية.
Keine Sender umbenannt.¦لا توجد قنوات معاد تسميتها.
Alle einblenden¦إظهار الكل
Originalnamen¦الاسم الأصلي
Originalname¦الاسم الأصلي
Nicht in der geladenen Playlist¦غير موجودة في القائمة المحمّلة
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦لإخفاء قناة واحدة في البث المباشر: اضغط مطولًا على OK فوق القناة > «إخفاء القناة». يمكنك هناك أيضًا إعادة تسميتها. ومن هنا تستعيدها.
Sender ausblenden und umbenennen¦إخفاء القنوات وإعادة تسميتها
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦ابحث عن قناة أو افتح فئة ضمن «فئات البث المباشر». القنوات المخفية والمعاد تسميتها تظهر هنا.
"""

val DictTvmsPl = """
Sender umbenennen …¦Zmień nazwę kanału …
Sender umbenennen¦Zmień nazwę kanału
Originalnamen wiederherstellen¦Przywróć oryginalną nazwę
Sender ausblenden¦Ukryj kanał
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦Kanał ukryty. Przywracanie: Ustawienia > Gatunki i kategorie.
Ausgeblendete Sender¦Ukryte kanały
Umbenannte Sender¦Kanały ze zmienioną nazwą
Keine Sender ausgeblendet.¦Brak ukrytych kanałów.
Keine Sender umbenannt.¦Brak kanałów ze zmienioną nazwą.
Alle einblenden¦Pokaż wszystkie
Originalnamen¦Oryginalna nazwa
Originalname¦Oryginalna nazwa
Nicht in der geladenen Playlist¦Brak w załadowanej playliście
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦Pojedyncze kanały ukrywasz w TV na żywo: przytrzymaj OK na kanale > „Ukryj kanał”. Tam możesz też zmienić jego nazwę. Tutaj je przywracasz.
Sender ausblenden und umbenennen¦Ukryj kanały i zmień ich nazwy
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦Wyszukaj kanał lub otwórz kategorię w „Kategorie TV na żywo”. Tu są ukryte kanały i kanały ze zmienioną nazwą.
"""

val DictTvmsZh = """
Sender umbenennen …¦重命名频道 …
Sender umbenennen¦重命名频道
Originalnamen wiederherstellen¦恢复原始名称
Sender ausblenden¦隐藏频道
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦频道已隐藏。恢复：设置 > 类型与分类。
Ausgeblendete Sender¦已隐藏的频道
Umbenannte Sender¦已重命名的频道
Keine Sender ausgeblendet.¦没有隐藏的频道。
Keine Sender umbenannt.¦没有重命名的频道。
Alle einblenden¦全部显示
Originalnamen¦原始名称
Originalname¦原始名称
Nicht in der geladenen Playlist¦不在已加载的播放列表中
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦在直播电视中隐藏单个频道：在频道上长按 OK > “隐藏频道”。在那里也可以重命名频道。在这里恢复它们。
Sender ausblenden und umbenennen¦隐藏和重命名频道
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦搜索频道，或在“直播电视分类”中打开一个分类。已隐藏和已重命名的频道列在这里。
"""

val DictTvmsPt = """
Sender umbenennen …¦Renomear canal …
Sender umbenennen¦Renomear canal
Originalnamen wiederherstellen¦Restaurar nome original
Sender ausblenden¦Ocultar canal
Sender ausgeblendet. Zurückholen: Einstellungen > Genres & Kategorien.¦Canal oculto. Para recuperar: Configurações > Gêneros e categorias.
Ausgeblendete Sender¦Canais ocultos
Umbenannte Sender¦Canais renomeados
Keine Sender ausgeblendet.¦Nenhum canal oculto.
Keine Sender umbenannt.¦Nenhum canal renomeado.
Alle einblenden¦Mostrar todos
Originalnamen¦Nome original
Originalname¦Nome original
Nicht in der geladenen Playlist¦Não está na playlist carregada
Einzelne Sender blendest du in Live-TV aus: OK auf einem Sender gedrückt halten > „Sender ausblenden“. Dort kannst du einen Sender auch umbenennen. Hier holst du sie zurück.¦Oculte canais individuais na TV ao vivo: segure OK num canal > “Ocultar canal”. Ali também pode renomeá-lo. Aqui você os recupera.
Sender ausblenden und umbenennen¦Ocultar e renomear canais
Suche einen Sender oder öffne unter „Live-TV-Kategorien“ eine Kategorie. Ausgeblendete und umbenannte Sender stehen hier.¦Pesquise um canal ou abra uma categoria em “Categorias de TV ao vivo”. Os canais ocultos e renomeados aparecem aqui.
"""
