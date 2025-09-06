package plugins.CateenAI.hallui;

import kd.bos.bill.BillShowParameter;
import kd.bos.bill.OperationStatus;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.metadata.IDataEntityProperty;
import kd.bos.entity.EntityMetadataCache;
import kd.bos.form.ShowType;
import kd.bos.form.control.Button;
import kd.bos.form.control.Control;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态表单插件
 */
public class puterrender extends AbstractFormPlugin implements Plugin {

    // 创建按钮与菜品名称的映射关系
    private static final Map<String, String> BUTTON_DISH_MAP = new HashMap<>();
    static {
        BUTTON_DISH_MAP.put("up14_imageap", "美乃滋烤鸡");
        BUTTON_DISH_MAP.put("up14_imageap1", "安格斯牛肉拌饭");
        BUTTON_DISH_MAP.put("up14_imageap2", "鸡蛋灌饼");
        BUTTON_DISH_MAP.put("up14_imageap3", "草莓蛋糕");
    }

    @Override
    public void registerListener(EventObject event) {
        super.registerListener(event);

        // 为每个按钮添加点击监听器
        Button button1 = this.getView().getControl("up14_imageap");
        button1.addClickListener(this);
        Button button2 = this.getView().getControl("up14_imageap1");
        button2.addClickListener(this);
        Button button3 = this.getView().getControl("up14_imageap2");
        button3.addClickListener(this);
        Button button4 = this.getView().getControl("up14_imageap3");
        button4.addClickListener(this);
    }

    @Override
    public void click(EventObject evt) {
        super.click(evt);

        // 获取点击的控件
        Control source = (Control) evt.getSource();
        String buttonKey = source.getKey(); // 获取控件标识

        // 从映射关系中获取菜品名称
        String dishName = BUTTON_DISH_MAP.get(buttonKey);
        if (dishName == null) {
            this.getView().showTipNotification("未配置菜品映射");
            return;
        }

        // 查询菜品
        QFilter qFilter = new QFilter("name", QCP.equals, dishName);
        DynamicObject dish = BusinessDataServiceHelper.loadSingle("up14_dish", new QFilter[]{qFilter});

        if (dish == null) {
            this.getView().showTipNotification("菜品不存在: " + dishName);
            return;
        }

        // 打开菜品详情
        BillShowParameter billShowParameter = new BillShowParameter();
        billShowParameter.setFormId("up14_dish");
        billShowParameter.getOpenStyle().setShowType(ShowType.Modal);
        billShowParameter.setStatus(OperationStatus.VIEW);
        billShowParameter.setPkId(dish.getPkValue());
        this.getView().showForm(billShowParameter);
    }
}