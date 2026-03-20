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

## 總結

這是一個**程式作業/面試題**性質的專案，目標是不依賴任何 XML 解析庫，純粹用堆疊（Stack）資料結構來手動驗證 XML 標籤的合法性。程式碼簡潔，邏輯清晰。
