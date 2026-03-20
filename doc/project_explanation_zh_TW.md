# 專案說明：XMLConverter（XML 驗證器）

## 專案概述

這是一個 **簡易 XML 標籤驗證器**，用來檢查 XML 字串中的標籤是否正確配對與巢狀嵌套。這是一個 **Java Maven 專案**（使用 Spring Boot 架構），以命令列方式執行。

## 核心功能

驗證器會檢查兩個規則：

1. **標籤配對**：每個開啟標籤必須有對應的關閉標籤，且字串內容完全一致
2. **正確巢狀**：標籤必須正確嵌套（先開的後關）

**特殊行為：**
- 標籤比對是用**完全字串比對**，包含屬性在內
- `<People age="1">` **不會**匹配 `</People>`（字串不同）
- `<People age="1">` **會**匹配 `</People age="1">`（字串相同）
- 不使用任何 XML 函式庫或正規表達式

## 核心演算法（Stack 堆疊法）

位於 `SimpleXmlValidator.java`，邏輯如下：

1. 逐字元遍歷字串
2. 遇到 `<` 時，擷取到 `>` 之間的內容
3. 若為關閉標籤（以 `/` 開頭）：從堆疊 pop 出來比對
4. 若為開啟標籤：push 進堆疊
5. 最後堆疊為空 → 合法；否則不合法

## 專案結構

```
XMLJava/
├── src/main/java/com/yen/XMLJava/
│   ├── Validator/SimpleXmlValidator.java   # 核心驗證邏輯
│   ├── Model/TestCase.java                 # 測試案例資料模型
│   └── XmlJavaApplication.java             # 主程式入口 + 測試執行器
├── src/test/java/com/yen/XMLJava/
│   └── SimpleXmlValidatorTest.java         # JUnit 5 單元測試
└── pom.xml
```

另外 `ref/` 資料夾下有一個參考實作（`BoostDraftCodingAssignmentJava`），是這個作業的原始題目範本。

## 如何執行

需要 Java 17+ 和 Maven，執行方式：

```bash
./mvnw compile exec:java -Dexec.mainClass="com.yen.XMLJava.XmlJavaApplication" -q
```

會輸出 14 個測試案例的驗證結果，例如：
```
OK  <Design><Code>hello world</Code></Design>: Valid
OK  <Design><Code>hello world</Code></Design><People>: Invalid
...
Result: 14/14
```

執行單元測試：

```bash
./mvnw test
```

## SimpleXmlValidator.java 詳細說明

檔案位於 `XMLJava/src/main/java/com/yen/XMLJava/Validator/SimpleXmlValidator.java`

### 整體架構

這個類別只有兩個靜態方法，沒有任何實例狀態：

### `determineXml(String xml)` — 主方法（第 8-44 行）

**第 9-11 行：邊界處理**
- 若輸入為 `null` 或空字串，直接回傳 `true`（視為合法）

**第 13 行：建立堆疊**
- 使用 `ArrayDeque<String>` 作為堆疊，用來追蹤目前尚未關閉的開啟標籤

**第 16-41 行：主迴圈，逐字元掃描**

遇到 `<` 時（第 17 行）：
1. **第 18-21 行**：呼叫 `findClosingBracket()` 找對應的 `>`，找不到就回傳 `false`（標籤不完整，例如 `<tag`）
2. **第 23-26 行**：擷取 `<` 和 `>` 之間的內容。若內容為空（即 `<>`），回傳 `false`
3. **第 28-32 行（關閉標籤）**：若內容以 `/` 開頭，代表是關閉標籤。取出 `/` 後面的字串，與堆疊頂端比對：
   - 堆疊為空（沒有對應的開啟標籤）→ `false`
   - `pop` 出來的值與關閉標籤不相符 → `false`
4. **第 33-35 行（開啟標籤）**：否則視為開啟標籤，整段內容 push 進堆疊

遇到非 `<` 的字元時（第 38-40 行）：
- 直接跳過，不處理純文字內容

**第 43 行：最終判斷**
- 堆疊為空 → 所有標籤都正確配對 → `true`
- 堆疊不為空 → 有未關閉的標籤 → `false`

### `findClosingBracket(String xml, int start)` — 輔助方法（第 46-53 行）

從 `start + 1` 的位置開始往後找第一個 `>` 字元，回傳其索引。找不到則回傳 `-1`。

### 執行範例（以圖解說明流程）

以 `<a><b>text</b></a>` 為例：

| 步驟 | 遇到 | 動作 | 堆疊狀態 |
|------|------|------|---------|
| 1 | `<a>` | push `"a"` | `[a]` |
| 2 | `<b>` | push `"b"` | `[b, a]` |
| 3 | `text` | 跳過 | `[b, a]` |
| 4 | `</b>` | pop → `"b"` == `"b"` ✓ | `[a]` |
| 5 | `</a>` | pop → `"a"` == `"a"` ✓ | `[]` |
| 結果 | 堆疊為空 → **Valid** | | |

再看 `<People age="1">hello</People>` 的情況：

| 步驟 | 遇到 | 動作 | 堆疊狀態 |
|------|------|------|---------|
| 1 | `<People age="1">` | push `"People age=\"1\""` | `[People age="1"]` |
| 2 | `hello` | 跳過 | `[People age="1"]` |
| 3 | `</People>` | pop → `"People age=\"1\""` != `"People"` ✗ | — |
| 結果 | 字串不匹配 → **Invalid** | | |

這就是為什麼帶屬性的標籤會被判為無效——因為開啟標籤把整個 `People age="1"` 當作標籤名稱存入堆疊，而關閉標籤只有 `People`，兩者不相等。

## 總結

這是一個**程式作業/面試題**性質的專案，目標是不依賴任何 XML 解析庫，純粹用堆疊（Stack）資料結構來手動驗證 XML 標籤的合法性。程式碼簡潔，邏輯清晰。
