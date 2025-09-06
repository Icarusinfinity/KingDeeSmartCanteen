package plugins.CateenAI.sochang;

import kd.bos.bill.BillShowParameter;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.operate.Save;
import kd.bos.form.ShowType;
import kd.bos.form.StyleCss;
import kd.bos.form.control.Toolbar;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.list.IListView;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.cosmic.debug.tools.CosmicLauncher;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 标准单据列表插件
 */
public class sochang extends AbstractListPlugin implements Plugin {


    // 注册自定义按钮

    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args)  {


        super.afterDoOperation(args);

        RequestContext rc= RequestContext.get();
        String nowUser=rc.getUserName();
        DynamicObject student=BusinessDataServiceHelper.loadSingle("up14_student", new QFilter[]{new QFilter("up14_tname", QCP.equals,nowUser)});
        String userId=student.getString("number");
        //set 学生 ID·
//            student.set("num", userId);
//        SaveServiceHelper.save(new DynamicObject[]{student});
//         你想要查询的字段都填写在fields里
        String fields = "number";
        // filters是过滤器，你想要查出的信息中满足的要求
        QFilter filters = new QFilter("number", QCP.not_equals, "-1");
        // 载入满足filters的数据信息到dys数组中，在后续可以对之进行使用
        DynamicObject[] dys = BusinessDataServiceHelper.load("up14_dish", fields, new QFilter[]{filters});

        // 对载入的数据进行遍历
        for (DynamicObject obj : dys) {
            String dishId = obj.getString("number");
            boolean isCollected = checkCollectionStatus(dishId, userId);
            if (isCollected) {
                this.getView().setVisible(false, "up14_labelap2");
            }
        }
        if("sochang".equals(args.getOperateKey())){
            IListView listview = (IListView)this.getView();        //获取页面视图模型
            long rowPkId=(long) listview.getFocusRowPkId();        //获取当前焦点行的pkID


            DynamicObject dish = BusinessDataServiceHelper.loadSingle("up14_dish", new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});
            String dishId = dish.getString("number");//获取当前行菜品ID



//            RequestContext rc= RequestContext.get();
//            String nowUser=rc.getUserName();
//            DynamicObject student=BusinessDataServiceHelper.loadSingle("up14_student", new QFilter[]{new QFilter("up14_tname", QCP.equals,nowUser)});
//            String userId=student.getString("number");
//            //set 学生 ID·
////            student.set("num", userId);
//            SaveServiceHelper.save(new DynamicObject[]{student});
            boolean isCollected = checkCollectionStatus(dishId, userId);
            if (isCollected) {
                this.getView().showMessage("已收藏");
                return;
            }

            BillShowParameter billShowParameter=new BillShowParameter();
            billShowParameter.setFormId("up14_collect");
            //设置宽高
            StyleCss styleCss=new StyleCss();
            styleCss.setHeight("600");
            styleCss.setWidth("800");
            billShowParameter.getOpenStyle().setInlineStyleCss(styleCss);
            billShowParameter.getOpenStyle().setShowType(ShowType.Modal);
            //传递参数
            billShowParameter.setCustomParam("dish",rowPkId);
            this.getView().showForm(billShowParameter);
        }
    }

    private boolean checkCollectionStatus(String dishId, String userId) {//检查收藏状态
        DynamicObject[] collects = BusinessDataServiceHelper.load("up14_collect", "id", new QFilter[]{//查询当前用户收藏的菜品
        new QFilter("up14_isbn", QCP.equals, dishId),
         new QFilter("up14_userid", QCP.equals, userId)
        });

        return  collects.length > 0;
          }
}