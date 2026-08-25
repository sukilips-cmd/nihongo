# 和語塾 功能規格書 v0.1.0

## 1. 目標
- 使用者：Khaled，多鄰國程度（會部分生活單字，不熟假名）
- 終點：JLPT N5 級別 + 民國 116 年 2 月赴日生活會話可用
- 原則：生動活潑不枯燥、零營運費用、完全離線可用、不在乎 APK 大小

## 2. 學習路徑
1. 五十音：平假名 → 片假名 → 濁／半濁 → 拗音 → 促音／長音；筆順、聽辨、混淆專攻（ぬ/め、シ/ツ、ソ/ン）
2. 詞彙：N5 約 800 字；多鄰國已會單字匯入後標「已會念、待學寫」
3. 文法：N5 約 90 句型
4. 漢字：N5 約 100 字
5. 旅日會話：約 300 句，8 場景（機場、電車、飯店、便利商店、餐廳、問路、購物、緊急），分「要會說／聽懂即可」
6. 模擬試題：文字語彙、文法、讀解、聽解

## 3. 核心系統
- SRS（SM-2）貫穿全部內容；答錯項目 5 分鐘／當日／隔日三次重現
- 交錯練習、主動回想優先、生成式造句
- 出發倒數與每日配額自動反推
- 進度儀表板：五面向掌握率、弱點雷達圖、N5 就緒度
- 錯題本（復仇戰）、自訂字集、學習日誌
- 備份匯出／匯入 JSON、Anki 牌組匯入／匯出

## 4. 趣味機制
- 旅日劇情線：逐站解鎖任務、蓋章通關
- NPC 分支對話樹（離線）；本地小模型（Gemma 系列）為輔；付費 API 純選配
- XP、連續天數、成就徽章、每日 10 分鐘任務卡、每週挑戰
- 假名記憶插圖與口訣
- 出發倒數里程碑（120／90／60／30 天）解鎖章節
- 每週回顧信、語音日記

## 5. 語音與辨識（全免費）
- 內建 Android TTS（ja-JP）即時朗讀；VOICEVOX 預先產生真人級音檔內建
- 語速 0.5x–1.3x；影子跟讀（錄音對照）
- 語音辨識：Android SpeechRecognizer 離線日語包；Vosk 為 v1.x 加值
- 手寫辨識：ML Kit Digital Ink 或 KanjiVG 筆畫比對

## 6. 離線資源
- JMdict 辭典、KanjiVG 筆順、Tatoeba 例句、音調（ピッチアクセント）標記
- 文化小知識卡、隨身卡片（過敏／藥物）、數字金額專練、時間日期專練、緊急用語包

## 7. 技術架構
- Kotlin 2.0.20、Jetpack Compose（BOM 2024.09）、Material 3、Navigation Compose 2.8
- Room 2.6.1（KSP）、DataStore Preferences、kotlinx-serialization
- minSdk 26、targetSdk 34；GitHub Actions 建置
- 內容表：kana、vocab、grammar、kanji、phrase、question（`item_id` 主鍵）
- 進度表：review_state（itemType + itemId 複合鍵）、session_log、mistake、user_stats
- 教材以 assets/seed/*.json 首次匯入，之後版本以 REPLACE 增量更新

## 8. 版本路線
v0.1 骨架 → v0.2 五十音 → v0.3 會話＋詞彙 → v0.4 文法 → v0.5 漢字 → v0.6 題庫 → v1.0 衝刺模式與整合
