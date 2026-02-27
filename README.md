<div align="center">
  
# 🌐 Smart Network Scanner

**Android Cihazlar İçin Modern ve Hızlı Yerel Ağ Tarama Uygulaması**

Smart Network Scanner, bulunduğunuz Wi-Fi ağındaki tüm cihazları saniyeler içinde tespit eden, modern arayüzü ve performansıyla öne çıkan gelişmiş bir Android uygulamasıdır. Geliştirilmesinde tamamen modern Android mimarisi ve Jetpack Compose kullanılmıştır.

</div>

<br/>

## 🚀 Proje Hakkında

Bu uygulama, bağlı bulunduğunuz yerel ağdaki (LAN) aktif IP adreslerini tarar. Sadece basit bir ping işlemi yapmakla kalmaz; altyapısındaki derin analiz araçlarıyla ağınızdaki cihazların detaylı profilini çıkartır.

Özellikle görsel tasarımında **"Neon & Glassmorphism"** konsepti benimsenmiş, akıcı animasyonlar (sürekli dönen enerji halkaları, nabız atan butonlar) ile kullanıcı deneyimi en üst düzeye çıkarılmıştır.

---

## ✨ Temel Özellikler

- 🔍 **Hızlı Ağ Taraması:** Coroutines tabanlı asenkron ping sistemi sayesinde tüm 255 IP bloğunu saniyeler içinde eşzamanlı olarak tarar.
- 🎨 **Dinamik ve Özel UI/UX:**
  - Özel yapım `Canvas` çizimli, dönen enerji/zaman halkalarıyla kaplı tarama butonu.
  - Aktif ve inaktif cihazları ayıran özel renkli ızgara (Grid) görünümü.
  - Tıklanabilir IP kartlarında atan nabız (pulse) animasyonları.
- 📡 **Gerçek Zamanlı Ağ Takibi:** `ConnectivityManager` dinleyicileriyle (listener) Wi-Fi durumunuz koptuğunda veya yeni bir ağa bağlandığınızda ana ekran anlık olarak vizyon yeniler. (Wi-Fi SSID, Yerel Subnet ve Cihaz IP'si).
- 🕵️ **Derin Cihaz Analizi:** Taranan bir cihazın üzerine tıklandığında saniyeler içinde şunları sunar:
  - **MAC Adresi Tespiti:** Sistemin ARP (Address Resolution Protocol) önbellek tabloları okunarak IP'nin fiziksel adresi tespit edilir.
  - **Cihaz Üreticisi Tespit:** MAC adresinin ilk 3 byte'ı (OUI) taranarak cihazın markası/üreticisi (Apple, Samsung, Xiaomi vb.) eşleştirilir.
  - **Hostname Çözümleme:** Cihazların ağdaki makine isimlerini çıkartır.
  - **Açık Port Taraması:** Seçilen cihaza arka planda hızlı bir TCP Soket taraması yapılır. Yaygın ve kritik portlar (örn. 80, 443, 22, 21, 3306) test edilerek cihaz üzerindeki açık servisler listelenir.

---

## 🛠️ Kullanılan Teknolojiler ve Mimari

Uygulamanın omurgası, Android'in önerdiği en güncel tasarım kalıplarına göre inşa edilmiştir:

- **Programlama Dili:** %100 Kotlin
- **Kullanıcı Arayüzü (UI):** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Dekleratif UI yapısı)
- **Mimari:** **MVVM** (Model-View-ViewModel)
  - `NetworkScannerViewModel` ile StateFlow entegrasyonu kullanılarak state yönetimi.
  - `NetworkScannerRepository` üzerinde veri ve tarama mantığının izolasyonu.
- **Asenkron İşlemler:** Kotlin Coroutines ve `Dispatchers.IO` havuzları.
- **Navigasyon:** Jetpack Navigation Compose.
- **Ağ İzleme:** `ConnectivityManager.NetworkCallback` mekanizmaları.
- **Dizayn Ögeleri:** Compose Canvas, InfiniteTransition, Brush Gradients ve Material 3 bileşenleri.

---

## 🛡️ İzinler ve İhtiyaçlar

*Uygulamanın Android 10 ve üzeri sürümlerde ağ adını (SSID) doğru alabilmesi için konum izinlerine ihtiyacı vardır.*
- `INTERNET`: Ağ işlemlerini ve soket bağlantılarını (Port taraması) gerçekleştirmek için.
- `ACCESS_NETWORK_STATE`: Ağ bağlantısının niteliğini okumak için.
- `ACCESS_WIFI_STATE`: Geçerli Wi-Fi bağlantısı ve SSID detaylarını çekmek için.
- `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION`: Android OS politikaları gereği anlık Wi-Fi adını gizlilik korumasından sıyırarak görüntüleyebilmek için.

---

## 📸 Nasıl Çalışır?

1. **Ana Ekran:** Uygulama açılır açılmaz anlık IP adresinizi, Subnet'i ve Bağlı Olulan Wi-Fi ismini çeker. 
2. **Tarama (Tara Butonu):** Ortadaki görkemli butona tıklandığında `Repository` üzerinden tüm IP bloğuna (`192.168.1.X`) ping atılır. Ekrandaki progress bar (%) şeklinde anlık olarak tarama işlemi aktarılır.
3. **Sonuç Ekranı:** Yeşil renkli aktif adresler ve gri inaktif adresler ızgara şeklinde dökülür.
4. **Detaylar ve Portlar:** Yeşil bir kutuya (aktif IP) tıklandığında pop-up açılır, "Taranıyor..." ibaresiyle portlar yoklanır; cihazın markası, gecikme süresi (ms) ve açık port listesi kullanıcıya sunulur.

---

<br/>

> **Not:** 
> ARP tablosunu (`/proc/net/arp`) okuma yeteneği Android 11+ cihazlarda OS seviyesinde kısıtlanmış olabilir. Uygulama, kısıtlanan cihazlar için "best-effort" yaklaşımını sergileyerek hata üretmeden sadece erişilebilir kısımları gösterir.
