package plugins.CateenAI.business;

import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.ShowType;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.list.IListView;
import kd.bos.list.ListShowParameter;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

/**
 * 标准单据列表插件
 */
public class enterstore extends AbstractListPlugin implements Plugin {

    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args) {
        super.afterDoOperation(args);
        if ("enterstore".equals(args.getOperateKey())) {
            IListView listview = (IListView) this.getView();
            long rowPkId = (long) listview.getFocusRowPkId(); // 获取当前行主键ID
            String fields="number";
            DynamicObject business = BusinessDataServiceHelper.loadSingle("up14_business", fields, new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});
            String businessId = business.getString("number"); // 获取当前行商家ID

            // 创建新的列表展示参数
            ListShowParameter nxtList = new ListShowParameter();
            nxtList.setFormId("bos_list"); // 固定的表单ID
            nxtList.setBillFormId("up14_dish"); // 列表对应的单据字段

            // 添加自定义参数
            nxtList.setCustomParam("businessId", businessId);

            /*
            @param
            此处为对跳转后的页面进行的过滤
             plus:重中之重
            **/
            //添加过滤条件
            QFilter filter = new QFilter("up14_bnumber", QCP.equals, businessId);
            nxtList.getListFilterParameter().setFilter(filter);



            // 设置弹窗样式
            nxtList.getOpenStyle().setShowType(ShowType.Modal);
            this.getView().showForm(nxtList);
        }
    }
}