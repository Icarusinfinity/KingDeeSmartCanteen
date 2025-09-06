package plugins.CateenAI.waimai;

import kd.bos.bill.BillShowParameter;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.ShowType;
import kd.bos.form.StyleCss;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.list.IListView;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

/**
 * 标准单据列表插件
 */
public class order extends AbstractListPlugin implements Plugin {
    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args) {
        super.afterDoOperation(args);
        if ("waimai".equals(args.getOperateKey())) {//如果点击'donothing'按钮，则执行
            IListView listview = (IListView)this.getView();//获取页面视图模型
            long rowPkId = (long) listview.getFocusRowPkId();//获取档当前焦点行的pkID
            //设置BillShowParameter
            DynamicObject bookSingle = BusinessDataServiceHelper.loadSingle("up14_dish", new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});//获取书籍信息

            BillShowParameter billShowParameter = new BillShowParameter();//创建BillShowParameter
            billShowParameter.setFormId("up14_order1");//设置表单ID
            //设置宽高
            StyleCss styleCss = new StyleCss();//创建StyleCss
            styleCss.setHeight("600");//设置高度
            styleCss.setWidth("1200");//设置宽度
            billShowParameter.getOpenStyle().setInlineStyleCss(styleCss);//设置样式
            billShowParameter.getOpenStyle().setShowType(ShowType.Modal);//设置显示方式
            //传递参数
            billShowParameter.setCustomParam("dish", rowPkId);
            //show出新表单
            this.getView().showForm(billShowParameter);//显示表单
        }
    }
}