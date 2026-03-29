package plugins.CateenAI.tangshi;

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
public class tangshi extends AbstractListPlugin implements Plugin {


    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args)  {
        super.afterDoOperation(args);

        if("tangshi".equals(args.getOperateKey())){
            IListView listview = (IListView)this.getView();        //获取页面视图模型
            long rowPkId=(long) listview.getFocusRowPkId();        //获取当前焦点行的pkID
            //设置BillShowParameter
            DynamicObject dishSingle= BusinessDataServiceHelper.loadSingle("up14_dish",new QFilter[]{new QFilter("id", QCP.equals,rowPkId)});

            BillShowParameter billShowParameter=new BillShowParameter();
            billShowParameter.setFormId("up14_order");
            //设置宽高
            StyleCss styleCss=new StyleCss();
            styleCss.setHeight("600");
            styleCss.setWidth("1200");
            billShowParameter.getOpenStyle().setInlineStyleCss(styleCss);
            billShowParameter.getOpenStyle().setShowType(ShowType.Modal);
            //传递参数
            billShowParameter.setCustomParam("dish",rowPkId);
            this.getView().showForm(billShowParameter);
        }
    }
}
