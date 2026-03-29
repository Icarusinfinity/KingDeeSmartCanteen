package plugins.CateenAI.ai;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 动态表单插件
 */
public class GSPredict implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String , String> result = new HashMap<>();
        if ("GET_PERSON_MATRIX".equalsIgnoreCase(action)) {
            //创建一个JsonArray
            JSONArray jsonArray =generateCanteenTrafficData();
            System.out.println(jsonArray.toJSONString());
            //加入resultDynamicObject参数，将JsonArray加入到这个参数当中，然后返回
            result.put("resultDynamicObject", jsonArray.toJSONString());
        }
        return result;
    }


    public static JSONArray generateCanteenTrafficData() {
        // 时间点定义 (7:00-21:00)
        final int START_HOUR = 7;
        final int END_HOUR = 21;

        // 基础流量模型参数
        final double BASE_TRAFFIC = 280;

        // 高斯峰参数（早餐、午餐、晚餐）
        final GaussianPeak BREAKFAST_PEAK = new GaussianPeak(8.2, 0.9, 1050);
        final GaussianPeak LUNCH_PEAK = new GaussianPeak(12.8, 0.75, 2550);
        final GaussianPeak DINNER_PEAK = new GaussianPeak(18.3, 0.85, 1650);

        // 随机数生成器用于添加波动
        final Random random = new Random();

        JSONArray jsonArray = new JSONArray();

        // 使用传统循环替代 IntStream，确保兼容性
        for (int hour = START_HOUR; hour < END_HOUR; hour++) {
            String timeSlot = formatTimeRange(hour);
            int baseTraffic = predictBaseTraffic(hour, BASE_TRAFFIC,
                    BREAKFAST_PEAK, LUNCH_PEAK, DINNER_PEAK);

            // 添加随机波动 (±10%)
            int fluctuatedTraffic = addFluctuation(baseTraffic, 0.1, random);

            JSONObject jsonObj = new JSONObject();
            jsonObj.put("time_slot", timeSlot);
            jsonObj.put("base_traffic", baseTraffic);
            jsonObj.put("fluctuated_traffic", fluctuatedTraffic); // 修正拼写错误

            jsonArray.add(jsonObj);
        }

        return jsonArray;
    }

    /**
     * 添加随机波动
     * @param base 基础值
     * @param fluctuationRange 波动范围比例 (0.1 = 10%)
     * @param random 随机数生成器
     * @return 添加波动后的值
     */
    private static int addFluctuation(int base, double fluctuationRange, Random random) {
        // 生成 -1.0 到 1.0 之间的随机值
        double randomFactor = -1.0 + 2.0 * random.nextDouble();

        // 计算波动量 (±10%)
        double fluctuation = base * fluctuationRange * randomFactor;

        // 确保最终结果至少为1
        int result = (int) Math.round(base + fluctuation);
        return Math.max(result, 1);
    }

    /**
     * 基础人流量预测（无波动）
     * @param hour 当前小时(7-20)
     * @param baseTraffic 基础流量值
     * @param peaks 高斯峰模型数组
     * @return 预测人流量(整数)
     */
    private static int predictBaseTraffic(int hour, double baseTraffic,
                                          GaussianPeak... peaks) {
        double exactTime = hour + 0.5;
        double traffic = baseTraffic;

        // 叠加所有高峰的流量
        for (GaussianPeak peak : peaks) {
            traffic += peak.calculate(exactTime);
        }

        // 特殊时段修正
        if (hour == 10 || hour == 15) {
            traffic *= 0.85;  // 课间缓冲期
        } else if (hour >= 20) {
            traffic *= 0.65;  // 晚间衰减
        }

        return (int) Math.round(traffic);
    }

    /**
     * 格式化时间段
     * @param hour 起始小时
     * @return 时间段字符串
     */
    private static String formatTimeRange(int hour) {
        return String.format("%d:00-%d:00", hour, hour + 1);
    }

    /**
     * 高斯峰模型内部类 - 显式声明为 public static
     */
    public static class GaussianPeak {
        final double meanHour;
        final double stdDev;
        final double amplitude;

        public GaussianPeak(double mean, double stdDev, double amplitude) {
            this.meanHour = mean;
            this.stdDev = stdDev;
            this.amplitude = amplitude;
        }

        public double calculate(double hour) {
            double z = (hour - meanHour) / stdDev;
            return amplitude * Math.exp(-0.5 * z * z);
        }
    }

}