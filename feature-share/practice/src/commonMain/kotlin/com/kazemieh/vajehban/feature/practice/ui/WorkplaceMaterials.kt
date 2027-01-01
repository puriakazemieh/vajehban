package com.kazemieh.vajehban.feature.practice.ui

internal enum class WorkplaceMaterialKind { Dialogue, Document, RolePlay }

internal data class WorkplaceMaterial(
    val kind: WorkplaceMaterialKind,
    val titleFa: String,
    val lines: List<String>,
)

private val workplaceMaterialsSource = """
    @work_it
    D|شناسه خطا|Wann erscheint die Fehlermeldung?|Erst wenn ich den Bericht als PDF speichere.
    D|محیط بازتولید|Können Sie den Fehler mit einem anderen Browser nachstellen?|Mit Firefox geht es, mit Chrome bricht der Export ab.
    D|گزارش بدون اطلاعات شخصی|Brauchen Sie einen Screenshot mit der Kundennummer?|Bitte schwärzen Sie alle Kundendaten vorher.
    D|بازنشانی رمز|Mein Konto ist nach drei Versuchen gesperrt.|Ich schicke Ihnen den offiziellen Link zum Zurücksetzen.
    D|وضعیت اختلال|Ist nur mein Arbeitsplatz betroffen?|Die Störung wurde auch aus dem zweiten Stock gemeldet.
    D|تغییر زمان نگهداری|Können wir die Wartung auf Donnerstag verschieben?|Ja, nach achtzehn Uhr ist das System kaum belegt.
    D|راه‌حل موقت|Wie kann ich die Rechnung heute trotzdem drucken?|Exportieren Sie sie zunächst als Bild.
    D|ارجاع درخواست|Können Sie das Ticket an das Netzteam weiterleiten?|Ja, ich ergänze noch die Uhrzeit des Ausfalls.
    D|تأیید رفع مشکل|Lässt sich die Datei jetzt wieder öffnen?|Ja, auch ältere Dateien werden korrekt angezeigt.
    D|اطلاع درباره نسخه|Soll ich die neue Version gleich auf allen Geräten installieren?|Erst nach dem Test auf dem Ersatzgerät.
    F|ثبت خطا|Ticket 214. Der PDF-Export stoppt bei Seite 3. Der Fehler tritt nur in Chrome auf. Ein Test ohne Kundendaten ist möglich.
    F|اطلاع نگهداری|Am Donnerstag ist die Ablage zwischen 18 und 19 Uhr nicht erreichbar. Bitte speichern Sie Ihre Arbeit spätestens um 17:55 Uhr.
    F|گزارش شبکه|Seit 10:12 Uhr können Geräte im zweiten Stock keine Verbindung aufbauen. Das Erdgeschoss arbeitet normal.
    F|تحویل به تیم دوم|Bitte prüfen Sie Ticket 214. Der Anhang enthält ein anonymisiertes Beispiel und die genaue Uhrzeit.
    F|بستن درخواست|Der Export wurde mit drei Dateien erneut geprüft. Alle drei öffnen sich. Wir schließen den Vorgang heute.
    R|گزارش عیب فروش|Beschreiben Sie den Auslöser, die Uhrzeit und einen Test ohne Kundendaten.|کاربر و پشتیبان نقش‌ها را تقسیم کنند و درباره اقدام بعدی توافق کنند.
    R|تغییر نگهداری|Handeln Sie ein Zeitfenster aus und fassen Sie die Ausfallzeit zusammen.|یکی از طرفین با زمان اولیه مخالف است و دلیل کاری می‌آورد.
    @work_logistics
    D|مغایرت تعداد|Auf dem Lieferschein stehen zwölf Kartons. Wo ist der letzte?|Ich zähle noch einmal am Tor.
    D|بسته آسیب‌دیده|Eine Kiste hat einen Riss. Soll ich sie einlagern?|Nein, bitte stellen Sie sie zur Klärung beiseite.
    D|نشانی نادرست|Das Etikett nennt die alte Lieferadresse.|Ich drucke das Etikett mit der neuen Adresse.
    D|کالای جابه‌جا|Im Fach B4 liegen Schrauben statt Muttern.|Dann prüfen wir zuerst die beiden Artikelnummern.
    D|تأخیر راننده|Der Fahrer kommt eine Stunde später.|Sagen Sie bitte der Schichtleitung Bescheid.
    D|امضای دریافت|Kann ich die Annahme schon bestätigen?|Erst nachdem Stückzahl und Zustand geprüft sind.
    D|موجودی موقت|Die Bestandsaufnahme ist in Gang. Darf ich ein Stück entnehmen?|Ja, aber bitte tragen Sie die Entnahme sofort ein.
    D|بار آماده ارسال|Ist die Sendung für Bremen schon abgeholt worden?|Nein, sie steht fertig neben Tor zwei.
    D|سفارش برگشتی|Der Kunde hat die Ware zurückgeschickt.|Prüfen Sie bitte, ob eine Rücksendenummer beiliegt.
    D|انبارداری|Wo lagern wir die leeren Paletten?|Auf der markierten Fläche neben dem Warenausgang.
    F|رسید تحویل|Lieferschein 391. Erwartet: 12 Kartons. Gezählt: 11. Die Abweichung wurde am Tor notiert.
    F|گزارش آسیب|Eine Kiste am Tor 2 ist außen eingerissen. Die Kiste bleibt auf der Klärfläche. Fotos liegen der Meldung bei.
    F|ثبت موجودی|Fach B4: 32 Packungen. Zwei Packungen wurden nach der Zählung entnommen. Neuer Bestand: 30.
    F|اطلاعیه تأخیر|Die Anlieferung für Tor 1 ist jetzt für 15 Uhr geplant. Eine Kollegin übernimmt die Kontrolle.
    F|برگه مرجوعی|Rücksendung 58. Lieferung vollständig, Originalverpackung geöffnet. Die weitere Bearbeitung erfolgt nach der Prüfung.
    R|دریافت با کسری|Zählen Sie die Kartons, nennen Sie die Abweichung und halten Sie die nächste Maßnahme fest.|راننده برای امضای فوری عجله دارد.
    R|اصلاح نشانی|Nennen Sie die richtige Lieferadresse, kontrollieren Sie das Etikett und bestätigen Sie den Versand.|همکار نشانی قبلی را در دست دارد و شماره پلاک را دوباره می‌پرسد.
    @work_building
    D|نقشه تازه|Arbeiten wir nach dem Plan von Montag?|Nein, heute gilt die Ausgabe vom Mittwoch.
    D|تحویل ابزار|Wo bekomme ich das Messgerät für Raum drei?|An der Werkzeugausgabe. Nennen Sie bitte die Gerätenummer.
    D|زمان جلسه|Wann beginnt die Baustellenbesprechung?|Um sieben Uhr im Baucontainer.
    D|ورود بازدیدکننده|Der Besucher steht schon am Tor.|Ich hole ihn ab und zeige ihm den Treffpunkt.
    D|مسیر بسته|Der Zugang über den Hof ist heute gesperrt.|Benutzen wir dann den Eingang an der Straße?
    D|تحویل مصالح|Die Lieferung ist für morgen angemeldet.|Sagen Sie dem Fahrer bitte, an welchem Tor er warten soll.
    D|گزارش خطا|Die Nummer am Raum passt nicht zum Plan.|Melden Sie die Abweichung zuerst der Bauleitung.
    D|لباس کار|Die neue Schutzjacke ist zu groß.|An der Ausgabe ist noch Größe M verfügbar.
    D|هماهنگی شیفت|Bin ich morgen wieder im ersten Stock eingeplant?|Morgen beginnen Sie im Erdgeschoss.
    D|تحویل کار|Ist die Kontrolle in Raum fünf abgeschlossen?|Ja. Nur die Fotos fehlen noch im Protokoll.
    F|نسخه نقشه|Planstand Mittwoch, 9 Uhr. Ältere Ausdrucke bitte abgeben. Änderungen werden in der Besprechung erläutert.
    F|اطلاع مسیر|Heute bleibt der Hofzugang geschlossen. Treffpunkt für Besucher ist der Eingang an der Straße.
    F|تحویل ابزار|Messgerät 17 wurde um 8 Uhr ausgegeben. Geplante Rückgabe: 14 Uhr an der Werkzeugausgabe.
    F|زمان جلسه|Besprechung um 7 Uhr im Baucontainer. Themen: Planstand, Anlieferung und Zuständigkeiten.
    F|یادداشت تحویل|Raum 5 ist kontrolliert. Fotos fehlen. Die Frühschicht ergänzt sie im Protokoll.
    R|گزارش اختلاف نقشه|Beschreiben Sie genau, an welcher Stelle Plan und Raumnummer abweichen.|همکار راه‌حل فوری پیشنهاد می‌دهد و شما ابتدا مسئول هماهنگی را مشخص می‌کنید.
    R|هماهنگی ورود|Erklären Sie einem Besucher den Treffpunkt und die Änderung des Zugangs.|طرف مقابل مسیر را بازگو کند و زمان حضور را تأیید کند.
    @work_hospitality
    D|رزرو دیرهنگام|Ich reise erst nach Mitternacht an.|Wir hinterlegen Ihre Karte an der Rezeption.
    D|اتاق آماده نیست|Kann ich schon aufs Zimmer?|Es wird noch gereinigt. Wir geben Ihnen gegen vierzehn Uhr Bescheid.
    D|نگهداری بار|Kann ich meinen Koffer bis zum Abend hierlassen?|Ja, im Gepäckraum neben der Rezeption.
    D|تماس بیدارباش|Würden Sie mich morgen um sechs wecken?|Gern, ich trage den Weckruf für Zimmer zwölf ein.
    D|اتاق آرام|Mein Zimmer liegt direkt an der Straße.|Ein ruhigeres Zimmer zum Hof wäre frei.
    D|گم شدن کارت|Ich finde meine Zimmerkarte nicht mehr.|Zeigen Sie mir bitte Ihren Ausweis, dann sperre ich die alte Karte.
    D|صورتحساب شرکت|Können Sie die Rechnung auf meine Firma ausstellen?|Ja, geben Sie mir bitte die Firmenanschrift.
    D|وعده صبحانه|Bis wann gibt es sonntags Frühstück?|Am Sonntag bis elf Uhr.
    D|اختلاف تاریخ رزرو|Meine Bestätigung nennt die Nacht von Freitag auf Samstag.|Ich prüfe das Datum und kläre, ob Samstag noch frei ist.
    D|تماس بعد از خروج|Ich habe mein Ladegerät im Zimmer vergessen.|Wir fragen die Reinigung und rufen Sie zurück.
    F|اطلاع ورود|Anreise für Zimmer 12 erst nach 24 Uhr. Die Nachtbesetzung erhält die Nachricht vor Schichtwechsel.
    F|برگه نگهداری بار|Gepäckmarke 37. Ein schwarzer Koffer. Abholung heute bis 21 Uhr an der Rezeption.
    F|ساعت صبحانه|Frühstück: Montag bis Freitag von 7 bis 10 Uhr, Samstag und Sonntag bis 11 Uhr.
    F|درخواست اتاق آرام|Gast aus Zimmer 12 möchte zum Hof wechseln. Zimmer 18 ist ab 16 Uhr frei.
    F|ثبت وسیله جامانده|Ein schwarzes Ladegerät wurde in Zimmer 18 gefunden. Es liegt bis zur Rückmeldung im Fundfach.
    R|حل مشکل رزرو|Klären Sie das Datum, prüfen Sie ein freies Zimmer und bestätigen Sie den vereinbarten Preis.|مهمان یک تاریخ اشتباه خوانده و رسید خود را دارد.
    R|درخواست اتاق ساکت|Beschreiben Sie das Lärmproblem und vereinbaren Sie einen Zimmerwechsel samt Uhrzeit.|پذیرش یک جایگزین ارائه می‌دهد و زمان آمادگی اتاق را روشن می‌کند.
    @work_office
    D|جابه‌جایی جلسه|Können wir den Termin auf vierzehn Uhr legen?|Ab vierzehn Uhr dreißig sind tatsächlich alle frei.
    D|ثبت تصمیم|Hast du die Aufgaben ins Protokoll geschrieben?|Ja, für jede Aufgabe steht auch eine Frist dabei.
    D|مسئول پرونده|Wer ist für die Bestellung zuständig?|Frag Nora. Sie betreut den Vorgang seit Dienstag.
    D|یادآوری بدون تنش|Darf ich an die fehlende Rückmeldung erinnern?|Ja, erwähne bitte, dass wir bis Freitag planen müssen.
    D|فایل قدیمی|Mir liegt nur die alte Fassung vor.|Die aktuelle liegt unter Protokolle, mit dem heutigen Datum.
    D|هم‌زمانی دو جلسه|Der Besprechungsraum ist schon gebucht.|Im kleinen Raum neben der Küche ist Platz für sechs Personen.
    D|اصلاح یادداشت|Im Protokoll steht Donnerstag statt Mittwoch.|Danke für den Hinweis, ich bestätige die Korrektur schriftlich.
    D|پیگیری هفتگی|Wann nehmen wir den Vorgang wieder auf?|Am nächsten Montag, sobald die Übersicht vorliegt.
    D|تقسیم کار|Kannst du die Zahlen prüfen, während ich die Folien erstelle?|Ja, ich schicke dir die geprüfte Liste bis zwölf Uhr.
    D|تحویل و غیبت|Ich bin morgen nicht im Büro.|Schick mir bitte eine kurze Übersicht über offene Aufgaben.
    F|دعوت جلسه|Termin Mittwoch um 14:30 Uhr. Kleiner Besprechungsraum. Bitte die aktuelle Übersicht mitbringen.
    F|صورت‌جلسه|Beschluss: Wir prüfen zuerst die Kosten. Nora liefert die Zahlen am Freitag. Danach folgt die Freigabe.
    F|یادداشت پیگیری|Vorgang 56 am Montag wieder vorlegen. Vorher auf die Übersicht der Kosten warten.
    F|تصحیح فایل|Bitte verwenden Sie die Fassung vom Mittwoch. In der früheren Fassung stand das falsche Sitzungsdatum.
    F|برگه تحویل کار|Donnerstag: Rückmeldung von Nora offen. Die Folien sind fertig und liegen im Projektordner.
    R|هماهنگی قرار|Schlagen Sie zwei Uhrzeiten vor und bestätigen Sie Raum und Termin schriftlich.|همکار فقط یکی از زمان‌ها را می‌پذیرد.
    R|تقسیم مسئولیت|Verteilen Sie zwei Aufgaben, nennen Sie Fristen und fassen Sie den Beschluss zusammen.|نقش دبیر و همکار را عوض کنید و دوباره تمرین کنید.
    @work_sales
    D|رسید مرجوعی|Ich möchte den Artikel zurückgeben.|Darf ich bitte den Kaufbeleg sehen?
    D|تحویل ناقص|In meinem Paket fehlt ein Teil.|Nennen Sie mir bitte die Auftragsnummer.
    D|تفاوت رنگ|Ich habe Blau bestellt, aber Schwarz bekommen.|Ich prüfe, ob wir Blau nachliefern können.
    D|وضعیت بازپرداخت|Wann wird der Betrag zurückgezahlt?|Ich sehe nach, wann die Rückerstattung veranlasst wurde.
    D|تعویض اندازه|Kann ich diese Jacke gegen eine größere tauschen?|Ich prüfe zuerst, ob die gewünschte Größe vorrätig ist.
    D|گزارش آسیب|Die Lampe kam mit beschädigtem Schirm an.|Bitte beschreiben Sie den Schaden und schicken Sie ein Foto.
    D|غلط در شماره سفارش|Die Nummer auf dem Beleg stimmt nicht.|Lesen Sie mir bitte die Nummer aus Ihrer Bestätigung vor.
    D|راه تماس|Soll ich noch einmal anrufen?|Nein, wir senden Ihnen morgen eine E-Mail mit dem Ergebnis.
    D|تحویل جایگزین|Wird die Ersatzlieferung an dieselbe Adresse gehen?|Ja, sofern Sie uns keine neue Adresse mitteilen.
    D|ثبت درخواست مشتری|Können Sie mir die Reklamation schriftlich bestätigen?|Ja, in der E-Mail steht auch Ihre Vorgangsnummer.
    F|برگه اعتراض|Auftrag 240. Ein Teil der Bestellung fehlt. Der Kunde hat die Bestätigung per E-Mail vorgelegt.
    F|تأیید بازپرداخت|Die Rückerstattung für Vorgang 57 wurde heute veranlasst. Der Beleg liegt dieser Nachricht bei.
    F|برگه تعویض|Größe M wird gegen L getauscht. Der Beleg wurde geprüft. Abholung am Donnerstag.
    F|خبر ارسال جایگزین|Wir senden den blauen Artikel nächste Woche an die bestätigte Lieferadresse.
    F|پیگیری تماس|Bitte den Kunden zu Vorgang 57 bis 16 Uhr zurückrufen. Gewünscht ist eine schriftliche Rückmeldung.
    R|مدیریت اعتراض|Fragen Sie nach der Auftragsnummer, fassen Sie das Problem zusammen und vereinbaren Sie eine Rückmeldung.|مشتری نمی‌خواهد مشکل خود را برای نفر سوم دوباره شرح دهد.
    R|تعویض یا انتظار|Erklären Sie zwei Möglichkeiten und bestätigen Sie die Wahl des Kunden.|کالای هم‌رنگ فعلاً موجود نیست. طرف مقابل اولویت زمان یا رنگ را بیان می‌کند.
    @work_kitchen
    D|هماهنگی سفارش|Zu welchem Tisch gehört dieser Bestellzettel?|Zu Tisch sechs. Es sind zwei kleine Portionen.
    D|ثبت مواد اولیه|Wo steht, ob das Gericht Milch enthält?|In der Zutatenliste. Bitte prüfe die aktuelle Fassung.
    D|مرور سفارش ویژه|Ein Gast fragt nach einer Zutat, die nicht in der Liste steht.|Bitte frag in der Küche nach und sag, wenn wir es nicht sicher wissen.
    D|موجودی سبزی|Reicht die vorbereitete Petersilie für den Abend?|Für etwa zehn Portionen. Danach brauchen wir Nachschub.
    D|تحویل شیفت|Welche Bestellung ist noch offen?|Tisch drei wartet noch auf eine Suppe.
    D|تغییر تعداد|Aus zwei Portionen sind drei geworden.|Dann ändere ich den Bestellzettel und informiere die Ausgabe.
    D|زمان آماده شدن|Wie lange dauert es noch für Tisch acht?|Ungefähr zehn Minuten. Gib bitte dem Service Bescheid.
    D|برچسب مواد|Welche Schüssel gehört zu welchem Gericht?|Auf beiden Schüsseln steht der Name des Gerichts.
    D|سفارش اشتباه|Die Ausgabe hat den falschen Teller bekommen.|Ich gleiche Bestellzettel und Tisch noch einmal ab.
    D|اطلاع پایان موجودی|Das Tagesgericht ist ausverkauft.|Ich informiere den Service, bevor neue Bestellungen kommen.
    F|برگه سفارش|Tisch 6. Zwei kleine Portionen Kartoffelsuppe. Die Bestellung wurde um 12:10 Uhr aufgenommen.
    F|یادداشت مواد اولیه|Die Zutatenliste wurde heute aktualisiert. Angaben zu Zutaten im Zweifel mit der zuständigen Person klären.
    F|گزارش تحویل شیفت|Tisch 3 wartet auf eine Suppe. Das Tagesgericht ist ausverkauft. Der Service wurde informiert.
    F|ثبت اصلاح تعداد|Tisch 8: Jetzt drei Portionen statt zwei. Korrektur an Küche und Ausgabe weitergegeben.
    F|گزارش موجودی|Vorbereitete Petersilie reicht ungefähr für zehn Portionen. Die nächste Schicht prüft den Bedarf.
    R|هماهنگی سفارش ویژه|Klären Sie die Anfrage mit Küche und Service und geben Sie nur bestätigte Auskunft.|مهمان درباره یک ماده سؤال کرده و فهرست ناقص است. نقش‌ها اول مسئول استعلام را تعیین کنند.
    R|تحویل شیفت شلوغ|Nennen Sie zwei offene Bestellungen und eine Änderung. Lassen Sie die Angaben wiederholen.|طرف مقابل شماره یکی از میزها را اشتباه شنیده است.
    @work_training
    D|شروع کارآموزی|Wo melde ich mich am ersten Tag?|Am Empfang. Danach hole ich Sie dort ab.
    D|دفتر گزارش|Wie genau soll ich die Aufgaben im Berichtsheft beschreiben?|Nennen Sie die Tätigkeit und kurz, was Sie dabei gelernt haben.
    D|زمان گفت‌وگو|Wann kann ich Rückfragen zur letzten Aufgabe stellen?|Morgen nach der Mittagspause nehmen wir uns Zeit.
    D|تحویل گزارش|Darf ich den Monatsbericht digital abgeben?|Ja, laden Sie ihn bitte bis Montag in den Kursordner.
    D|تغییر برنامه آموزش|Bin ich nächste Woche noch in der Werkstatt?|Nein, ab Dienstag begleiten Sie das Team im Lager.
    D|فعالیت جدید|Ich habe das Gerät noch nie benutzt.|Beobachten Sie zuerst die Einführung und stellen Sie Fragen.
    D|تمرین آزمون|Gibt es eine Übungsaufgabe für die Zwischenprüfung?|Ja, wir gehen morgen eine Beispielfrage gemeinsam durch.
    D|گزارش غیبت|Bei wem melde ich mich, wenn ich morgen ausfalle?|Melden Sie sich morgens beim Ausbildungsbetrieb.
    D|بازخورد دوره|Woran soll ich besonders weiterarbeiten?|Üben Sie, Ihre Arbeitsschritte in der richtigen Reihenfolge zu erklären.
    D|گواهی کارآموزی|Wann bekomme ich den Nachweis für den letzten Einsatz?|Nach dem Abschlussgespräch schicken wir ihn an Ihre Kursleitung.
    F|برنامه هفته|Montag: Einführung in der Werkstatt. Ab Dienstag: Einsatz im Lager. Treffpunkt jeweils um 8 Uhr am Empfang.
    F|نمونه گزارش کارآموز|Heute habe ich die Artikelnummern verglichen. Ich kann jetzt eine Abweichung im Formular dokumentieren.
    F|اطلاع گزارش ماهانه|Bitte laden Sie den Monatsbericht bis Montag in den Kursordner. Geben Sie den Zeitraum im Dateinamen an.
    F|دعوت جلسه بازخورد|Gespräch Freitag um 11 Uhr. Bringen Sie Ihr Berichtsheft und eine Frage zur nächsten Lernaufgabe mit.
    F|یادداشت گواهی|Der letzte Einsatz ist abgeschlossen. Der Nachweis wird nach dem Abschlussgespräch an die Kursleitung geschickt.
    R|درخواست بازخورد|Nennen Sie eine erledigte Aufgabe, fragen Sie nach Rückmeldung und vereinbaren Sie einen nächsten Lernschritt.|مربی بازخورد مشخص و قابل تمرین بدهد.
    R|تحویل دفتر گزارش|Erklären Sie, welcher Eintrag fehlt, und vereinbaren Sie eine neue Abgabefrist.|کارآموز دلیل کوتاهی می‌دهد و تاریخ را در پایان تکرار می‌کند.
""".trimIndent()

internal val workplaceMaterials = workplaceMaterialsSource.split('@').filter(String::isNotBlank).associate { block ->
    val rows = block.lineSequence().filter(String::isNotBlank).toList()
    rows.first() to rows.drop(1).map { row ->
        val fields = row.split('|')
        val kind = when (fields.first()) {
            "D" -> WorkplaceMaterialKind.Dialogue
            "F" -> WorkplaceMaterialKind.Document
            "R" -> WorkplaceMaterialKind.RolePlay
            else -> error("Unknown workplace material type")
        }
        require(fields.size == if (kind == WorkplaceMaterialKind.Document) 3 else 4)
        WorkplaceMaterial(kind, fields[1], fields.drop(2))
    }
}
