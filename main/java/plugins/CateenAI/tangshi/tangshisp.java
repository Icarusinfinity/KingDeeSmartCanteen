package plugins.CateenAI.tangshi;

import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.entity.operate.result.IOperateInfo;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.workflow.api.AgentExecution;
import kd.bos.workflow.engine.extitf.IWorkflowPlugin;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 工作流插件
 */
public class tangshisp implements IWorkflowPlugin {

    @Override
    public void notify(AgentExecution execution) {
        String businessKey = execution.getBusinessKey(); // 获取业务数据
        DynamicObject fatherDynamic = BusinessDataServiceHelper.loadSingle(businessKey, "up14_order");
        String tangshiid = fatherDynamic.getString("billno");// 获取学生堂食单据的订单编号

        //载入学生堂食订单数据
        String fields1 = "billno,up14_combofield,billstatus";
        QFilter filters1 = new QFilter("billno", QCP.equals, tangshiid);
        DynamicObject dys1 = BusinessDataServiceHelper.loadSingle("up14_order", fields1, new QFilter[]{filters1});

        // 对载入的数据进行更改
        dys1.set("billstatus", "B");
        dys1.set("up14_combofield", "2");
        SaveServiceHelper.update(dys1);

        // 载入商家堂食订单数据
        String fields = "billno,up14_combofield,billstatus,up14_dishname";
        QFilter filters = new QFilter("billno", QCP.equals, tangshiid);
        DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_btangshi", fields, new QFilter[]{filters});
        // 对载入的数据进行更改
        dys.set("billstatus", "C");
        dys.set("up14_combofield", "2");
        SaveServiceHelper.update(dys);
        // 载入菜品数据
        String dishName = dys.getString("up14_dishname");

        String fields2 = "name,up14_entryentity,up14_food,up14_foodnumber";
        QFilter filters2 = new QFilter("name", QCP.equals, dishName);
        DynamicObject dys2 = BusinessDataServiceHelper.loadSingle("up14_dish", fields2, new QFilter[]{filters2});
        DynamicObjectCollection rows = dys2.getDynamicObjectCollection("up14_entryentity");
        for (DynamicObject row : rows) {//菜品的条目
            String foodname = row.getString("up14_food");
            BigDecimal foodnum = row.getBigDecimal("up14_foodnumber");
            String fields3 = "name,up14_decimalfield";
            //载入食物数据
            QFilter filters3 = new QFilter("name", QCP.equals, foodname);
            DynamicObject dys3 = BusinessDataServiceHelper.loadSingle("up14_ingredients", fields3, new QFilter[]{filters3});
            BigDecimal number = dys3.getBigDecimal("up14_decimalfield");
            number = number.subtract(foodnum);//减去已点数量
            dys3.set("up14_decimalfield", number);
            SaveServiceHelper.update(dys3);


        }

        IWorkflowPlugin.super.notify(execution);
    }
}