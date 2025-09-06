package plugins.CateenAI.business;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProductionDateCalculator {
    // 扩展汉字数字映射
    private static final Map<String, Integer> NUMBER_MAP = new HashMap<>();
    static {
        NUMBER_MAP.put("零", 0); NUMBER_MAP.put("一", 1); NUMBER_MAP.put("二", 2);
        NUMBER_MAP.put("三", 3); NUMBER_MAP.put("四", 4); NUMBER_MAP.put("五", 5);
        NUMBER_MAP.put("六", 6); NUMBER_MAP.put("七", 7); NUMBER_MAP.put("八", 8);
        NUMBER_MAP.put("九", 9); NUMBER_MAP.put("十", 10); NUMBER_MAP.put("百", 100);
    }


    /**
     * 根据保质期计算生产日期
     * @param shelfLifeStr 保质期字符串，如"1年3个月28天"
     * @param referenceDate 参考日期（通常为当前日期）
     * @return 生产日期
     */
    public static LocalDateTime calculateProductionDate(String shelfLifeStr, LocalDateTime referenceDate) {
        // 使用数组作为容器
        final int[] years = {0};
        final int[] months = {0};
        final int[] days = {0};

        // 改进的正则表达式：匹配"数字+单位"的组合（支持连续格式）
        String regex = "(\\d+|[零一二三四五六七八九十百]+)(年|个月|天)";
        Matcher matcher = Pattern.compile(regex).matcher(shelfLifeStr);

        while (matcher.find()) {
            String numberPart = matcher.group(1);  // 数字部分
            String unitPart = matcher.group(2);    // 单位部分

            int value = parseNumber(numberPart);

            // 根据单位累加值
            switch (unitPart) {
                case "年": years[0] += value; break;
                case "个月": months[0] += value; break;
                case "天": days[0] += value; break;
            }
        }

        // 计算生产日期 = 参考日期 - 保质期
        return referenceDate.minusYears(years[0])
                .minusMonths(months[0])
                .minusDays(days[0]);
    }

    // 解析数字（支持阿拉伯数字和汉字数字）
    private static int parseNumber(String numStr) {
        try {
            // 尝试解析阿拉伯数字
            return Integer.parseInt(numStr);
        } catch (NumberFormatException e) {
            // 解析汉字数字
            return parseChineseNumber(numStr);
        }
    }

    // 改进的汉字数字解析（支持10以上的数字）
    private static int parseChineseNumber(String chineseNum) {
        int result = 0;
        int temp = 0;
        int lastUnitValue = 1; // 最后一个单位的值（个位）

        for (int i = 0; i < chineseNum.length(); i++) {
            char c = chineseNum.charAt(i);
            String charStr = String.valueOf(c);

            if (NUMBER_MAP.containsKey(charStr)) {
                int value = NUMBER_MAP.get(charStr);

                if (value >= 10) { // 遇到单位（十、百）
                    if (temp == 0) temp = 1; // 如"十"前面无数，视为1
                    result += temp * value;
                    temp = 0;
                    lastUnitValue = value;
                } else { // 普通数字
                    temp = temp * 10 + value;
                }
            }
        }

        // 处理最后剩余的数字（如"十二"的2）
        result += temp;

        // 处理特殊情况（如"十"单独出现）
        if (result == 0 && chineseNum.contains("十")) {
            return 10;
        }

        return result;
    }


}
