package com.yen.XMLJava.Validator;

import java.util.ArrayDeque;
import java.util.Deque;

public class SimpleXmlValidator {

  // main method
  // use `stack` (Deque), check if a XML is with valid structure
  public static boolean determineXml(String xml) {
    if (xml == null || xml.isEmpty()) {
      return true;
    }

    Deque<String> stack = new ArrayDeque<>();
    int i = 0;

    while (i < xml.length()) {

      if (xml.charAt(i) == '<') {
        int closeIndex = findClosingBracket(xml, i);
        if (closeIndex == -1) {
          return false;
        }

        String tagContent = xml.substring(i + 1, closeIndex);
        // 擷取 < 和 > 之間的內容。若內容為空（即 <>），回傳 false
        if (tagContent.isEmpty()) {
          return false;
        }

        /**
         * 若內容以 / 開頭，代表是關閉標籤。取出 / 後面的字串，與堆疊頂端比對： - 堆疊為空（沒有對應的開啟標籤）→ false - pop 出來的值與關閉標籤不相符 → false
         */
        if (tagContent.charAt(0) == '/') {
          String tagName = tagContent.substring(1);
          if (stack.isEmpty() || !stack.pop().equals(tagName)) {
            return false;
          }
        }
        /** 否則視為開啟標籤，整段內容 push 進堆疊 */
        else {
          stack.push(tagContent);
        }

        i = closeIndex + 1;
      }


      else {
        i++;
      }


    }

    return stack.isEmpty();
  }

  // help func
  // 從 start + 1 的位置開始往後找第一個 > 字元，回傳其索引。找不到則回傳 -1。
  private static int findClosingBracket(String xml, int start) {
    for (int i = start + 1; i < xml.length(); i++) {
      if (xml.charAt(i) == '>') {
        return i;
      }
    }
    return -1;
  }
  
}
