package plugins.CateenAI.selectcar;

import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.entity.plugin.AbstractOperationServicePlugIn;
import kd.bos.entity.plugin.args.AfterOperationArgs;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.servicehelper.workflow.WorkflowServiceHelper;
import kd.sdk.plugin.Plugin;

/**
 * 单据操作插件
 */
public class CartSubmitPlugin extends AbstractOperationServicePlugIn implements Plugin {
    
    public void afterExecute(AfterOperationArgs e) {
        // 1. 检查是否为提交操作
        if (!"submit".equals(e.getOperationKey())) return;

        // 2. 获取购物车数据
        DynamicObject cart = e.getDataEntities()[0];// 购物车标识
        //获取购物车其他数据
        DynamicObject customer = cart.getDynamicObject("up14_textfield4");
        DynamicObject beizhu = cart.getDynamicObject("up14_beizhu");


        DynamicObjectCollection items = cart.getDynamicObjectCollection("entryentity"); // 单据体标识

        // 3. 为每一行数据创建点餐单据
        for (DynamicObject item : items) {
            // 创建点餐单据
            DynamicObject order = BusinessDataServiceHelper.newDynamicObject("up14_btangshi"); // 点餐单据标识
            order.set("up14_picturefield", item.get("up14_picturefield"));
            order.set("up14_storename", item.get("up14_textfield3"));
            order.set("up14_dishname", item.get("up14_textfield2"));
            order.set("up14_danprice", item.get("up14_amountfield2"));
            order.set("up14_dishprice", item.get("up14_amountfield1"));
            order.set("up14_number", item.get("up14_integerfield1"));
            order.set("up14_isbn", customer);
            order.set("up14_dishbeizhu", beizhu);

            DynamicObject order1 = BusinessDataServiceHelper.newDynamicObject("up14_order"); // 点餐单据标识

            order1.set("up14_picturefield", item.get("up14_picturefield"));
            order1.set("up14_storename", item.get("up14_textfield3"));
            order1.set("up14_name", item.get("up14_textfield2"));
            order1.set("up14_price1", item.get("up14_amountfield2"));
            order1.set("up14_price", item.get("up14_amountfield1"));
            order1.set("up14_number", item.get("up14_integerfield1"));
            order1.set("up14_isbn", customer);
            order1.set("up14_textfield", beizhu);


            // 保存点餐单据
            SaveServiceHelper.save(new DynamicObject[]{order1});
            SaveServiceHelper.save(new DynamicObject[]{order});

            // 启动点餐工作流
            try {
                WorkflowServiceHelper.tryTriggerProcessByProcNumber(
                        order1.getPkValue().toString(),    // 点餐单据ID
                        "Proc_up14_order_audit_2",             // 点餐工作流编码
                        "up14_order",                      // 点餐单据实体编码
                        null                               // 附加参数
                );


            } catch (Exception ex) {
                // 记录详细的异常信息

                ex.printStackTrace();
            }
        }
    }
}