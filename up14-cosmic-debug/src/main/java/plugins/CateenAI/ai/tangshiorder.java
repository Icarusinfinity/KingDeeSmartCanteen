package plugins.CateenAI.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;


public class tangshiorder implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String, String> result = new HashMap<>();
        if ("GET_JSON_STRING".equalsIgnoreCase(action)) {
            // 获取Json字符串

            String jsonResult = params.get("jsonResult").replaceAll("\\s*|\r|\n|\t", "");
            JSONObject resultJsonObject = null;
            try {
                resultJsonObject = JSON.parseObject(jsonResult);
            } catch (Exception ee) {
                jsonResult = jsonResult.substring(jsonResult.indexOf("\"dishName\"") - 1, jsonResult.indexOf("}") + 1);
                resultJsonObject = JSON.parseObject(jsonResult);
            }
            System.out.println("resultJsonObject: " + resultJsonObject);

            // 随机一个单据编号
            StringBuilder sb1 = new StringBuilder();
            for (int i = 1; i <= 10; ++i) {
                int ascii = 48 + (int) (Math.random() * 9);
                char c = (char) ascii;
                sb1.append(c);
            }


            // 提炼出json信息
            String dishName = resultJsonObject.getString("dishName");
            String number = resultJsonObject.getString("number");

            // 筛出该图书的基础资料，方便后续set到借书单据中
            QFilter qFilter = new QFilter("name", QCP.equals, dishName);
            String fields="up14_dishprice,up14_dpicturefield,up14_bname";
            DynamicObject dish  = BusinessDataServiceHelper.loadSingle("up14_dish",fields,new QFilter[]{qFilter});
            String name=dish.getString("name");
            BigDecimal price = dish.getBigDecimal("up14_dishprice");
            BigDecimal newPrice = price.multiply(new BigDecimal(number));
            String businessname=dish.getString("up14_bname");
            // new 一个 DynamicObject 表单对象
            DynamicObject dynamicObject = BusinessDataServiceHelper.newDynamicObject("up14_order");

            // 设置对应属性
            dynamicObject.set("up14_basedatafield1",dish);
            dynamicObject.set("billno",sb1);
            dynamicObject.set("up14_number2",number);
            dynamicObject.set("up14_name", name);
            dynamicObject.set("up14_price1", price);
            dynamicObject.set("up14_price", newPrice);
            dynamicObject.set("up14_storename", businessname);
            dynamicObject.set("up14_picturefield",dish.getString("up14_dpicturefield"));
            dynamicObject.set("creator", RequestContext.get().getCurrUserId());
            dynamicObject.set("billstatus", "A");
            dynamicObject.set("up14_textfield1",String.valueOf(0));
            // 用Date获取当前时间
            Date currentDate = new Date(ZonedDateTime.now().toInstant().toEpochMilli());
            dynamicObject.set("up14_time", currentDate);
            SaveServiceHelper.saveOperate("up14_order", new DynamicObject[]{dynamicObject}, null);
            Long pkId    = (Long) dynamicObject.getPkValue();
            // 拼接URL字符串
            String targetForm = "bizAction://currentPage?gaiShow=1&selectedProcessNumber=processNumber&gaiAction=showBillForm&gaiParams={\"appId\":\"up14_dish\",\"billFormId\":\"up14_order\",\"billPkId\":\"" + pkId + "\"}&title=您的堂食订单 &iconType=bill&method=bizAction";
            result.put("formUrl", targetForm);
        }
        return result;
    }
}