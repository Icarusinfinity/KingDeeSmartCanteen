package plugins.CateenAI.ai;

import kd.bos.context.RequestContext;
import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.form.gpt.IGPTAction;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import java.util.HashMap;
import java.util.Map;

public class PutSubscribeToForm implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String,String> returnData = new HashMap<>();
        if ("ADD_USER_SUBSCRIBE".equalsIgnoreCase(action)) {
            String userContent = params.get("user_content");
            DynamicObject dynamicObject = BusinessDataServiceHelper.newDynamicObject("up14_subsssss");
            dynamicObject.set("number", (int)(Math.random()*Math.pow(10,10)));
            dynamicObject.set("name", "消息订阅");
            dynamicObject.set("status", "C");
            dynamicObject.set("creator", RequestContext.get().getCurrUserId());
            dynamicObject.set("up14_textfield", userContent);
            dynamicObject.set("enable", "1");
            OperationResult operationResult =  SaveServiceHelper.saveOperate("up14_subsssss", new DynamicObject[] {dynamicObject}, OperateOption.create());
            returnData.put("status", "订阅成功\uD83D\uDC96");
        }
        return returnData;
    }
}