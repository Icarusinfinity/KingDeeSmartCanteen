package plugins.CateenAI.tangshi;

import kd.bos.bill.AbstractBillPlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.ConfirmCallBackListener;
import kd.bos.form.MessageBoxOptions;
import kd.bos.form.MessageBoxResult;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.form.events.MessageBoxClosedEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.EventObject;

/**
 * 单据界面插件
 */
public class jifenyouhui extends AbstractBillPlugIn implements Plugin {
    @Override
    public void registerListener(EventObject e) {
        this.addItemClickListeners("tbmain");
    }

    @Override
    public void itemClick(ItemClickEvent evt) {
        super.itemClick(evt);
        if (evt.getItemKey().equalsIgnoreCase("up14_baritemap1")) {
            try {
                RequestContext rc = RequestContext.get();
                String nowUser = rc.getUserName();
                String fields = "up14_integerfield";
                //想要查询的字段名
                QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
                DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});
                // 获取当前余额
                BigDecimal currentBalance = dys.getBigDecimal("up14_integerfield");
                //获取用户积分
                Integer yhjifen=dys.getInt("up14_integerfield");
                //将yhjifen转换为String
                String yhjifenplus=String.valueOf(yhjifen);

                String sur=(String)this.getModel().getValue("up14_textfield1");

                String Viewjifen=(String)this.getModel().getValue("up14_textfield1");
                Integer Viewjifenplus=Integer.parseInt(Viewjifen);
//如果currentBalance小于price，则return
                if (dys.getInt("up14_integerfield") <= 0) {
                    this.getView().showErrorNotification("当前无积分可参与活动");
                } else if(sur.isEmpty()||sur.equals("")){
                    this.getView().showErrorNotification("请输入优惠积分");
                }else if(Viewjifenplus>yhjifen){
                    this.getView().showErrorNotification("积分不足！");
                }
                else{
                    String callBackId = "IsSetValue";
                    ConfirmCallBackListener listener = new ConfirmCallBackListener(callBackId, this);
                    this.getView().showConfirm("当前积分为"+yhjifenplus+",确认优惠后将不可修改", MessageBoxOptions.YesNo, listener);}
            } catch (Exception ex) {
                this.getView().showMessage("请输入积分！");
            }
        }
    }




    @Override
    public void confirmCallBack(MessageBoxClosedEvent messageBoxClosedEvent) {
        super.confirmCallBack(messageBoxClosedEvent);
        try {
            String callBackId = messageBoxClosedEvent.getCallBackId();
            MessageBoxResult callBackResult = messageBoxClosedEvent.getResult();

            if (callBackId.equals("IsSetValue")) {
                if (callBackResult.equals(MessageBoxResult.Yes)) {


                    RequestContext rc= RequestContext.get();
                    String nowUser=rc.getUserName();

                    String fields="up14_integerfield";
                    //想要查询的字段名
                    QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);
                    DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});

                    String ji=(String)this.getModel().getValue("up14_textfield1");
                    //将ji转换为Integer
                    Integer jifen=Integer.parseInt(ji);
                    BigDecimal cuxiao = new BigDecimal(jifen).divide(new BigDecimal(100));
                    String s=this.getModel().getValue("up14_price").toString();
                    BigDecimal price = new BigDecimal(s);
                    //计算优惠后的价格
                    price = price.subtract(cuxiao);
                    this.getModel().setValue("up14_price", price);
                    Integer a=dys.getInt("up14_integerfield")-jifen;
                    dys.set("up14_integerfield", a);
                    this.getView().showSuccessNotification("优惠成功!");

                    SaveServiceHelper.save(new DynamicObject[]{dys});

                } else if (callBackResult.equals(MessageBoxResult.No)) {
                return;
                }
            }
        } catch (Exception ex) {
            this.getView().showMessage("ItemError");
        }
    }
    
    
    
    
    
    
}