# BPR217 · Ödev 6
## Okuma Günlüğü Masaüstü Sürümü

Mehmetcan Sütsatan · 250053429 · 21 Aralık 2026

### Uygulama yapısı

Konsoldaki Main sınıfı projeye alınmadı. Baslat, Application sınıfından türemeden JavaFX uygulamasını başlatır. Maven hedefi doğrudan okumagunlugu.arayuz.OkumaGunluguUygulamasi sınıfını kullanır.

BorderPane üstte filtreleri, ortada tabloyu, sağda formu ve altta seçili kitap işlemlerini barındırır. Sütunlar aynı yardımcı metotta lambda ve ReadOnlyObjectWrapper ile bağlanır. Her başarılı değişiklikten sonra ObservableList yenilenir. Durum ve puan alanları değiştiğinde tablo.refresh() hücreleri yeniden çizer.

Kitaplik.filtrele metoduna verilen lambda, yazar adını Türkçe küçük harflere dönüştürerek arar ve seçili koşulları birlikte değerlendirir. Toplamlar filtrelenmemiş kitaplık ve oturumlar üzerinden hesaplanır.

### Ödev 5 sınıflarındaki değişiklikler

Paket taşıması ‘Model, depo ve servis paketlerini ayır’ commit'inde, aşağıdaki uyarlamalar ‘Servis erişimini, tür etiketlerini, atlanan satır sayacını ve ilk kayıt yedeğini ekle’ commit'inde yapıldı.

| Sınıf | Değişiklik ve gerekçe |
| --- | --- |
| Kitap | Kitaplik farklı pakete geçtiğinde paket erişimli durumDegistir ve puanDegistir metotlarına erişemediği için iki metot public yapıldı. Pencere değişiklikleri yine servis üzerinden yapar. |
| Tur | toString görünen Türkçe adı döndürür. CSV biçimini korumak için kayıt sırasında name() kullanılmaya devam edilir. |
| CsvKitapDeposu | İki dosyanın atlanan satır sayıları ayrı tutulur. getAtlananSatirSayisi toplamı verir. Bozuk satırların ilk kayıtta kaybolmaması için var olan CSV dosyasının bir defalık .bak kopyası alınır. |

Puan verme ve oturum sınırları Kitaplik içinde kalır. Pencere geçersiz girişleri hata, bitmemiş kitaba puan verme girişimini uyarı penceresiyle bildirir. Yazma hatasında IOException yakalanır. İki dosya sırayla kaydedildiği için ikinci yazma başarısız olursa ilk dosya güncellenmiş olabilir.

### Çalıştırma ve test sonuçları

JDK 25 ve JavaFX 25 kullanılarak geçici bir veri klasöründe, sanal ekran üzerinde düğme olayları çalıştırıldı.

| Deneme | Gözlenen sonuç |
| --- | --- |
| Özgün CSV ile açılış | 4 geçerli kitap yüklendi. 5. ve 6. satırlar atlandı. |
| SAGAN ve 300 sayfadan uzunlar | Yalnızca Kozmos kaldı. |
| KT-009, 25 sayfa | Kitap sayısı 5 oldu. |
| Tarih alanı boşken 10 ve 15 sayfa | İlk oturumda OKUNUYOR, ikincide BITTI oldu. |
| 4 puan verip kaydetme | Puan 4 oldu. Tekrar okunduğunda 5 kitap ve 2 oturum bulundu. |
| Silmeyi onaylama | Kitap sayısı 4 oldu. |
| Seçimsiz silme ve KT-001 kodunu tekrar ekleme | İki işlemde de kitap sayısı 4 kaldı. |

Örnek çalıştırmada depodan alınan çıktı

```text
kitaplar.csv 5. satır atlandı: Bozuk kitap satırı: 7 alan bekleniyor.
kitaplar.csv 6. satır atlandı: Bozuk kitap satırı: Sayfa sayısı sayı değil.
kitaplar.csv: 4 satır yüklendi, 2 satır atlandı.
oturumlar.csv: 0 satır yüklendi, 0 satır atlandı.
```

### Yapay zekâ kullanımı

ChatGPT, Ödev 5 kaynak kodlarının incelenmesi, JavaFX arayüzünün geliştirilmesi, testlerin çalıştırılması ve raporun hazırlanmasında kullanıldı.

### JavaFX bağımlılığı için çalıştırma kolaylığı

JavaFX 25 zaten pom.xml dosyasında bulunduğu için bağımlılık ayarı değiştirilmedi. Maven Wrapper ve WINDOWS_CALISTIR.cmd eklendi. Hata giderme adımları JAVA_FX_HATASI_COZUMU.md dosyasında açıklandı.

JDK 25 ile temiz bir Maven deposunda Linux JavaFX bağımlılıklarıyla derleme başarılı oldu. Windows JavaFX bağımlılıkları seçilerek Linux ortamında yapılan çapraz derleme de başarılı oldu. Windows üzerindeki IntelliJ ayarları ve Windows başlatıcısı bu ortamda denenemedi.

### Gerçek ekran ve konsol çıktıları

Bu çıktılar JDK 25 ve JavaFX 25 ile sanal ekranda alınmıştır. Denemeler, özgün örnek verinin geçici bir kopyasında yapılmıştır. `test_ciktilari.txt` içindeki köşeli parantezli satırlar test programının arayüzden okuduğu sonuçlardır.

Programın ilk açılışta standart çıktıya yazdıkları

```text
kitaplar.csv 5. satır atlandı: Bozuk kitap satırı: 7 alan bekleniyor.
kitaplar.csv 6. satır atlandı: Bozuk kitap satırı: Sayfa sayısı sayı değil.
kitaplar.csv: 4 satır yüklendi, 2 satır atlandı.
oturumlar.csv: 0 satır yüklendi, 0 satır atlandı.
```

| Kod | Başlık | Yazar | Tür | Sayfa | Durum | Puan |
| --- | --- | --- | --- | --- | --- | --- |
| KT-001 | Kürk Mantolu Madonna | Sabahattin Ali | Roman | 160 | Bitti | 5 |
| KT-002 | Kozmos | Carl Sagan | Bilim | 396 | Okunuyor | — |
| KT-003 | Nutuk | Mustafa Kemal Atatürk | Tarih | 600 | Okunacak | — |
| KT-006 | Atomik Alışkanlıklar | James Clear | Kişisel Gelişim | 320 | Okunacak | — |

![Başlangıç ekranı](rapor_ciktilari/01_ilk_ekran.png)

Yazar aramasına SAGAN yazılıp 300 sayfadan uzunlar seçildiğinde yalnızca Kozmos gösterildi.

![Filtre sonucu](rapor_ciktilari/03_yazar_ve_sayfa_filtresi.png)

KT-009 kodlu 25 sayfalık bir deneme kitabına 10 ve 15 sayfalık oturumlar eklendi. Kitap BITTI durumuna geçti ve 4 puan aldı. Durum çubuğunda toplam 5 kitap, 2 biten kitap ve 25 okunan sayfa gösterildi.

![Oturum ve puan](rapor_ciktilari/04_oturum_ve_puan.png)

Aynı kodla kitap ekleme ve bitmemiş kitaba puan verme işlemlerinin gerçek uyarıları

![Tekrarlanan kod](rapor_ciktilari/05_ayni_kod_hatasi.png)

![Bitmemiş kitap](rapor_ciktilari/06_bitmemis_kitap_uyarisi.png)

Ayrıntılı rapor ve diğer ekran görüntüleri Word raporu ile rapor_ciktilari klasöründe yer alır.
