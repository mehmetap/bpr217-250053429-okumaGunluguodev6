// Hazırlayan Mehmetcan Sütsatan - github.com/mehmetap
package okumagunlugu.arayuz;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import okumagunlugu.model.*;
import okumagunlugu.depo.*;
import okumagunlugu.servis.Kitaplik;
import java.io.IOException;

import java.time.LocalDate;
import java.util.Locale;
import java.util.function.Function;

public class OkumaGunluguUygulamasi extends Application {
    private final CsvKitapDeposu depo = new CsvKitapDeposu();
    private Kitaplik kitaplik;
    private final ObservableList<Kitap> satirlar = FXCollections.observableArrayList();
    private final TableView<Kitap> tablo = new TableView<>(satirlar);
    private final ComboBox<Tur> turFiltresi = new ComboBox<>(), turSecimi = new ComboBox<>();
    private final ComboBox<String> filtreSecimi = new ComboBox<>();
    private final TextField yazarAramaAlani = new TextField(), kodAlani = new TextField(), baslikAlani = new TextField(),
            yazarAlani = new TextField(), sayfaAlani = new TextField(), okunanSayfaAlani = new TextField();
    private final DatePicker tarihSecimi = new DatePicker(LocalDate.now());
    private final ComboBox<Integer> puanSecimi = new ComboBox<>();
    private final Label bilgiEtiketi = new Label(), durumEtiketi = new Label();
    private boolean degisti;
    private String etkinFiltre = "Tümü", etkinYazar = "";
    private Tur etkinTur;

    @Override
    public void start(Stage pencere) {
        try {
            kitaplik = new Kitaplik(depo.kitaplariYukle(), depo.oturumlariYukle());
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Veriler açılamadı. " + e.getMessage()).showAndWait();
            return;
        }
        BorderPane kok = new BorderPane();
        kok.setPadding(new Insets(22));
        kok.setStyle("-fx-background-color:#f4f5ef; -fx-font-size:14px; -fx-accent:#15665c;");
        kok.setTop(ustAlan());
        kok.setCenter(tablo);
        sutun("Kod", 84, Kitap::getKitapKodu);
        sutun("Başlık", 200, Kitap::getBaslik);
        sutun("Yazar", 165, Kitap::getYazar);
        sutun("Tür", 125, Kitap::getTur);
        sutun("Sayfa", 70, Kitap::getSayfaSayisi);
        sutun("Durum", 115, k -> durumAdi(k.getDurum()));
        sutun("Puan", 64, k -> k.getPuan() == 0 ? null : k.getPuan());
        tablo.setPlaceholder(new Label("Gösterilecek kitap yok."));
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablo.setFixedCellSize(39);
        kok.setRight(form());
        kok.setBottom(altAlan());
        yenile();
        pencere.setTitle("Okuma Günlüğü");
        pencere.setScene(new Scene(kok, 1160, 660));
        pencere.setMinWidth(1000);
        pencere.setMinHeight(550);
        pencere.setOnCloseRequest(e -> {
            if (degisti && !kaydet()) e.consume();
        });
        pencere.show();
        int atlanan = depo.getAtlananSatirSayisi();
        if (atlanan > 0) bildir(Alert.AlertType.INFORMATION, atlanan + " bozuk satır atlandı.");
    }

    private <T> void sutun(String ad, int genislik, Function<Kitap,T> deger) {
        TableColumn<Kitap,T> sutun = new TableColumn<>(ad);
        sutun.setPrefWidth(genislik);
        sutun.setCellValueFactory(hucre -> new ReadOnlyObjectWrapper<>(deger.apply(hucre.getValue())));
        tablo.getColumns().add(sutun);
    }

    private String durumAdi(OkumaDurumu d) {
        return switch (d) {
            case OKUNACAK -> "Okunacak";
            case OKUNUYOR -> "Okunuyor";
            case BITTI -> "Bitti";
        };
    }

    private VBox ustAlan() {
        Label ad = new Label("Okuma Günlüğü");
        ad.setStyle("-fx-font-size:29px; -fx-font-weight:bold; -fx-text-fill:#16483f;");
        HBox.setHgrow(ad, Priority.ALWAYS);
        ad.setMaxWidth(Double.MAX_VALUE);
        HBox ust = new HBox(ad, new Label("Hazırlayan: Mehmetcan Sütsatan (250053429)"));
        ust.setAlignment(Pos.CENTER_LEFT);
        yazarAramaAlani.setPromptText("Yazar adı ara");
        HBox.setHgrow(yazarAramaAlani, Priority.ALWAYS);
        turFiltresi.getItems().addAll(Tur.values());
        turFiltresi.setPromptText("Tüm türler");
        filtreSecimi.getItems().addAll("Tümü", "Bitenler", "Okunanlar", "300 sayfadan uzunlar");
        filtreSecimi.setValue("Tümü");
        Button filtreleDugmesi = new Button("Filtrele");
        filtreleDugmesi.setOnAction(e -> filtreUygula());
        yazarAramaAlani.setOnAction(e -> filtreUygula());
        filtreSecimi.setOnAction(e -> filtreUygula());
        turFiltresi.setOnAction(e -> filtreUygula());
        Button temizleDugmesi = new Button("Filtreleri temizle");
        temizleDugmesi.setOnAction(e -> {
            yazarAramaAlani.clear();
            turFiltresi.setValue(null);
            filtreSecimi.setValue("Tümü");
            filtreUygula();
        });
        VBox alan = new VBox(15, ust, new HBox(10, yazarAramaAlani, turFiltresi, filtreSecimi, filtreleDugmesi, temizleDugmesi));
        alan.setPadding(new Insets(0,0,18,0));
        return alan;
    }

    private void filtreUygula() {
        etkinFiltre = filtreSecimi.getValue();
        etkinYazar = yazarAramaAlani.getText().strip().toLowerCase(Locale.forLanguageTag("tr"));
        etkinTur = turFiltresi.getValue();
        yenile();
    }

    private void yenile() {
        tabloyuYenile();
        durumCubugunuGuncelle();
    }

    private void tabloyuYenile() {
        Kitap secim = tablo.getSelectionModel().getSelectedItem();
        satirlar.setAll(kitaplik.filtrele(k ->
                (etkinTur == null || etkinTur == k.getTur())
                && k.getYazar().toLowerCase(Locale.forLanguageTag("tr")).contains(etkinYazar)
                && switch (etkinFiltre) {
                    case "Bitenler" -> k.getDurum() == OkumaDurumu.BITTI;
                    case "Okunanlar" -> k.getDurum() == OkumaDurumu.OKUNUYOR;
                    case "300 sayfadan uzunlar" -> k.getSayfaSayisi() > 300;
                    default -> true;
                }));
        tablo.sort();
        tablo.refresh();
        tablo.getSelectionModel().clearSelection();
        if (satirlar.contains(secim)) tablo.getSelectionModel().select(secim);
    }

    private void durumCubugunuGuncelle() {
        int biten = kitaplik.filtrele(k -> k.getDurum() == OkumaDurumu.BITTI).size();
        long toplam = 0;
        for (OkumaOturumu oturum : kitaplik.getOturumlar()) toplam += oturum.okunanSayfa();
        durumEtiketi.setText("Toplam kitap " + kitaplik.getKitaplar().size() + "     •     Biten " + biten
                + "     •     Okunan sayfa " + toplam + "     •     Görünen " + satirlar.size());
    }

    private GridPane form() {
        GridPane form = new GridPane();
        form.setVgap(13);
        form.setHgap(10);
        form.setPadding(new Insets(18));
        form.setStyle("-fx-background-color:white;");
        BorderPane.setMargin(form, new Insets(0,0,0,16));
        Label bas = new Label("Yeni kitap");
        bas.setStyle("-fx-font-size:19px; -fx-font-weight:bold;");
        form.add(bas,0,0,2,1);
        kodAlani.setPromptText("KT-007");
        sayfaAlani.setPromptText("1–3000");
        turSecimi.getItems().addAll(Tur.values());
        turSecimi.setMaxWidth(Double.MAX_VALUE);
        form.addRow(1,new Label("Kod"),kodAlani);
        form.addRow(2,new Label("Başlık"),baslikAlani);
        form.addRow(3,new Label("Yazar"),yazarAlani);
        form.addRow(4,new Label("Tür"),turSecimi);
        form.addRow(5,new Label("Sayfa"),sayfaAlani);
        Button ekleDugmesi = new Button("Kitap Ekle");
        ekleDugmesi.setMaxWidth(Double.MAX_VALUE);
        ekleDugmesi.setStyle("-fx-background-color:#15665c; -fx-text-fill:white; -fx-padding:9;");
        ekleDugmesi.setOnAction(e -> islem(() -> {
            Kitap kitap = new Kitap(kodAlani.getText().strip(),baslikAlani.getText(),yazarAlani.getText(),
                    turSecimi.getValue(),Integer.parseInt(sayfaAlani.getText().strip()));
            kitaplik.kitapEkle(kitap);
            kodAlani.clear();
            baslikAlani.clear();
            yazarAlani.clear();
            turSecimi.setValue(null);
            sayfaAlani.clear();
        }, "Kitap eklendi."));
        form.add(ekleDugmesi,0,6,2,1);
        return form;
    }

    private VBox altAlan() {
        tarihSecimi.setPromptText("Bugün");
        tarihSecimi.setPrefWidth(158);
        okunanSayfaAlani.setPromptText("Okunan sayfa");
        okunanSayfaAlani.setPrefWidth(130);
        puanSecimi.getItems().addAll(1,2,3,4,5);
        puanSecimi.setPromptText("Puan");
        Button oturumEkleDugmesi = new Button("Oturum Ekle");
        oturumEkleDugmesi.setOnAction(e -> seciliIslem(kitap -> {
            LocalDate gun = tarihSecimi.getValue() == null ? LocalDate.now() : tarihSecimi.getValue();
            kitaplik.oturumEkle(kitap.getKitapKodu(), gun, Integer.parseInt(okunanSayfaAlani.getText().strip()));
            okunanSayfaAlani.clear();
        }, "Oturum eklendi."));
        Button puanVerDugmesi = new Button("Puan Ver");
        puanVerDugmesi.setOnAction(e -> seciliIslem(kitap -> {
            if (puanSecimi.getValue() == null) throw new IllegalArgumentException("Bir puan seçin.");
            kitaplik.puanVer(kitap.getKitapKodu(), puanSecimi.getValue());
            puanSecimi.setValue(null);
        }, "Puan güncellendi."));
        Button silDugmesi = new Button("Kitabı Sil");
        silDugmesi.setOnAction(e -> {
            Kitap kitap = seciliKitap();
            if (kitap == null) return;
            Alert onay = new Alert(Alert.AlertType.CONFIRMATION,
                    "“" + kitap.getBaslik() + "” ve okuma oturumları silinsin mi?", ButtonType.YES, ButtonType.NO);
            onay.setHeaderText("Kitabı sil");
            if (onay.showAndWait().orElse(ButtonType.NO) == ButtonType.YES)
                islem(() -> kitaplik.kitapSil(kitap.getKitapKodu()), "Kitap silindi.");
        });
        Button kaydetDugmesi = new Button("Kaydet");
        kaydetDugmesi.setOnAction(e -> {
            if (kaydet()) bildir(Alert.AlertType.INFORMATION, "Kitaplar ve oturumlar kaydedildi.");
        });
        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox islemler = new HBox(10,tarihSecimi,okunanSayfaAlani,oturumEkleDugmesi,puanSecimi,puanVerDugmesi,
                bosluk,silDugmesi,kaydetDugmesi);
        islemler.setAlignment(Pos.CENTER_LEFT);
        HBox alt = new HBox(20,durumEtiketi,bilgiEtiketi);
        alt.setStyle("-fx-background-color:#dfebe4; -fx-padding:10;");
        VBox alan = new VBox(14,islemler,alt);
        alan.setPadding(new Insets(18,0,0,0));
        return alan;
    }

    private Kitap seciliKitap() {
        Kitap kitap = tablo.getSelectionModel().getSelectedItem();
        if (kitap == null) bildir(Alert.AlertType.WARNING, "Önce tablodan bir kitap seçin.");
        return kitap;
    }

    private void seciliIslem(java.util.function.Consumer<Kitap> gorev, String mesaj) {
        Kitap kitap = seciliKitap();
        if (kitap != null) islem(() -> gorev.accept(kitap), mesaj);
    }

    private void islem(Runnable gorev, String mesaj) {
        try {
            gorev.run();
            degisti = true;
            yenile();
            bilgiEtiketi.setText(mesaj + "  •  Kaydedilmedi");
        } catch (NumberFormatException e) {
            hataGoster("Sayfa alanına bir tam sayı girin.");
        } catch (IllegalArgumentException e) {
            hataGoster(e.getMessage());
        } catch (IllegalStateException e) {
            bildir(Alert.AlertType.WARNING, e.getMessage());
        }
    }

    private boolean kaydet() {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            degisti = false;
            bilgiEtiketi.setText("Kaydedildi");
            return true;
        } catch (IOException e) {
            hataGoster("Kayıt tamamlanamadı. " + e.getMessage());
            return false;
        }
    }

    private void hataGoster(String mesaj) {
        bildir(Alert.AlertType.ERROR, mesaj);
    }

    private void bildir(Alert.AlertType tip, String mesaj) {
        Alert uyari = new Alert(tip, mesaj);
        uyari.setTitle("Okuma Günlüğü");
        uyari.setHeaderText(null);
        uyari.showAndWait();
    }
}
