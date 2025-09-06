package plugins.CateenAI.sochang;

import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.FormShowParameter;
import kd.bos.form.ShowType;
import kd.bos.form.events.SetFilterEvent;
import kd.bos.list.IListView;
import kd.bos.list.ListShowParameter;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.form.events.AfterDoOperationEventArgs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kd.sdk.plugin.Plugin;

/**
 * 标准单据列表插件
 */
public class diandan extends AbstractListPlugin implements Plugin {





    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args) {
        super.afterDoOperation(args);
        if ("diancan".equals(args.getOperateKey())) {
            IListView listview = (IListView) this.getView();
            long rowPkId = (long) listview.getFocusRowPkId(); // 获取当前行主键ID

            String fields="up14_isbn";
            DynamicObject dish = BusinessDataServiceHelper.loadSingle("up14_collect", fields, new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});

            String dishId = dish.getString("up14_isbn"); // 获取当前行菜品ID

            // 创建新的列表展示参数
            ListShowParameter nxtList = new ListShowParameter();
            nxtList.setFormId("bos_list"); // 固定的表单ID
            nxtList.setBillFormId("up14_dish"); // 列表对应的单据字段

            // 添加自定义参数
            nxtList.setCustomParam("dishId", dishId);

            //添加过滤条件
            QFilter filter = new QFilter("number", QCP.equals, dishId);
            nxtList.getListFilterParameter().setFilter(filter);



            // 设置弹窗样式
            nxtList.getOpenStyle().setShowType(ShowType.Modal);
            this.getView().showForm(nxtList);
        }
    }
}