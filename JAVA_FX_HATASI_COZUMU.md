# IntelliJ'de JavaFX hatasını giderme

`package javafx.application does not exist` ve `Baslat` sınıfındaki `cannot find symbol: Application` hataları birlikte görünüyorsa, JavaFX bağımlılığı henüz projeye yüklenmemiş olabilir. `Application` adı JavaFX paketinden gelir.

Bu proje JDK 25 ve Maven kullanır. JavaFX 25 bağımlılığı pom.xml içinde tanımlıdır. IntelliJ projeyi Maven olarak içe aktardığında bağımlılıklar yüklenir. İlk yükleme için internet bağlantısı gerekir.

1. ZIP dosyasının tamamını çıkarın. IntelliJ IDEA'da **File > Open** ile pom.xml dosyasını içeren proje klasörünü açın. pom.xml seçerseniz **Open as Project** seçeneğini kullanın.
2. pom.xml dosyasına sağ tıklayıp seçenek görünüyorsa **Add as Maven Project** seçeneğini seçin. Sağdaki Maven panelinde **Reload All Maven Projects** düğmesine basın ve indirmelerin tamamlanmasını bekleyin. Maven panelini **View > Tool Windows > Maven** üzerinden açabilirsiniz.
3. **File > Project Structure > Project > SDK** bölümünde JDK 25'i seçin. Ayarlar içinde **Build, Execution, Deployment > Build Tools > Maven > Runner > JRE** alanını da JDK 25 veya Project SDK olarak ayarlayın.
4. **Settings > Build, Execution, Deployment > Build Tools > Maven** bölümünde **Work offline** seçiliyse kaldırın ve Maven projesini yeniden yükleyin.
5. Maven panelinde **Plugins > javafx > javafx:run** hedefine çift tıklayın. Doğrudan çalıştırma için `Baslat` sınıfının `main` metodunu da kullanabilirsiniz.

JavaFX Maven ile indirildiğinden ayrıca SDK yolu veya `--module-path` ayarı eklemek gerekmez. Proje içindeki WINDOWS_CALISTIR.cmd dosyası, JAVA_HOME veya PATH değişkeni JDK 25’i gösteriyorsa uygulamayı başlatır. Maven kurulu değilse Maven Wrapper ilk çalıştırmada indirir. IntelliJ içindeki Project SDK ayarı terminalde JAVA_HOME ayarından bağımsızdır.

PowerShell'de proje klasöründe şu komutları kullanabilirsiniz:

```powershell
.\mvnw.cmd --version
.\mvnw.cmd javafx:run
```

İlk komutun gösterdiği Java sürümü 25 olmalıdır. Maven yine hata verirse Maven panelindeki Build çıktısının ilk kırmızı hata satırını inceleyin.

Baslat.java içeriği aşağıdaki gibi olmalıdır. Bu import satırının çözülebilmesi için yukarıdaki Maven yükleme adımları tamamlanmalıdır.

```java
package okumagunlugu.arayuz;

import javafx.application.Application;

public class Baslat {
    public static void main(String[] args) {
        Application.launch(OkumaGunluguUygulamasi.class, args);
    }
}
```
