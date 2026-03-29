package plugins.CateenAI.sochang;

import kd.bos.bill.BillShowParameter;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.ShowType;
import kd.bos.form.StyleCss;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.list.IListView;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.DeleteServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

/**
 * 标准单据列表插件
 */
public class qxsochang extends AbstractListPlugin implements Plugin {
    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args)  {


        super.afterDoOperation(args);

        if("qxsochang".equals(args.getOperateKey())){
            IListView listview = (IListView)this.getView();        //获取页面视图模型
            long rowPkId=(long) listview.getFocusRowPkId();        //获取当前焦点行的pkID

            DynamicObject dish = BusinessDataServiceHelper.loadSingle("up14_collect", new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});
            String dishId = dish.getString("up14_isbn");

            // 取消收藏操作
            try {
                QFilter q = new QFilter("up14_isbn", QCP.equals, dishId);
                QFilter[] filters = new QFilter[]{q};
                DeleteServiceHelper.delete("up14_collect", filters);

            } catch (NumberFormatException e) {
                // 处理数字转换异常
                e.printStackTrace();
            }
            this.getView().showMessage("取消收藏成功");
            //刷新当前视图
            this.getView().invokeOperation("refresh");

        }
    }
}