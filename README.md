# Okuma Günlüğü · BPR217 Ödev 6

Mehmetcan Sütsatan · 250053429

## IntelliJ IDEA

1. Depoyu klonlayın veya ZIP dosyasını çıkarın. IntelliJ IDEA içinde File → Open ile proje kökündeki pom.xml dosyasını proje olarak açın.
2. Project SDK ve Maven Runner JRE için JDK 25 seçin. Maven penceresinde Reload All Maven Projects düğmesine basın. İlk kurulum internet bağlantısı gerektirir.
3. Maven → Plugins → javafx → javafx:run hedefini çalıştırın. Windows PowerShell terminalinde proje kökünden `.\mvnw.cmd javafx:run` komutu da kullanılabilir. Windows için WINDOWS_CALISTIR.cmd dosyası aynı hedefi çalıştırır. Terminal ve betik için JAVA_HOME veya PATH üzerinde JDK 25 seçili olmalıdır.
4. IntelliJ üzerinden doğrudan çalıştırmak için arayuz paketindeki Baslat.main metodunu kullanın. Çalışma dizini pom.xml ile aynı klasör olmalıdır. JavaFX bulunamazsa JAVA_FX_HATASI_COZUMU.md dosyasındaki adımları izleyin.

## İlk kullanım

Özgün CSV'deki KT-004 ve KT-005 hatalıdır. Açılışta iki satır atlanır. İlk kayıtta eski kitap dosyası veri/kitaplar.csv.bak olarak korunur. Ödev 5 deposunda oturumlar.csv bulunmadığından başlangıçta okunan sayfa toplamı sıfırdır. Önceden işaretlenmiş kitap durumları korunur. Yeni oturumlar kaydedildiğinde oturumlar.csv oluşur.

KT-007 biçiminde benzersiz bir kod ve 1–3000 arasında sayfa sayısı kullanın. Filtreli görünümde yeni kitabı göremiyorsanız Filtreleri temizle düğmesine basın. Değişiklikleri Kaydet ile yazabilirsiniz. Değişiklik varsa kapanışta da kaydedilir.

## Git geçmişi

Paketin içindeki gecmis.bundle yerel commit geçmişini taşır. Geçmişi incelemek için bu klasörde `git clone -b main gecmis.bundle ../Odev6-Git` çalıştırın. Uygulamayı açmak için bu işlem gerekmez.

## Rapor ve çıktılar

- [Ödev raporu](BPR217_Odev6_Rapor_250053429.docx)
- [Ekran ve test çıktıları](rapor_ciktilari/)
- [Proje ve rapor paketi](BPR217_Odev6_Proje_ve_Rapor_250053429.zip)
