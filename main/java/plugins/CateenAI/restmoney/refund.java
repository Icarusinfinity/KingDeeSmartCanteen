package plugins.CateenAI.restmoney;

import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.workflow.api.AgentExecution;
import kd.bos.workflow.engine.extitf.IWorkflowPlugin;
import org.apache.sshd.common.util.NumberUtils;

import java.math.BigDecimal;


/**
 * 工作流插件
 */
public class refund implements IWorkflowPlugin {
    @Override
    public void notify(AgentExecution execution) {
        String businessKey = execution.getBusinessKey(); // 获取业务数据
        DynamicObject fatherDynamic = BusinessDataServiceHelper.loadSingle(businessKey, "up14_refundrefund");
        DynamicObject creator = fatherDynamic.getDynamicObject("creator");

        // 2. 从创建人对象获取姓名
        String studentname = creator.getString("name");


        String  storename = fatherDynamic.getString("up14_store");// 获取商家名称
        BigDecimal price = fatherDynamic.getBigDecimal("up14_money");// 获取退款金额
        Integer intAmount = NumberUtils.toInteger(price);// 将金额转换为整数


        //载入学生资料
        String fields1 = "up14_tname,up14_syamountfield,up14_integerfield,up14_combofield,up14_integerfield1";
        QFilter filters1 = new QFilter("up14_tname", QCP.equals, studentname);
        DynamicObject dys1 = BusinessDataServiceHelper.loadSingle("up14_student", fields1, new QFilter[]{filters1});
        //获取当前积分
        Integer amount = dys1.getInt("up14_integerfield");
        Integer amount1=dys1.getInt("up14_integerfield1");
        if(dys1.getString("up14_combofield").equalsIgnoreCase("0")){
            Integer normal=amount-intAmount;
            Integer normal1=amount1-intAmount;

            dys1.set("up14_integerfield", normal);
            dys1.set("up14_integerfield1", normal1);
            if(normal1<200){
                dys1.set("up14_combofield", "0");
            }else if(normal1<500){
                dys1.set("up14_combofield", "1");
            }else {
                dys1.set("up14_combofield", "2");
            }
        }else if(dys1.getString("up14_combofield").equalsIgnoreCase("1")){
            Integer silver=amount-intAmount*2;
            Integer silver1=amount1-intAmount*2;
            dys1.set("up14_integerfield1", silver1);
            dys1.set("up14_integerfield", silver);
            if(silver1<200){
                dys1.set("up14_combofield", "0");
            }else if(silver1<500){
                dys1.set("up14_combofield", "1");
            }else {
                dys1.set("up14_combofield", "2");
            }
        }else if(dys1.getString("up14_combofield").equalsIgnoreCase("2")){
            Integer gold=amount-intAmount*3;
            Integer gold1=amount1-intAmount*3;
            dys1.set("up14_integerfield1", gold1);
            dys1.set("up14_integerfield", gold);
            if(gold1<200){
                dys1.set("up14_combofield", "0");
            }else if(gold1<500){
                dys1.set("up14_combofield", "1");
            }else {
                dys1.set("up14_combofield", "2");
            }
        }
        SaveServiceHelper.update(dys1);



        // 获取当前余额
        BigDecimal Balance = dys1.getBigDecimal("up14_syamountfield");
        BigDecimal newBalance = Balance.add(price);
        dys1.set("up14_syamountfield", newBalance);

        SaveServiceHelper.update(dys1);

//载入商家资料
        String fields = "name,up14_money";
        QFilter filters = new QFilter("name", QCP.equals, storename);
        DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_business", fields, new QFilter[]{filters});

        // 获取当前余额

        BigDecimal storeBalance = dys.getBigDecimal("up14_money");
        BigDecimal storenewBalance = storeBalance.subtract(price);
        dys.set("up14_money", storenewBalance);

        SaveServiceHelper.update(dys);


        IWorkflowPlugin.super.notify(execution);
    }

}