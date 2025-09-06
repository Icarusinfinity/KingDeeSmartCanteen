package plugins.CateenAI.ai;

import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;

import java.math.BigDecimal;
import java.util.HashMap;

public class GetCanteenNewsList4 implements IGPTAction {

    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String,String> returnData = new HashMap<>();
        if ("GET_CANTEEN_NEWS_LIST".equalsIgnoreCase(action)) {
            // 添加下拉值对应内容
            Map<String, String> map = new HashMap<>();
            map.put("0", "新闻资讯");
            map.put("1", "食堂公告");
            map.put("2", "食堂招聘");
            LocalDateTime currentTime = LocalDateTime.now();
            // 获取7天前的时间
            LocalDateTime sevenDaysAgo = currentTime.minusDays(7);
            // 格式化输出
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedSevenDaysAgo = sevenDaysAgo.format(formatter);
            Date sevenDaysAgoDate = Date.from(sevenDaysAgo.atZone(ZoneId.systemDefault()).toInstant());
            // 根据过滤条件获取新闻列表
            DynamicObject[] dynamicObjects = BusinessDataServiceHelper.load("up14_news",
                                                                            "number," +
                                                                            "name," +
                                                                            "up14_combofield," +
                                                                            "up14_store," +
                                                                            "createtime," +
                                                                            "up14_numbers," +
                                                                            "up14_textfield1," +
                                                                            "up14_textfield",
                                                                            new QFilter[]{new QFilter("createtime", QCP.large_than, sevenDaysAgoDate)});

            // 将DynamicObject添加进JSONArray，为提示词内容输入
            JSONArray jsonArrayResult = new JSONArray();
            for (DynamicObject dynamicObject : dynamicObjects) {
                JSONObject jsonObjectResult = new JSONObject();
                jsonObjectResult.put("number", dynamicObject.getString("number"));
                jsonObjectResult.put("name", dynamicObject.getString("name"));
                jsonObjectResult.put("type", map.get(dynamicObject.getString("up14_combofield")));
                jsonObjectResult.put("unit", dynamicObject.getString("up14_store"));
                jsonObjectResult.put("createtime", dynamicObject.getString("createtime"));
                jsonObjectResult.put("look", dynamicObject.getString("up14_numbers"));
                jsonObjectResult.put("content", dynamicObject.getString("up14_textfield1"));
                jsonObjectResult.put("link", dynamicObject.getString("up14_textfield"));
                jsonArrayResult.add(jsonObjectResult);
            }
            returnData.put("resultArray", jsonArrayResult.toJSONString());
            // 获取用户数据
            String fields="number,up14_tname,up14_stelephonefield";
            DynamicObject dynamicObjectUser = BusinessDataServiceHelper.loadSingle("up14_student",fields, new QFilter[]{new QFilter("id", QCP.equals, RequestContext.get().getCurrUserId())});
            if (dynamicObjectUser != null) {
                returnData.put("xuehao", dynamicObjectUser.getString("number"));
                returnData.put("name", dynamicObjectUser.getString("up14_tname"));
                returnData.put("phoneNumber", dynamicObjectUser.getString("up14_stelephonefield"));
            }
        }
        return returnData;
    }

}