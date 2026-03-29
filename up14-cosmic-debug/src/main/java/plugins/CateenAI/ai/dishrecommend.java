package plugins.CateenAI.ai;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class dishrecommend implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
            Map<String , String> result = new HashMap<>();
            if ("GET_CANTEEN_DISHES".equalsIgnoreCase(action)) {
                //从上一个节点中获取食堂canteen数据
                String canteen = params.get("canteen");
                //获取DynamicObject列表
                String fields="up14_comments,up14_textfield,name,up14_textfield2,up14_textfield1";
                QFilter[] filters = new QFilter[]{
                        new QFilter("up14_textfield", QCP.equals, canteen)
                };
                DynamicObject[] dys = BusinessDataServiceHelper.load("up14_comments", fields, filters);
                //创建一个JsonArray
                JSONArray jsonArray = new JSONArray();
                for (DynamicObject dynamicObject : dys) {
                    //将每一个评价信息加入JSONArray
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("canteen", dynamicObject.getString("up14_textfield"));
                    jsonObject.put("name", dynamicObject.getString("name"));
                    jsonObject.put("content", dynamicObject.getString("up14_textfield1"));
                    jsonObject.put("score", dynamicObject.getString("up14_textfield2"));
                    jsonArray.add(jsonObject);
                }

                System.out.println(jsonArray.toJSONString());
                //加入resultDynamicObject参数，将JsonArray加入到这个参数当中，然后返回
                result.put("resultDynamicObject", jsonArray.toJSONString());
            }
            return result;

    }
}