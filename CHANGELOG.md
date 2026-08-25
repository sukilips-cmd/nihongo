# CHANGELOG

## v0.1.0 — 骨架版（民國 115 年 8 月 25 日）
- 專案建立：Kotlin 2.0.20 / Jetpack Compose / Room 2.6.1 / DataStore / kotlinx-serialization，minSdk 26
- GitHub Actions：push 即建置 Debug APK；tag `v*` 自動 Release
- 資料庫：kana / vocab / grammar / kanji / phrase / question 六張內容表；review_state / session_log / mistake / user_stats 四張進度表
- SRS：SM-2 演算法，答錯 10 分鐘後重現；7 項單元測試通過
- 首次啟動自動匯入 assets/seed JSON
- 五個分頁：首頁（出發倒數、連續天數、XP、待複習、N5 就緒度）、五十音（平／片假名 × 清濁半拗四組，208 字，點擊看口訣、聽發音）、學習（單字／文法／漢字／旅日會話四分頁）、測驗（隨堂測驗、錯題本、練習紀錄）、設定（主題、出發日、每日目標、語速）
- 通用閃卡練習：先想再翻，四級自評寫回 SRS，完成頁依成績給日文鼓勵
- 夜間模式：跟隨系統／淺色／夜間三選一，Material 3 配色
- TTS：日語朗讀，語速 0.5x–1.3x
- 範例內容：單字 10、文法 10、漢字 10、會話 10（8 場景）、題目 10（四題型）
