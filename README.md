# Alex ExoPlayer MediaDrm Compose

🎬 **Android ExoPlayer + MediaDrm 播放與離線示範專案**

ExoPlayerMediaDrmCompose 是一個以 **Android Media3（ExoPlayer）+ Widevine DRM** 為核心的影音播放示範專案，完整展示 **線上播放、影音下載、離線播放（Offline License）** 的工程級實作方式。

展示如何在 Android App 中整合：

- **HLS / DASH 串流播放**
- **Widevine DRM（線上 + 離線授權）**
- **Media3 DownloadService 離線下載**
- **真正可於飛航模式播放的 Offline Playback**
- **Jetpack Compose UI**
- **Clean Architecture（Core / Feature / Domain / Data / Presentation）**

---

## Demo

|                    |
| ------------------ |
| ![](docs/demo.png) |

---

## ✨ 專案特色

- ✔ Media3 + ExoPlayer 最新架構
- ✔ Widevine DRM Online / Offline License
- ✔ DownloadService + DownloadManager
- ✔ Offline MediaItem（不觸網播放）
- ✔ Clean Architecture + Hilt DI
- ✔ Jetpack Compose UI
- ✔ 模組化、可擴充、可測試

---

## 🏗 Architecture Overview

```text
com.alex.yang.exoplayermediadrmcompose
│
├── core
│   ├── di
│   │   ├── Media3Module
│   │   ├── NetworkModule
│   │   ├── StorageModule
│   │   ├── RepositoryModule
│   │   ├── DownloadSchedulerModule
│   │   ├── PlayerEntryPoint
│   │   └── DownloadEntryPoint
│   │
│   ├── download
│   │   └── AppDownloadService
│   │
│   ├── notification
│   │   ├── NotificationChannels
│   │   └── NotificationChannelInitializer
│   │
│   └── util
│       └── AppForegroundTracker
│
├── feature.player
│   ├── data
│   │   ├── api
│   │   │   └── PlaybackApi
│   │   │
│   │   ├── local
│   │   │   ├── LicenseStore
│   │   │   └── LicenseStoreImpl
│   │   │
│   │   ├── mapper
│   │   │   └── PlaybackConfigMapper
│   │   │
│   │   ├── media
│   │   │   ├── DownloadPreparer
│   │   │   ├── DrmMediaItemFactory
│   │   │   └── OfflineLicenseManager
│   │   │
│   │   ├── model
│   │   │   └── PlaybackConfigDto
│   │   │
│   │   ├── remote
│   │   │   ├── FakePlaybackApi
│   │   │   └── ShakaWidevineDemo
│   │   │
│   │   └── repository
│   │       └── PlaybackRepositoryImpl
│   │
│   ├── domain
│   │   ├── model
│   │   │   ├── DemoAsset
│   │   │   └── PlaybackConfig
│   │   │
│   │   ├── repository
│   │   │   └── PlaybackRepository
│   │   │
│   │   └── usecase
│   │       ├── LoadPlaybackConfigUseCase
│   │       ├── BuildOnlineMediaItemUseCase
│   │       ├── BuildOfflineMediaItemUseCase
│   │       ├── DownloadForOfflineUseCase
│   │       └── DeleteOfflineAssetsUseCase
│   │
│   └── presentation
│       ├── component
│       │   ├── OnlineCard
│       │   ├── OfflineCard
│       │   └── DemoPickerDropdown
│       │
│       ├── PlayerScreen
│       └── PlayerViewModel
│
├── ui.theme
├── App
└── MainActivity

```

---

## 🎬 核心流程說明

### 1. 線上播放（Online Playback）

**流程步驟：**

1. `PlaybackApi` 取得播放設定（串流網址、DRM 資訊）
2. `BuildOnlineMediaItemUseCase` 建立線上播放用 `MediaItem`
3. `DrmMediaItemFactory.online()`
    - 建立 **含 DRM 設定的 Online MediaItem**
4. Media3 **ExoPlayer** 開始播放串流內容
    - 支援 **HLS / DASH**

### 2. 離線下載（Offline Download）

**流程步驟：**

1. `DownloadForOfflineUseCase` 觸發離線下載流程
2. `DownloadPreparer`
    - 解析串流（HLS / DASH）
    - 建立 `DownloadRequest`
3. `OfflineLicenseManager.downloadLicense()`
    - 向 License Server 下載 **Widevine Offline License**
4. `DownloadService`
    - 開始下載影音 **segments（.ts / .m4s）**
    - 下載內容寫入 Media3 `SimpleCache`
5. 儲存 `keySetId` 至 `LicenseStore`
    - 作為後續離線解密播放的憑證

### 3. 離線播放（Offline Playback）

> ✔ **開啟飛航模式，不會觸發任何網路請求**

**流程步驟：**

1. `BuildOfflineMediaItemUseCase`
2. `DrmMediaItemFactory.offline(config, keySetId)`
    - 建立 **Offline MediaItem**
3. MediaItem 組成內容：
    - `OfflineLicense`（keySetId）
    - 透過 `mediaId / cache key` 命中本地已下載的影音 segments
4. Media3 **ExoPlayer**
    - 使用本地資料完成播放
    - **不連線、不重新取得 License**

### 4. 刪除離線資源

**清理項目：**

- 刪除 Media3 **Download Cache**
- 釋放 **Offline License**（Widevine `release()`）
- 移除本地儲存資料

---

## 📦 Dependencies（Media3 / ExoPlayer）

本專案使用 **AndroidX Media3 1.9.0**，涵蓋 ExoPlayer 播放、UI、DASH、OkHttp、快取與離線下載等能力。

```kotlin
// Media3 (ExoPlayer + UI + DASH + OkHttp + Cache + Download)
implementation("androidx.media3:media3-ui:1.9.0")
implementation("androidx.media3:media3-exoplayer:1.9.0")
implementation("androidx.media3:media3-exoplayer-dash:1.9.0")
implementation("androidx.media3:media3-exoplayer-workmanager:1.9.0")
implementation("androidx.media3:media3-datasource:1.9.0")
implementation("androidx.media3:media3-datasource-okhttp:1.9.0")
```

---

## 🎞 Demo Assets

本專案使用 [Shaka Player](https://shaka-player-demo.appspot.com/demo/#audiolang=zh-TW;textlang=zh-TW;uilang=zh-TW;assetBase64=eyJuYW1lIjoiTXVsdGktRFJNLCBtdWx0aS1rZXkiLCJzaG9ydE5hbWUiOiIiLCJpY29uVXJpIjoiaHR0cHM6Ly9zdG9yYWdlLmdvb2dsZWFwaXMuY29tL3NoYWthLWFzc2V0LWljb25zL3RlYXJzX29mX3N0ZWVsLnBuZyIsIm1hbmlmZXN0VXJpIjoiaHR0cHM6Ly9tZWRpYS5heHByb2QubmV0L1Rlc3RWZWN0b3JzL3Y3LU11bHRpRFJNLU11bHRpS2V5L01hbmlmZXN0Lm1wZCIsInNvdXJjZSI6IkF4aW5vbSIsImZvY3VzIjpmYWxzZSwiZGlzYWJsZWQiOmZhbHNlLCJleHRyYVRleHQiOltdLCJleHRyYVRodW1ibmFpbCI6W10sImV4dHJhQ2hhcHRlciI6W10sImNlcnRpZmljYXRlVXJpIjpudWxsLCJkZXNjcmlwdGlvbiI6bnVsbCwiaXNGZWF0dXJlZCI6ZmFsc2UsImRybSI6WyJQbGF5UmVhZHkgRFJNIiwiV2lkZXZpbmUgRFJNIl0sImZlYXR1cmVzIjpbIkRBU0giLCJIaWdoIGRlZmluaXRpb24iLCJNUDQiLCJNdWx0aXBsZSBsYW5ndWFnZXMiLCJTdWJ0aXRsZXMiLCJWT0QiXSwibGljZW5zZVNlcnZlcnMiOnsiX190eXBlX18iOiJtYXAiLCJjb20ud2lkZXZpbmUuYWxwaGEiOiJodHRwczovL2RybS13aWRldmluZS1saWNlbnNpbmcuYXh0ZXN0Lm5ldC9BY3F1aXJlTGljZW5zZSIsImNvbS5taWNyb3NvZnQucGxheXJlYWR5IjoiaHR0cHM6Ly9kcm0tcGxheXJlYWR5LWxpY2Vuc2luZy5heHRlc3QubmV0L0FjcXVpcmVMaWNlbnNlIn0sIm9mZmxpbmVMaWNlbnNlU2VydmVycyI6eyJfX3R5cGVfXyI6Im1hcCJ9LCJsaWNlbnNlUmVxdWVzdEhlYWRlcnMiOnsiX190eXBlX18iOiJtYXAifSwicmVxdWVzdEZpbHRlciI6bnVsbCwicmVzcG9uc2VGaWx0ZXIiOm51bGwsImNsZWFyS2V5cyI6eyJfX3R5cGVfXyI6Im1hcCJ9LCJleHRyYUNvbmZpZyI6eyJkcm0iOnsiYWR2YW5jZWQiOnsiY29tLndpZGV2aW5lLmFscGhhIjp7ImhlYWRlcnMiOnsiWC1BeERSTS1NZXNzYWdlIjoiZXlKaGJHY2lPaUpJVXpJMU5pSXNJblI1Y0NJNklrcFhWQ0o5LmV5SjJaWEp6YVc5dUlqb3hMQ0pqYjIxZmEyVjVYMmxrSWpvaVlqTXpOalJsWWpVdE5URm1OaTAwWVdVekxUaGpPVGd0TXpOalpXUTFaVE14WXpjNElpd2liV1Z6YzJGblpTSTZleUowZVhCbElqb2laVzUwYVhSc1pXMWxiblJmYldWemMyRm5aU0lzSW10bGVYTWlPbHQ3SW1sa0lqb2lPREF6T1RsaVpqVXRPR0V5TVMwME1ERTBMVGd3TlRNdFpUSTNaVGMwT0dVNU9HTXdJaXdpWlc1amNubHdkR1ZrWDJ0bGVTSTZJbXhwVGtweFZtRlphMDVvSzAxTFkzaEtSbXMzU1djOVBTSjlMSHNpYVdRaU9pSTVNRGsxTTJVd09TMDJZMkl5TFRRNVlUTXRZVEkyTUMwM1lUVm1aV1psWVdRME9Ua2lMQ0psYm1OeWVYQjBaV1JmYTJWNUlqb2lhMWwwU0VoMmNuSm1RMDFsVm1SS05reHJZbXR1WnowOUluMHNleUpwWkNJNklqQmxOR1JoT1RKaUxXUXdaVGd0TkdFMk5pMDRZek5tTFdNeU5XRTVOMlZpTmpVek1pSXNJbVZ1WTNKNWNIUmxaRjlyWlhraU9pSTNkemRPV2toSVRFMW5TalJ0VVV0RlN6Vk1WRTFSUFQwaWZTeDdJbWxrSWpvaU5UZzFaakl6TTJZdE16QTNNaTAwTm1ZeExUbG1ZVFF0Tm1Sak1qSmpOalpoTURFMElpd2laVzVqY25sd2RHVmtYMnRsZVNJNklrRmpORlZWYlZsMFFrbzFibEJST1U0eE5YSmpNMmM5UFNKOUxIc2lhV1FpT2lJME1qSXlZbVEzT0MxaVl6UTFMVFF4WW1ZdFlqWXpaUzAyWmpneE5HUmpNemt4WkdZaUxDSmxibU55ZVhCMFpXUmZhMlY1SWpvaVR6WkdUekJtY1ZOWGIzQndOMkpxWXk5RU5HeE5RVDA5SW4xZGZYMC51RjZZbEtBUkVPbWJuaUFlWWlIMDcwSFNKaFYwWVM3elNLamxDdGlEUjVZIn19LCJjb20ubWljcm9zb2Z0LnBsYXlyZWFkeSI6eyJoZWFkZXJzIjp7IlgtQXhEUk0tTWVzc2FnZSI6ImV5SmhiR2NpT2lKSVV6STFOaUlzSW5SNWNDSTZJa3BYVkNKOS5leUoyWlhKemFXOXVJam94TENKamIyMWZhMlY1WDJsa0lqb2lZak16TmpSbFlqVXROVEZtTmkwMFlXVXpMVGhqT1RndE16TmpaV1ExWlRNeFl6YzRJaXdpYldWemMyRm5aU0k2ZXlKMGVYQmxJam9pWlc1MGFYUnNaVzFsYm5SZmJXVnpjMkZuWlNJc0ltdGxlWE1pT2x0N0ltbGtJam9pT0RBek9UbGlaalV0T0dFeU1TMDBNREUwTFRnd05UTXRaVEkzWlRjME9HVTVPR013SWl3aVpXNWpjbmx3ZEdWa1gydGxlU0k2SW14cFRrcHhWbUZaYTA1b0swMUxZM2hLUm1zM1NXYzlQU0o5TEhzaWFXUWlPaUk1TURrMU0yVXdPUzAyWTJJeUxUUTVZVE10WVRJMk1DMDNZVFZtWldabFlXUTBPVGtpTENKbGJtTnllWEIwWldSZmEyVjVJam9pYTFsMFNFaDJjbkptUTAxbFZtUktOa3hyWW10dVp6MDlJbjBzZXlKcFpDSTZJakJsTkdSaE9USmlMV1F3WlRndE5HRTJOaTA0WXpObUxXTXlOV0U1TjJWaU5qVXpNaUlzSW1WdVkzSjVjSFJsWkY5clpYa2lPaUkzZHpkT1draElURTFuU2pSdFVVdEZTelZNVkUxUlBUMGlmU3g3SW1sa0lqb2lOVGcxWmpJek0yWXRNekEzTWkwME5tWXhMVGxtWVRRdE5tUmpNakpqTmpaaE1ERTBJaXdpWlc1amNubHdkR1ZrWDJ0bGVTSTZJa0ZqTkZWVmJWbDBRa28xYmxCUk9VNHhOWEpqTTJjOVBTSjlMSHNpYVdRaU9pSTBNakl5WW1RM09DMWlZelExTFRReFltWXRZall6WlMwMlpqZ3hOR1JqTXpreFpHWWlMQ0psYm1OeWVYQjBaV1JmYTJWNUlqb2lUelpHVHpCbWNWTlhiM0J3TjJKcVl5OUVOR3hOUVQwOUluMWRmWDAudUY2WWxLQVJFT21ibmlBZVlpSDA3MEhTSmhWMFlTN3pTS2psQ3RpRFI1WSJ9fX0sInNlcnZlcnMiOnsiY29tLndpZGV2aW5lLmFscGhhIjoiaHR0cHM6Ly9kcm0td2lkZXZpbmUtbGljZW5zaW5nLmF4dGVzdC5uZXQvQWNxdWlyZUxpY2Vuc2UiLCJjb20ubWljcm9zb2Z0LnBsYXlyZWFkeSI6Imh0dHBzOi8vZHJtLXBsYXlyZWFkeS1saWNlbnNpbmcuYXh0ZXN0Lm5ldC9BY3F1aXJlTGljZW5zZSJ9fX0sImV4dHJhVWlDb25maWciOm51bGwsImFkVGFnVXJpIjpudWxsLCJpbWFWaWRlb0lkIjpudWxsLCJpbWFBc3NldEtleSI6bnVsbCwiaW1hQ29udGVudFNyY0lkIjpudWxsLCJpbWFNYW5pZmVzdFR5cGUiOm51bGwsIm1lZGlhVGFpbG9yVXJsIjpudWxsLCJtZWRpYVRhaWxvckFkc1BhcmFtcyI6bnVsbCwidXNlSU1BIjp0cnVlLCJtaW1lVHlwZSI6bnVsbH0=;panel=HOME;build=uncompiled "Shaka Player") 官方測試資源：

- **Sintel**
    - DASH / Widevine / multicodec
- **Angel One**
    - DASH / Widevine / multilingual / multicodec

可透過 UI 下拉選單即時切換播放內容。

---
## Author

**Alex Yang**  
Android Engineer
🌐 [github.com/m9939418](https://github.com/m9939418)
