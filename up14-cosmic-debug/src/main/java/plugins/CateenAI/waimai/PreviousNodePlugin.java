package plugins.CateenAI.waimai;


import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.workflow.api.AgentExecution;
import kd.bos.workflow.engine.extitf.IWorkflowPlugin;

import kd.bos.context.RequestContext;

public class PreviousNodePlugin implements  IWorkflowPlugin {
    @Override
    public void notify(AgentExecution execution) {
        String businessKey = execution.getBusinessKey(); // 获取业务数据
        DynamicObject fatherDynamic = BusinessDataServiceHelper.loadSingle(businessKey, "up14_order1");
        String waimaiid = fatherDynamic.getString("billno");// 获取学生堂食单据的订单编号

        //载入学生堂食订单数据
        String fields1 = "billno,up14_combofield,billstatus";
        QFilter filters1 = new QFilter("billno", QCP.equals, waimaiid);
        DynamicObject dys1 = BusinessDataServiceHelper.loadSingle("up14_order1", fields1, new QFilter[]{filters1});

        // 对载入的数据进行更改
        dys1.set("billstatus", "B");
        SaveServiceHelper.update(dys1);
        // 继续执行默认流程
        IWorkflowPlugin.super.notify(execution);

    }
}
