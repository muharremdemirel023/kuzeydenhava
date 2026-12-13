# Mimari Kararlar ve Varsayımlar

## Aşama 1: İskelet

- **SDK ve Araç Zinciri:** Android CLI `empty-activity` şablonunun önerdiği güncel sürümler kullanıldı: AGP `9.0.1`, Kotlin `2.3.20`, Compose BOM `2026.03.01`, `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`.
- **Kotlin Kaynak Dizini:** AGP 9.0.1 şablonu `app/src/main/kotlin/com/cephe/app/` dizinini oluşturduğu için bu yapı korundu; rehberdeki paket yapısı (`data/`, `domain/`, `ui/`, `di/`) aynı paket altında uygulanmaktadır.
- **Bağımlılık Sürümleri (Maven doğrulamalı):**
  - Hilt `2.61` + KSP `2.3.15` (AGP 9 yerleşik Kotlin ve KSP gereksinimleriyle uyumlu)
  - `androidx.hilt:hilt-lifecycle-viewmodel-compose:1.4.0` (Navigation 3 ile uyumlu `hiltViewModel()` desteği)
  - Retrofit `3.0.0` + `converter-kotlinx-serialization:3.0.0`, OkHttp `5.5.1`, `kotlinx-serialization-json:1.13.0`
  - Room `2.8.5` (KSP ile `room-compiler`), DataStore Preferences `1.3.0`
- **Gezinme (Navigation 3):** Şablonda gelen `androidx.navigation3` (`1.0.1`) ile çoklu arka yığın (`TopLevelBackStack`) kuruldu. Alt gezinme çubuğunda 4 ana sekme (*Uzlaşı*, *Karşılaştır*, *Uyarı*, *Konumlar*) yer alır; *Ayarlar* üst çubuktaki simgeden açılır ve ayarlar ekranındayken alt çubuk gizlenir.
- **İkonlar:** Ekstra ikon kütüphanesi (`material-icons-extended`) eklememek için 24dp vektör çizimler (`res/drawable/ic_*.xml`) kullanıldı.
- **Tema:** Koyu tema öncelikli (`CepheTheme(darkTheme = true)` varsayılanı); koyu lacivert arka plan (`#0A111D`) ve soğuk mavi vurgu (`#6CC4FF`) tanımlandı. Okabe-Ito esinli renk körlüğüne uygun model renkleri `ModelColors` altında hazırlandı.
- **Bölüm Ayırıcıları:** Kart yığını yerine `FrontDivider` bileşeni ile hava haritasındaki cephe sembollerinden esinlenen çizgi dili kullanıldı.

## Aşama 2: İlk Dilim

- **Open-Meteo Model Adları (Canlı API doğrulaması):** `https://api.open-meteo.com/v1/forecast` üzerinden canlı sorguyla doğrulandı:
  - `ecmwf_ifs` (9 km IFS HRES, 10 gün / 240 saat kesintisiz veri) — `ecmwf_ifs025` yerine daha yüksek çözünürlüklü `ecmwf_ifs` tercih edildi.
  - `gfs_seamless` (10 gün / 240 saat)
  - `icon_seamless` (ilk 180 saat dolu, kalan saatler `null` döner)
  - `ecmwf_aifs025_single` (Aşama 3'te eklenecek; `wind_gusts_10m` alanı API'de `"undefined"` / `null` dönüyor)
- **Esnek DTO Ayrıştırma (`ForecastMapper`):** Çoklu model yanıtında alan adları `<değişken>_<modelId>` biçiminde dinamik geldiği için `ForecastResponseDto.hourly` alanı `JsonObject` olarak tutuldu; `ForecastMapper` tek merkezde nullable `Double?` listelerine dönüştürür ve tek model istendiğinde soneksiz alan adı yedeklemesini de destekler.
- **Grafik Boşlukları:** `TemperatureLineChart` (`Compose Canvas`) `null` değerleri `0` olarak çizmek yerine çizgiyi o noktada keser ve dokunarak/sürükleyerek saatlik değer incelemeyi destekler.

## Aşama 3: Uzlaşı

- **Uzlaşı Eşikleri ve Normalleştirme (`ConsensusCalculator`):**
  - Değişken bazlı üst standart sapma referansları tanımlandı: Sıcaklık `5.0 °C`, Yağış `3.0 mm`, Kar `2.0 cm`, Rüzgâr `12.0 km/sa`, Hamle `18.0 km/sa`, Basınç `5.0 hPa`.
  - Her saatteki popülasyon standart sapması `0.0..1.0` aralığına normalleştirilir. Ortalama normalleştirilmiş sapmaya göre üç kademe uygulanır: `<= 0.28` Yüksek, `<= 0.58` Orta, `> 0.58` Düşük.
  - Aktif model sayısı 2'den azsa veya en az iki modelin veri ürettiği saat yoksa `ConsensusResult.Unavailable` döner (skor hesaplanmaz).
- **Taralı Belirsizlik Bandı:** `VariableLineChart` bileşeninde her saatteki `minValue..maxValue` aralığı `clipPath` içinde çapraz tarama çizgileriyle çizilir; tek modele düşen saatlerde bant kesilir.

## Aşama 4: Karşılaştırma Ekranı

- **Sekmeler Arası Bellek İçi Önbellek:** Aşama 6'daki kalıcı Room önbelleği öncesinde gereksiz tekrarlı ağ isteklerini önlemek amacıyla `OpenMeteoWeatherRepository` içine 30 dakikalık bellek içi önbellek ve `forceRefresh` parametresi eklendi.
- **Zaman Adımı Seçimi:** Model × zaman tablosunda varsayılan olarak 3 saatlik adımlar (`3 sa`) gösterilir; kullanıcı tek dokunuşla saatlik (`1 sa`) görünüme geçebilir. Tüm tablo hücreleri erişilebilirlik gereği en az 48dp yüksekliğindedir.
- **Ham Değer İnceleme:** Hücreye dokunulduğunda yalnızca seçilen hücre değil, aynı saatteki tüm modellerin ham değerleri de alt bölümde karşılaştırmalı olarak gösterilir.

## Aşama 5: Konumlar

- **Geocoding API Doğrulaması:** `https://geocoding-api.open-meteo.com/v1/search?name=...&language=tr` canlı yanıtı doğrulandı (`results` içinde `id`, `name`, `latitude`, `longitude`, `country`, `admin1`; eşleşme yoksa `results` alanı boş/eksik gelebiliyor).
- **Room ile Kalıcı Konum Yönetimi:** `CepheDatabase` (`saved_locations` tablosu) ve `RoomLocationRepository` eklendi. İlk açılışta tablo boşsa İstanbul (`DefaultLocations.ISTANBUL`) otomatik olarak seçili eklenir. Son kalan konumun silinmesi engellenerek her zaman geçerli bir aktif konum garanti edilir.
- **Sıralama:** Erişilebilirlik ve 48dp dokunma alanı gereği liste öğelerinde yukarı/aşağı taşıma düğmeleri kullanıldı.
- **Reaktif Konum Güncellemesi:** `ConsensusViewModel` ve `CompareViewModel`, `LocationRepository.observeSelectedLocation()` akışını dinler; konum değiştiğinde tüm ekranlar otomatik olarak yeni konum verisini çeker.

## Aşama 6: Ayarlar ve Önbellek

- **DataStore Kalıcılığı:** `UserPreferencesRepository` (Android DataStore Preferences) ile aktif hava modelleri seçimi, sıcaklık birimi (°C/°F), rüzgâr hızı birimi (km/sa, m/s, kt) ve tema modu (Sistem, Açık, Koyu) tercihlerinin kalıcı kaydı sağlandı.
- **Dinamik Model ve Birim Güncellemesi:** `ConsensusViewModel` ve `CompareViewModel`, kullanıcı tercihlerini reaktif olarak dinler. Kullanıcı model tercihlerini güncellediğinde grafikler ve uzlaşı skorları anında seçili aktif modellere göre yeniden hesaplanır.
- **Görünüm Teması:** `CepheTheme` bileşeni sistem açık/koyu temasını ve uygulama içi tema tercihlerini otomatik destekleyecek şekilde güncellendi.
- **30 Dakikalık Önbellek & Çevrimdışı Durum:** `OpenMeteoWeatherRepository` aynı konum ve model kombinasyonları için 30 dakikalık bellek önbelleğini kontrol eder. Ağ hatasında kullanıcı bilgilendirilir.

## Aşama 7: Olay Uyarısı Ekranı

- **Ekstrem Weather & Sapma Hesabı (`GetAlertsUseCase`):**
  - Don / Buzlanma Uyarısı (<= 0 °C orta risk, <= -5 °C yüksek don riski)
  - Aşırı Sıcaklık Uyarısı (>= 35 °C yüksek risk)
  - Kuvvetli Rüzgâr / Hamle Uyarısı (>= 45 km/sa orta, >= 65 km/sa fırtına riski)
  - Şiddetli Yağış Uyarısı (>= 4.0 mm/sa orta, >= 10.0 mm/sa yüksek risk)
  - Model Belirsizliği / Sapması Uyarısı (Modeller arası sıcaklık sapması >= 2.0 °C orta, >= 3.5 °C yüksek model uyuşmazlığı)
- **Arayüz & Filtreleme (`AlertsScreen`):** `AlertsViewModel` üzerinden kategori çipleri (Tüm Uyarılar, Ekstrem Hava, Model Sapması) ile filtrelenebilir, risk seviyelerine göre renk kodlu (Kırmızı: Yüksek, Turuncu: Orta, Mavi: Bilgi) kart tasarımı uygulandı.
- **Birim Testi (`GetAlertsUseCaseTest`):** Don uyarısı, rüzgâr hamlesi ve modeller arası yüksek sapma senaryoları birim testleriyle doğrulandı.





