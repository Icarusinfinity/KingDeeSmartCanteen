package plugins.CateenAI.mobile;

import kd.bos.base.AbstractMobBasePlugIn;
import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.dataentity.entity.OrmLocaleValue;
import kd.bos.entity.operate.result.IOperateInfo;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.list.IListView;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.OperationServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

/**
 * 基础资料插件
 */
public class mobileSubmit extends AbstractMobBasePlugIn implements Plugin {

    @Override

    public void afterDoOperation(AfterDoOperationEventArgs args)  {
        super.afterDoOperation(args);

        if("mobilesubmit".equals(args.getOperateKey())){

            

            String orderid = (int)((Math.random()*9+1)*100000000000000L) + "";
            // 使用 Date 类型而不是字符串
            String orderno = (int)((Math.random()*9+1)*1000) + "";

            DynamicObject dys = BusinessDataServiceHelper.newDynamicObject("up14_order");

            dys.set("up14_name",this.getModel().getValue("name"));
            dys.set("up14_price",this.getModel().getValue("up14_dishprice"));
            dys.set("billno",orderid);
            dys.set("up14_time",Date.from(ZonedDateTime.now().toInstant()));
            dys.set("up14_picturefield",this.getModel().getValue("up14_dpicturefield"));
            dys.set("up14_isbn",orderno);
            dys.set("billstatus", "A");
            OperationResult result = SaveServiceHelper.saveOperate(
                    "up14_order",
                    new DynamicObject[]{dys},
                    OperateOption.create()
            );
            if (result.isSuccess()) {
                // 保存成功处理
                Long savedId = (Long) result.getSuccessPkIds().get(0);
            } else {
                // 获取错误信息
                String errorMsg = result.getMessage();
                List<IOperateInfo> errors = result.getAllErrorOrValidateInfo();
            }

            this.getView().showSuccessNotification("支付成功");

        }
    }

}