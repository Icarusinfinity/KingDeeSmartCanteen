package plugins.CateenAI.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.dataentity.metadata.dynamicobject.DynamicObjectType;
import kd.bos.entity.EntityMetadataCache;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态表单插件
 */
public class gouwucheorder implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String, String> result = new HashMap<>();
        if ("GET_JSON_STRING".equalsIgnoreCase(action)) {
            // 获取Json字符串

            String jsonResult = params.get("jsonResult");

            // 使用 FastJSON 解析 JSON 字符串
            JSONArray jsonArray = JSONArray.parseArray(jsonResult);
            String[] dishes = new String[jsonArray.size()];

            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                dishes[i] = obj.getString("dish");
            }

            //new一个DynamicObject数组
            DynamicObject[] dynamicObjects = new DynamicObject[dishes.length];
            int i = 0;
            //遍历dishes数组
            String fields="entryentity,up14_dpicturefield,up14_basedatafield,up14_dishprice,name,up14_bname";
            for (String dishName : dishes) {
                QFilter qFilter = new QFilter("name", QCP.equals, dishName);
                DynamicObject dish  = BusinessDataServiceHelper.loadSingle("up14_dish",fields,new QFilter[]{qFilter});
                //将dish存入dynamicObjects数组中
                dynamicObjects[i++] = dish;
            }

            // 随机一个单据编号
            StringBuilder sb1 = new StringBuilder();
            for (int j = 1; j <= 10; ++j) {
                int ascii = 48 + (int) (Math.random() * 9);
                char c = (char) ascii;
                sb1.append(c);
            }

            DynamicObject newdynamicObject = BusinessDataServiceHelper.newDynamicObject("up14_gouwuche_copy");
            //获取单据头
            DynamicObjectCollection entryentity = newdynamicObject.getDynamicObjectCollection("entryentity");
            //遍历dynamicObjects数组
            for (DynamicObject dynamicObject : dynamicObjects) {
                DynamicObject newrow=entryentity.addNew();
                newrow.set("up14_basedatafield",dynamicObject);
                newrow.set("up14_integerfield",1);
                newrow.set("up14_picturefield",dynamicObject.getString("up14_dpicturefield"));
                BigDecimal price = dynamicObject.getBigDecimal("up14_dishprice");
                newrow.set("up14_amountfield1",price);
                newrow.set("up14_amountfield2",price);
                newrow.set("up14_textfield2",dynamicObject.getString("name"));
                newrow.set("up14_textfield3",dynamicObject.getString("up14_bname"));
            }
//随机生成一个四位数字
            int randomNumber = (int) (Math.random() * 9000) + 1000;
           newdynamicObject.set("up14_textfield4",String.valueOf(randomNumber));

            //单据头的set
            newdynamicObject.set("billno",sb1);
            newdynamicObject.set("creator", RequestContext.get().getCurrUserId());
            newdynamicObject.set("billstatus", "A");
            newdynamicObject.set("up14_textfield1", String.valueOf(0));

            SaveServiceHelper.saveOperate("up14_order", new DynamicObject[]{newdynamicObject}, null);
            Long pkId    = (Long) newdynamicObject.getPkValue();
            String targetForm = "bizAction://currentPage?gaiShow=1&selectedProcessNumber=processNumber&gaiAction=showBillForm&gaiParams={\"appId\":\"up14_student\",\"billFormId\":\"up14_gouwuche_copy\",\"billPkId\":\"" + pkId + "\"}&title=您的套餐订单 &iconType=bill&method=bizAction";
            result.put("formUrl", targetForm);

        }
        return result;
    }
}