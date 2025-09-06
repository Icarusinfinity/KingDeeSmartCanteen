package plugins.CateenAI.sochang;

import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.dataentity.metadata.IDataEntityType;
import kd.bos.entity.datamodel.ListSelectedRow;
import kd.bos.entity.datamodel.ListSelectedRowCollection;
import kd.bos.form.control.EntryGrid;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.list.BillList;
import kd.bos.list.IListView;
import kd.bos.list.events.ListRowClickEvent;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.DeleteServiceHelper;
import kd.bos.servicehelper.operation.OperationServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EventObject;
import java.util.List;

/**
 * 标准单据列表插件
 */
public class yjqxsochang extends AbstractListPlugin implements Plugin {




    // 注册点击事件
    @Override
    public void registerListener(EventObject e) {
        super.registerListener(e);
        this.addItemClickListeners("tbmain");
    }



    // 点击后的业务逻辑书写在这里
    public void itemClick(ItemClickEvent e) {
        super.itemClick(e);
        // 获取选中行并检查是否为空
        ListSelectedRowCollection collection = this.getSelectedRows();


        // 获取分录内码
        Object[] entryids = collection.getPrimaryKeyValues();
        // 执行删除操作
        DeleteServiceHelper.delete("up14_collect",
                new QFilter[]{new QFilter("id", QCP.in, entryids)});
        // 刷新列表显示
        this.getView().invokeOperation("refresh");

        if (!collection.isEmpty()) {
            this.getView().showSuccessNotification("已取消收藏选中记录");
        }

    }

}