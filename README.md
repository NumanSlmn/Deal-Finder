# DealFinder

Steam, Epic Games ve GOG gibi dijital mağazalardaki indirimli ve ücretsiz PC oyunlarını listeleyen, takip listesindeki oyunların fiyatı düştüğünde arka planda bildirim gönderen **Java** tabanlı Android uygulaması.

## Özellikler

- **Ana Sayfa (Fırsatlar):** En çok indirime giren oyunları indirim oranına göre listeler. Tüm Mağazalar / Steam / Epic Games / GOG filtresi, "Sadece Ücretsiz" anahtarı, pull-to-refresh, eski-yeni fiyat karşılaştırması, indirim yüzdesi rozeti, Metacritic skoru ve mağaza ikonu içerir.
- **Arama:** `SearchView` üzerinden oyun adına göre anlık arama yapar ve en ucuz fiyatı gösterir.
- **Oyun Detayı:** Büyük kapak görseli, Metacritic & Steam puanı, tarihi en düşük fiyat, tüm mağazalardaki güncel fiyat listesi, takip listesine ekleme/çıkarma ve tarayıcıda satın alma yönlendirmesi (`Intent.ACTION_VIEW`).
- **Takip Listesi:** Room veritabanında saklanan takip edilen oyunlar, eklendiği fiyat ile güncel fiyatın yan yana karşılaştırması, kaydırarak silme (`ItemTouchHelper` + Geri Al), opsiyonel hedef fiyat belirleme ve manuel fiyat yenileme.
- **Geçmiş:** Bildirim gönderilen fiyat düşüşlerinin zaman damgalı geçmiş listesi.
- **Arka Plan Fiyat Kontrolü ve Bildirimler:** `WorkManager` (`PeriodicWorkRequest`) ile her 6 saatte bir takip listesindeki oyunların fiyatlarını kontrol eder; fiyat düştüğünde veya hedef fiyata ulaştığında bildirim gönderir ve Geçmiş tablosuna kaydeder. Android 13+ (API 33+) için `POST_NOTIFICATIONS` iznini çalışma zamanında ister.
- **Material Design 3 & Çoklu Dil:** Açık/koyu tema desteği ve tam Türkçe / İngilizce yerelleştirme.

## Kullanılan Teknolojiler ve Mimari

- **Dil:** Java (JDK 17)
- **Mimari:** MVVM + Repository, Tek Activity + Fragment (Navigation Component + Bottom Navigation)
- **Ağ:** Retrofit 2, Gson Converter, OkHttp ([CheapShark API v1.0](https://apidocs.cheapshark.com/) — ücretsiz, API anahtarı gerektirmez)
- **Veritabanı:** Room Database (`WatchlistEntity`, `HistoryEntity`)
- **Arka Plan Görevleri:** WorkManager (`PriceCheckWorker`)
- **Görseller:** Glide
- **Arayüz:** XML Layouts, ViewBinding, Material Components 3, RecyclerView, SwipeRefreshLayout
- **Build:** Kotlin DSL (`build.gradle.kts`) & Version Catalog (`gradle/libs.versions.toml`)

## Paket Yapısı

```text
com.example.dealfinder
├── data
│   ├── local          # AppDatabase, WatchlistDao, WatchlistEntity, HistoryEntity
│   ├── model          # Deal, Store, GameInfo, GameSearchResult, DealLookup
│   ├── remote         # ApiService, RetrofitClient
│   └── repository     # DealRepository, Resource
├── ui
│   ├── home           # HomeFragment, HomeViewModel, DealAdapter
│   ├── search         # SearchFragment, SearchViewModel, SearchAdapter
│   ├── detail         # DetailFragment, DetailViewModel, StorePriceAdapter
│   ├── watchlist      # WatchlistFragment, WatchlistViewModel, WatchlistAdapter
│   └── history        # HistoryFragment, HistoryViewModel, HistoryAdapter
├── util               # Constants, NotificationHelper, PriceFormatter
├── worker             # PriceCheckWorker
├── DealFinderApp.java
└── MainActivity.java
```

## Kurulum ve Çalıştırma

1. Depoyu klonlayın:
   ```bash
   git clone https://github.com/NumanSlmn/Deal-Finder.git
   ```
2. Projeyi **Android Studio** ile açın ve Gradle senkronizasyonunun tamamlanmasını bekleyin.
3. Minimum SDK **API 27 (Android 8.1)** veya üzeri bir emülatör/fiziksel cihazda çalıştırın.
