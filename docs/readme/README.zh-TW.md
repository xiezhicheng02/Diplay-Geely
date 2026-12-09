# DiPlay Geely · 博越L 豎屏車機 CarPlay 投放

[English](README.en.md) · [简体中文](../../README.md) · **繁體中文**

✔ **主要目標：博越L 2023 款 · FX11 豎屏車機** · 參考驗證：星越L 2025 款攬星（KX11） · v0.2.22.5 · GPL-3.0 開源 · 免越獄 · 免改裝

把有線 / 無線 CarPlay 帶進吉利博越L（FX11 平台）的豎屏車機：豎屏顯示 CarPlay、方向盤按鍵直接控制、車速 / 續航 / 溫度即時顯示，並可將 CarPlay 地圖投到儀表。

**線上網站**：[tianwenbro.github.io/DiPlay-GeeLy](https://tianwenbro.github.io/DiPlay-GeeLy/) · **下載**：[Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases/latest) · **問題回報**：[Issues](https://github.com/tianwenbro/DiPlay-GeeLy/issues/new/choose)

![DiPlay 主畫面](../assets/home.png)

## 01 安裝到博越L（三步上車）

1. **下載並安裝兩個 APK**：到 [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases) 頁下載，用 **USB 隨身碟**或 `adb install` 裝進車機（車機瀏覽器無法安裝）。**先裝車橋，再裝主應用，兩包必須配套安裝、缺一不可**——車橋負責讀取博越L 的車速 / 續航 / 溫度 / 檔位等車輛屬性，只裝主應用會缺車況資料，只裝車橋無法投放。博越L 車機為銀河OS / OneOS（Android 11），安裝前需在車機設定中開啟「允許安裝未知來源應用」。
2. **設定車輛**：開啟主應用，授予藍牙 / 位置 / 麥克風權限；先在**設定 → 關於**連點版本號 7 次解鎖開發者選項，再進入**設定 → 左側「車輛」→ 車輛屬性 → 車型屬性設定**，選擇 **博越L · FX11**（車橋內建 `boyue_l_fx11` profile）並**儲存設定**；進入**「車輛掃描」**頁點**右上角設定**，車橋連線狀態顯示 READY 即正常。
3. **連接 iPhone**：USB 傳輸線連接即可使用（首次 USB 連線前需依下方說明用 ADB 放行一次 VPN）。一般 Android 會彈出「VPN 連線請求」，博越L（銀河OS / OneOS 車機）通常不彈此視窗；無線方式先連車機內建熱點、完成一次藍牙配對，再依設定裡連線引導操作，**無線連線無需 ADB 授權**。

> ⚠ **博越L 用 USB 連接 CarPlay 必做：先用 ADB 放行 VPN（否則 USB 連不上 CarPlay）。**此操作**僅 USB 連線需要**，藍牙 / 無線連線不需要。首次 USB 連線之前，車機連電腦開啟 ADB 偵錯並執行：
>
> ```
> adb shell appops set com.shihab.diplay ACTIVATE_VPN allow
> ```
>
> 若使用 ATV Tools 等**無線 ADB**（手機連車機），在其終端機執行（無需 `adb shell` 前綴）：`appops set com.shihab.diplay ACTIVATE_VPN allow`
>
> 執行一次即可長期生效。應用程式內連線說明頁也會顯示這條指令，車橋若有車機 ADB 權限也會嘗試自動授權；換裝不同套件名稱的版本後需對新名稱再執行一次。

> **裝過其他 DiPlay / 車橋？請先解除安裝再裝。**本倉庫主應用與上游原版 DiPlay 等改編版共用套件名稱（`com.shihab.diplay`），簽章不同，未解除安裝舊版會提示「應用程式未安裝」；即使名稱不同、能並存的其他版本，也會搶佔 USB / 音訊 / 無線連線導致衝突。解除安裝方法：車機「設定 → 應用程式管理」找到舊版逐个解除安裝，或用 `adb uninstall com.shihab.diplay` / `adb uninstall com.geely.desktop.vehicle.bridge`（其他版本以實際名稱為準）。解除安裝會清除舊版設定，裝好後依上面步驟重新設定一次即可；本倉庫自己的版本之間可直接覆蓋升級（簽章一致）。

📘 **詳細圖文教學（含可讀欄位與排障表）**：[吉利安裝說明（簡體中文）](../user/GEELY-INSTALL.zh-CN.md)。博越L 與星越L 的安裝步驟相同，差別在「車型屬性設定」中選擇的 profile 不同。

## 02 博越L 豎屏適配要點

- **豎屏顯示**：CarPlay 以豎屏視窗顯示。**設定 → 顯示**可調解析度、影格率、圖示 / 文字大小與介面尺寸（介面尺寸只改 DiPlay 控制項，不改 CarPlay 畫面幾何）。
- **旋轉**：博越L 為固定豎屏，不需要「隨螢幕旋轉」；該選項（`carplay_rotation`）是給可轉屏車機使用的正方形畫面方案，開啟後旋轉時重繪而不重新連線，下次連線生效。
- **側欄**：豎屏下側欄預設位於螢幕底部，可在連線中選單顯示 / 隱藏，詳見[側欄說明](../user/SIDE_PANEL.md)。
- **儀表 / HUD**：博越L 的儀表通道（DIM / 副屏）依實測機型識別（`FX11_LOW`）限定，相關開關預設關閉，需自行測試並自行對齊安全區域；詳見[相容性說明](../user/COMPATIBILITY.md)。
- **無線熱點**：博越L（FX11）原廠熱點受 TBOX 權限隔離，無線優先使用車機自建熱點；熱點與連線細節見[安裝說明](../user/INSTALL.md)與[相容性](../user/COMPATIBILITY.md)。
- **檢視區域**：需要自訂畫面安全區域時見[檢視區域](../user/VIEW_AREAS.md)。

## 03 下載與更新

| 檔案 | 說明 |
|---|---|
| [Diplay-Geely-25-XingYue-L-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Diplay-Geely-25-XingYue-L-v0.2.22.5.apk) | 主應用（CarPlay 投放） |
| [Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/Geely-25-XingYue-L-Vehicle-Bridge-v0.2.22.5.apk) | 車輛資料車橋（唯讀車速 / 續航 / 溫度） |
| [SHA256SUMS.txt](https://github.com/tianwenbro/DiPlay-GeeLy/releases/download/v0.2.22.5/SHA256SUMS.txt) | 發佈包校驗和 |

> 檔名中的 `25-XingYue-L` 是歷史命名（與目前目標車型無關），內容為同一套主應用；博越L 的適配在 `feat/geely-bridge` 分支繼續推進。

升級直接覆蓋安裝即可保留設定（兩包簽章一致），**請勿解除安裝重裝**（會遺失設定）。歷史版本與校驗檔見 [Releases](https://github.com/tianwenbro/DiPlay-GeeLy/releases)。

## 04 適用範圍

- **主要目標機型**：吉利博越L 2023 款（FX11 平台，約 13.2 吋豎屏，銀河OS / OneOS，Android 11）。
- **吉利車橋覆蓋車型**：博越L FX11、銀河 L6、星越L KX11、G636 等吉利系（車橋內建 4 份 profile，依車型自動識別或手動選擇）。
- **參考驗證機型**：星越L 2025 款攬星（KX11），v0.2.22.5 在該車機完成實車安裝與驗證；同平台能力可參考。
- 其他吉利 / ECARX 車機可以嘗試安裝，但未做完整驗證；**非吉利車型請使用[上游原版 DiPlay](https://github.com/shihabal3amri/DiPlay)**。
- 不修改車機韌體；首次 USB 連線需要一次 ADB 授權，無線連線不需要。

## 05 模組職責邊界

主工程依「協定 / Android 整合 / 應用殼 / 車輛橋」四層拆分，**相依方向固定為 `app → host → protocol`，`vehicle-bridge` 完全獨立**。新增程式碼必須落到對應層，禁止反向相依與跨層呼叫。

| 模組 | 職責 | 可相依 | 禁止事項 |
|---|---|---|---|
| `engine/` | CarPlay / AirPlay 協定堆疊、IAP2 連線、USB / Wi-Fi / 藍牙傳輸、音視訊編解碼與媒體管線、熱點與無線協調、HUD 資料模型 | Android 平台與第三方函式庫 | 不放 Activity / 頁面、SharedPreferences 業務邏輯、車型判斷；不引用 `host`、`app` |
| `app/` | Android 整合層：`CarPlayController` 工作階段編排、前景 / 背景服務、音訊焦點與車廠音訊注入（`FactoryAudioProfile`）、車輛屬性與車橋用戶端、方向盤按鍵、診斷匯出、設定持久化、共用字串與圖示資源 | `protocol` | 不宣告 Activity（頁面全部在 `app`）；不引用 `app` 的類別 |
| `app/` | 唯一應用殼：全部頁面與入口（`DiPlayActivity`、`CarPlayHostActivity`、`CarPlayScreen`、`AdbClusterActivity` 等）、清單 / 權限 / 元件、應用層級資源、車機宿主（`androidx.car.app.projected`）、打包簽章與版本 
| `vehicle-api/` | 不同車機韌體的統一抽象（只放契約）：車橋 AIDL（`IVehicleProperties`、`IVehicleSteeringCallback`）、typed client 門面（`VehicleBridgeClient` / `VehicleSteeringClient` / `VehicleProjectionClient`）、車型 profile 與探針 DTO | 僅 Android 平台 | 不含實作、UI、服務、資源、CarPlay；不依賴 `app` / `engine` / `vehicle-bridge` |
| `vehicle-bridge/` | 獨立安裝的車輛屬性**唯讀**橋：GD / OneOS 車輛 AIDL → 車速、續航、溫度、檔位等車輛屬性；預設車型表在橋內 | `vehicle-api`（僅契約） | 不含 CarPlay；不與主工程共用程式碼；唯讀、不寫入車輛設定 |
| `scripts/` | CI 與發佈輔助腳本（公開樹檢查、下載統計、韌體 action 對應） | — | 不承載應用邏輯 |
| `docs/` | 使用者與開發文件；`docs/readme/` 多語言 README；`docs/assets/` 截圖 | — | — |
| `.github/` | CI：`android.yml`（單元測試 + lint + 打包）、`release.yml`、`build-android-tv.yml`、`pages.yml`（建置 `docs/` 網站） | — | — |

**跨層約定**

- 頁面之間 / 服務啟動頁面統一走 `app` 內的型別化入口（`ui/nav/PageIntents.kt`，編譯器可檢查，不依賴對外開放的 Intent filter）。
- 車輛屬性只經車橋 AIDL（`IVehicleProperties`）讀取，主應用不直接存取車廠私有服務。
- 車廠音訊差異透過 `protocol` 的 `FactoryAudioProfile` 介面注入，由 `app` 提供實作；`protocol` 不感知車廠身分。
- 協定層新增能力先加介面，再於 `host` 適配，最後才在頁面暴露開關。
- 不要新增 `common` / `shared` / `utils` / `base` 之類的共用模組（模組化已移除）；新類型放哪一層必須在 PR 說明理由。
- 模組化改造（`shared → protocol`、`common → host`、雙殼合併為 `app`、`vehicle-probe` 拆入 `host` / `app`）已於 2026-11-20 完成，執行記錄見[模組化計畫](../dev/MODULARIZATION-PLAN.zh-CN.md)。
- 車橋隔離（把車型差異繼續從 `host` 收進車橋）仍在推進，目標與遷移清單見[車橋隔離改造計畫](../dev/VEHICLE-BRIDGE-ISOLATION.md)。

## 06 建置與版本

- 本機建置（Windows 用 `.\gradlew.bat`）：

```sh
./gradlew :protocol:testDebugUnitTest :app:testDebugUnitTest \
  :app:lintDebug :app:assembleDebug
```

- 版本號統一來自 [gradle.properties](../../gradle.properties) 的 `GEELY_VERSION_NAME`，主應用與車橋共用。
- 產物：`Diplay-Geely-25-XingYue-L-v<版本>.apk`（debug 為 `…-hud-test.apk`）與 `Geely-25-XingYue-L-Vehicle-Bridge-v<版本>.apk`。
- CarPlay 配件身分檔案（`offline-mfi/identity.pk8`、`certificate.p7b`）與 release 簽章金鑰**不在倉庫內**，需本機自備；一般原始碼 / CI 建置預設不配置身分。建置細節見 [BUILD.zh-TW.md](../dev/BUILD.zh-TW.md)。
- 同步上游：`git fetch upstream && git merge upstream/main`。

## 07 文件

- 吉利適配：[吉利安裝說明（簡體中文）](../user/GEELY-INSTALL.zh-CN.md) · [車橋隔離改造計畫](../dev/VEHICLE-BRIDGE-ISOLATION.md) · [模組化計畫與執行記錄](../dev/MODULARIZATION-PLAN.zh-CN.md)
- 繁體中文文件：[安裝與連線](../user/INSTALL.zh-TW.md) · [設定與疑難排解](../user/SETTINGS.zh-TW.md) · [隱私權與診斷](../user/PRIVACY.zh-TW.md) · [從原始碼建置](../dev/BUILD.zh-TW.md) · 驗證紀錄 · [翻譯維護](../dev/LOCALIZATION.zh-TW.md)
- 通用（繼承自上游，英文）：[安裝與連線](../user/INSTALL.md) · [相容性與疑難排解](../user/COMPATIBILITY.md) · [隱私權](../user/PRIVACY.md) · 驗證 · [第三方聲明](../dev/THIRD_PARTY_NOTICES.md) · [安全性政策](../dev/SECURITY.md)
- 顯示相關：[側欄](../user/SIDE_PANEL.md) · [檢視區域](../user/VIEW_AREAS.md)
- 其他語言 README：[English](README.en.md) · [简体中文](../../README.md)

## 08 來源與致謝

本專案基於 [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay)（GPL-3.0），其上游源於 [xcertplay](https://github.com/shilapi/xcertplay)；主畫面 / 設定與網站改編自 [DiAuto](https://github.com/shihabal3amri/DiAuto)（AGPL-3.0，授權見 `docs/licenses`）。

來源聲明：吉利適配中的 `host/vehicle` 車輛屬性讀取、車輛地圖投放與吉利方控支援（`host`）、ECARX 熱點讀取與音訊協調（`protocol`）及方向盤設定上傳介面，程式碼取自 [carlito12345/DiPlay](https://github.com/carlito12345/DiPlay) fork（GPL-3.0，同樣基於 shihabal3amri/DiPlay），原始碼中的 `carlito |` 註解與車輛 profile 作者標記依授權要求保留。單獨安裝的 `vehicle-bridge` APK 為獨立實作，不含該 fork 程式碼。

吉利相關新增：ECARX 原廠熱點處理、吉利方向盤按鍵對應與按鍵辨識、HUD / 儀表導航投放及可編輯版面、全螢幕地圖投放至儀表、吉利音訊路由，以及用於讀取原廠車輛屬性的車況橋接（已併入 `host/vehicle`）。

## 09 免責聲明

本專案為非官方第三方專案，與吉利汽車、億咖通（ECARX）、蘋果（Apple）無關聯、未獲其官方認可或授權。CarPlay 是 Apple Inc. 的商標。向車機側載第三方應用程式可能影響車機穩定性、OTA 與整車保固，請自行評估。**請停車操作，行車安全第一**；應用程式顯示的資訊僅供參考，以車輛儀表與交通號誌為準。軟體依「現狀」提供，不附帶任何擔保。

本專案仍非 Apple 認證產品，APK 內建從公開 Carlinkit 韌體提取的實驗性配件身分，詳見[第三方聲明](../dev/THIRD_PARTY_NOTICES.md)。倉庫原始碼與公開原始碼包不含配件身分與 Android 簽章金鑰。
