package plugins.CateenAI.jifen;

import kd.bos.bill.AbstractBillPlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.form.ConfirmCallBackListener;
import kd.bos.form.MessageBoxOptions;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.OperationServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.EventObject;

/**
 * 单据界面插件
 */
public class submit extends AbstractBillPlugIn implements Plugin {
    @Override
    public void registerListener(EventObject e) {
        this.addItemClickListeners("tbmain");
    }

    @Override
    public void itemClick(ItemClickEvent evt) {
        super.itemClick(evt);
        if (evt.getItemKey().equalsIgnoreCase("up14_baritemap")) {

            RequestContext rc = RequestContext.get();
            String nowUser = rc.getUserName();

            String fields="up14_integerfield,up14_price";
            QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
            DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});
            Integer i=dys.getInt("up14_integerfield");
            Integer j=(Integer)this.getModel().getValue("up14_price");

            if(j==null || j<=0){
                this.getView().showMessage("请输入个数!");
                return;}
            else if(i<j){
                this.getView().showMessage("积分余额不足！");
                return;
            }else{
                Integer newInteger=i-j;
                //修改积分余额
                dys.set("up14_integerfield",newInteger);
                //修改库存
                String name=(String)this.getModel().getValue("up14_name");
                QFilter[] qFilters1=new QFilter[]{new QFilter("name",QCP.equals,name)};
                DynamicObject dys1=BusinessDataServiceHelper.loadSingle("up14_jifenshangcheng","up14_integerfield",qFilters1);
                Integer k=dys1.getInt("up14_integerfield");
                Integer z=(Integer)this.getModel().getValue("up14_integerfield1");
                dys1.set("up14_integerfield",k-z);
                SaveServiceHelper.save(new DynamicObject[]{dys1});
            }
            SaveServiceHelper.save(new DynamicObject[]{dys});

            OperationResult submit = OperationServiceHelper.executeOperate("submit", "up14_points", new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
             this.getView().showMessage("积分兑换成功!");
        }
    }
}