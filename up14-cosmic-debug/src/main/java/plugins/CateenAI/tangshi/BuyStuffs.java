package plugins.CateenAI.tangshi;

import kd.bos.bill.BillShowParameter;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.form.ConfirmCallBackListener;
import kd.bos.form.MessageBoxOptions;
import kd.bos.form.ShowType;
import kd.bos.form.StyleCss;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.list.IListView;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.EventObject;

/**
 * 动态表单插件
 */
public class BuyStuffs extends AbstractFormPlugin implements Plugin {
    @Override

    public void afterDoOperation(AfterDoOperationEventArgs args)  {
        super.afterDoOperation(args);

        if("tangshigouwuche".equals(args.getOperateKey())){
            // 获取单据体数据集合
            DynamicObjectCollection entryRows = this.getModel().getEntryEntity("up14_entryentity");

// 遍历每一行
            String s=new String();
            for (DynamicObject row : entryRows) {
                // 获取行数据字段值（示例）
                BigDecimal fieldValue =  row.getBigDecimal("up14_amount");
                DynamicObject d=row.getDynamicObject("up14_basedatafield");

                s+=d.getString("name")+",";
            }
this.getView().showMessage("支付成功!");
            this.getView().close();

        }
    }

}