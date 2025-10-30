package com.zjkj.booster.util;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 字符串处理相关 API
 *
 * @author itfinally
 */
public class Strings {
    private static final Pattern NUMERIC_MATCHER = Pattern.compile("^[+\\-]?[\\d.]+$");


    /**
     * 判断给出的字符串是否为空
     *
     * @param string 字符串参数
     * @return true 则为空
     */
    public static boolean isBlank(String string) {
        return Objects.isNull(string) || string.trim().isEmpty();
    }

    /**
     * 判断给出的字符串是否不为空
     *
     * @param string 字符串参数
     * @return true 则为非空
     */
    public static boolean isNotBlank(String string) {
        return Objects.nonNull(string) && !string.trim().isEmpty();
    }

    /**
     * 判断某个字符串是否存在指定的子串
     *
     * @param string    需要判断的字符串
     * @param sequences 子串
     * @return true 即字符串存在目标子串
     */
    public static boolean contains(String string, CharSequence... sequences) {
        Objects.requireNonNull(sequences, "字符串不能为空列表");
        Objects.requireNonNull(sequences, "子串列表不能为空列表");

        return Arrays.stream(sequences).anyMatch(string::contains);
    }

    /**
     * 判断字符串的内容是否数字
     *
     * @param string 需要判断的字符串
     * @return true 即字符串是数字字符串
     */
    public static boolean isNumeric(String string) {
        return isNumeric(string, false);
    }

    /**
     * 判断字符串的内容是否数字
     *
     * @param string  需要判断的字符串
     * @param justInt 设置为 true 则浮点数也不属于数字
     * @return true 即字符串是整数或浮点数字符串
     */
    public static boolean isNumeric(String string, boolean justInt) {
        if (isBlank(string)) {
            return false;
        }

        String point = ".";
        if (justInt && string.contains(point)) {
            // 只允许整数时, 只要出现小数点就 false
            return false;
        }

        if (string.indexOf(point) != string.lastIndexOf(point)) {
            // 如果小数点的前置搜索与后置搜索的结果不一致, 必然是存在至少两个小数点, 同样 false
            return false;
        }

        boolean withNumber = string.chars().anyMatch(charCode -> 48 <= charCode && charCode <= 57);

        // 正则表达式省略了一大堆判断代码
        return withNumber && NUMERIC_MATCHER.matcher(string).find();
    }

    /**
     * 复制自 commons-lang3 , 对字符串首字母转换为大写, 其他字符不变
     *
     * @param str 需要转换的字符串
     * @return 转换后的字符串
     */
    public static String capitalize(final String str) {
        int strLen;
        if (Objects.isNull(str) || (strLen = str.length()) == 0) {
            return str;
        }

        final int firstCodepoint = str.codePointAt(0);
        final int newCodePoint = Character.toTitleCase(firstCodepoint);
        if (firstCodepoint == newCodePoint) {
            // already capitalized
            return str;
        }

        // 这里之所以用 int 数组是因为作者考虑到 unicode 的字节问题,
        // 假设字符串出现 emoji 这类四字节表示的字符亦不会出现类型溢出截断的问题.

        // cannot be longer than the char array
        final int[] newCodePoints = new int[strLen];
        int outOffset = 0;

        // copy the first codepoint
        newCodePoints[outOffset++] = newCodePoint;

        for (int inOffset = Character.charCount(firstCodepoint); inOffset < strLen; ) {
            final int codepoint = str.codePointAt(inOffset);
            // copy the remaining ones
            newCodePoints[outOffset++] = codepoint;
            inOffset += Character.charCount(codepoint);
        }

        return new String(newCodePoints, 0, outOffset);
    }

    public static String removeEnd(String str, String remove) {
        if (!isBlank(str) && !isBlank(remove)) {
            return str.endsWith(remove) ? str.substring(0, str.length() - remove.length()) : str;
        } else {
            return str;
        }
    }

    public static String toHexString(byte[] a, int start, int end) {
        if (a == null) {
            return null;
        }
        final int n = end - start;
        final char[] sa = new char[n * 2];
        for (int j = 0; j < n; j++) {
            final int i = start + j;
            int x = (a[i] >> 4) & 0xf;
            sa[j * 2] = (char) (x < 10 ? '0' + x : 'A' + x - 10);
            x = a[i] & 0xf;
            sa[j * 2 + 1] = (char) (x < 10 ? '0' + x : 'A' + x - 10);
        }
        return new String(sa);
    }

    public static String toHexString(byte[] a) {
        return a == null ? null : toHexString(a, 0, a.length);
    }
}
