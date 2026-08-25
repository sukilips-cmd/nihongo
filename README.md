# 和語塾 Nihongo — v0.1.0（骨架版）

從零到 JLPT N5 與旅日生活會話的 Android 學習 App。

## 建置
- 推到 GitHub `main` 分支即自動建置（`.github/workflows/build.yml`），APK 在 Actions → Artifacts。
- 打 `v*` 標籤會自動建立 Release 並附上 APK。
- 本機：Android Studio 開啟即可，或 `./gradlew assembleDebug`。

## 專案結構
```
app/src/main/java/com/sukilips/nihongo/
  NihongoApp.kt          Application：DB / Repository / Settings / TTS 單例
  MainActivity.kt        入口，套用主題（含夜間模式）
  data/                  Room 實體、DAO、資料庫、Seed 匯入、Repository
  core/srs/Sm2.kt        SM-2 間隔重複演算法（附單元測試）
  core/tts/              Android TTS（ja-JP）封裝
  core/settings/         DataStore 使用者設定
  ui/theme/              Material 3 淺色／夜間配色
  ui/nav/                底部五分頁導航
  ui/screens/            首頁、五十音、學習、練習、測驗、錯題本、設定
app/src/main/assets/seed/  教材 JSON（首次啟動匯入 Room）
```

## 版號路線
| 版本 | 內容 |
|---|---|
| v0.1.0 | 全系統骨架、SRS 引擎、五十音表 208 字、各模組範例資料 |
| v0.2 | 五十音完整教學：記憶插圖、口訣、筆順（KanjiVG）、聽辨、混淆對決、手寫辨識 |
| v0.3 | 旅日會話 300 句 + N5 詞彙 800 字、VOICEVOX 真人語音包、多鄰國匯入 |
| v0.4 | N5 文法 90 句型、造句練習、情境劇情線 |
| v0.5 | N5 漢字 100 字、JMdict 離線辭典 |
| v0.6 | N5 模擬試題 10 套、聽解音檔、計時計分、弱點出題 |
| v1.0 | 衝刺模式、影子跟讀、語音辨識、成就系統、Widget、備份匯出 |

詳細規格見 `docs/SPEC.md`，變更紀錄見 `CHANGELOG.md`。
