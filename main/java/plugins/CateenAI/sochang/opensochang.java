package plugins.CateenAI.sochang;

import kd.bos.bill.AbstractBillPlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.form.events.BeforeClosedEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.OperationServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 单据界面插件
 */
public class opensochang extends AbstractBillPlugIn implements Plugin {
    @Override
    public void beforeClosed(BeforeClosedEvent e){            //忽略关闭受到的阻碍
        super.beforeClosed(e);
        e.setCheckDataChange(false);
    }

    @Override
    public void registerListener(EventObject e) {
        this.addItemClickListeners("tbmain");
    }

    @Override
    public void beforeBindData(EventObject e) {

        RequestContext rc= RequestContext.get();
        String nowUser=rc.getUserName();
        String fields="up14_syamountfield";
        QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);
        DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});

        this.getModel().setValue("up14_studentbase",dys);

        long pkValue=this.getView().getFormShowParameter().getCustomParam("dish");
        this.getModel().setValue("up14_dishbase",pkValue);    //使基础资料字段对其进行携带

    }

    @Override
    public void afterCreateNewData(EventObject e){
        long billNo=(long)(Math.random()*Math.pow(10,15));
        this.getModel().setValue("billno",billNo);


    }

    @Override
    public void itemClick(ItemClickEvent evt) {
        if("up14_sochangbtn".equalsIgnoreCase(evt.getItemKey())){
            long pkValue=this.getView().getFormShowParameter().getCustomParam("dish");
            OperationResult submit= OperationServiceHelper.executeOperate("submit","up14_order",new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
            this.getView().showMessage("收藏成功！");
            this.getView().close();


        }
    }
}