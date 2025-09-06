package plugins.CateenAI.restmoney;

import kd.bos.base.AbstractBasePlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.datamodel.IDataModel;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.EventObject;

/**
 * 基础资料插件
 */
public class autosetmoney extends AbstractBasePlugIn implements Plugin {
    @Override
    public void registerListener(EventObject e) {
        super.registerListener(e);
        //监听工具栏
        this.addItemClickListeners("tbmain");
    }

    @Override
    public void afterCreateNewData(EventObject e){
        super.afterCreateNewData(e);
        long billNo=(long)(Math.random()*Math.pow(10,15));
        this.getModel().setValue("number",billNo);

        RequestContext rc= RequestContext.get();
        String nowUser=rc.getUserName();

        String fields="up14_syamountfield";
        //想要查询的字段名
        QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);                            //过滤器,因为要获取所有所以不过滤

        DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});
        String money=dys.getString("up14_syamountfield");
        this.getModel().setValue("up14_blanamount",money);
    }


    public void itemClick(ItemClickEvent e){
        super.itemClick(e);
        //监听工具栏按钮
        if(e.getItemKey().equalsIgnoreCase("bar_submit")){


            RequestContext rc= RequestContext.get();
            String nowUser=rc.getUserName();



            String fields="up14_syamountfield";
            //想要查询的字段名
            QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);                            //过滤器,因为要获取所有所以不过滤

            DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});



            // 获取当前余额
            BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");

            // 获取表单中的支付金额
            Object payMoneyObj = this.getModel().getValue("up14_paymoney");
            if (!(payMoneyObj instanceof BigDecimal)) {
                System.err.println("支付金额字段类型错误：" + payMoneyObj);
                return;
            }
            BigDecimal payMoney = (BigDecimal) payMoneyObj;


            if (payMoney.compareTo(BigDecimal.ZERO) <= 0) {
                System.err.println("支付金额必须大于0");
                return;
            }
            // 计算新余额（假设是扣款）
            BigDecimal newBalance = currentBalance.add(payMoney);

            // 设置新余额
            dys.set("up14_syamountfield", newBalance);
            //提交这里也要更新余额
            this.getModel().setValue("up14_blanamount", newBalance);
            //更新充值后的余额
            this.getModel().setValue("up14_amountfield", newBalance);
            // 保存更新
            SaveServiceHelper.save(new DynamicObject[]{dys});
        }
    }
}