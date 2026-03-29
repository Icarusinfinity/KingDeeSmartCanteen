package plugins.CateenAI.hallui;

import kd.bos.bill.BillShowParameter;
import kd.bos.bill.OperationStatus;
import kd.bos.cache.CacheFactory;
import kd.bos.cache.DistributeSessionlessCache;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.ShowType;
import kd.bos.form.control.Button;
import kd.bos.form.control.Control;
import kd.bos.form.control.Image;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.list.ListShowParameter;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.ArrayList;
import java.util.EventObject;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static up14.cosmic.debug.DebugApplication.MY_IP;

public class MiniShelfRender extends AbstractFormPlugin implements Plugin {
    @Override
    public void registerListener(EventObject event) {
        super.registerListener(event);
        // 获取分布式无会话缓存
        DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");

        // 为每个按钮添加点击监听器

        Button button1 = this.getView().getControl("up14_imageap1");
        button1.addClickListener(this);
        Button button2 = this.getView().getControl("up14_imageap2");
        button2.addClickListener(this);
        Button button3 = this.getView().getControl("up14_imageap3");
        button3.addClickListener(this);
        Button button4 = this.getView().getControl("up14_imageap4");
        button4.addClickListener(this);
        Button button5 = this.getView().getControl("up14_imageap5");
        button5.addClickListener(this);
        Button button6 = this.getView().getControl("up14_imageap6");
        button6.addClickListener(this);
        Button button7 = this.getView().getControl("up14_imageap7");
        button7.addClickListener(this);
        Button button8 = this.getView().getControl("up14_imageap8");
        button8.addClickListener(this);
        Button button9 = this.getView().getControl("up14_imageap9");
        button9.addClickListener(this);
    }

    @Override
    public void click(EventObject evt) {
        super.click(evt);

        // 获取点击的控件
        Control source = (Control) evt.getSource();
        // 获取分布式无会话缓存
        DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");

        String fields = "name";
        QFilter[] filters = new QFilter[0];
        // 加载书籍列表
        DynamicObject[] dys = BusinessDataServiceHelper.load("up14_dish", fields, filters);
        // 从缓存中获取书名
        // 提取按钮序号（最后一段数字）
        String buttonKey = source.getKey();
        Pattern pattern = Pattern.compile("(\\d+)$");
        Matcher matcher = pattern.matcher(buttonKey);
        String suffix = matcher.find() ? matcher.group(1) : "0";

        // 构建缓存键
        String cacheKey = "dishSearch" + suffix;
        String dishName = cache.get(cacheKey);
        if (dishName == null) {
            return;
        }
        String dishNameTrimmed = dishName.replaceAll("\\s+", "");
        QFilter qFilter = new QFilter("name", QCP.equals, dishNameTrimmed);

        DynamicObject single = null;
        // 查找匹配的书籍
        for (DynamicObject result : dys) {
            if (result.getString("name").replaceAll("\\s+", "").equals(dishNameTrimmed)) {// 匹配书籍名
                single = result;// 获取单条数据
                String dishId = single.getString("name"); // 获取当前行菜品ID
                // 创建新的列表展示参数
                ListShowParameter nxtList = new ListShowParameter();
                nxtList.setFormId("bos_list"); // 固定的表单ID
                nxtList.setBillFormId("up14_dish"); // 列表对应的单据字段
                // 添加自定义参数
                nxtList.setCustomParam("dishId", dishId);
                //添加过滤条件
                QFilter filter = new QFilter("name", QCP.equals, dishId);
                nxtList.getListFilterParameter().setFilter(filter);
                // 设置弹窗样式
                nxtList.getOpenStyle().setShowType(ShowType.Modal);
                //nxtList.setStatus(OperationStatus.VIEW);// 查看
                this.getView().showForm(nxtList);
                break;
            }
        }
    }

    @Override
    public void afterCreateNewData(EventObject e) {
        super.afterCreateNewData(e);

        // 获取分布式无会话缓存
        DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");
        int cnt = Integer.parseInt(cache.get("dishSearchCnt"));
        if (cnt >= 9) {
            cnt = 9;
        }
        // 为每个按钮添加点击监听器，并根据缓存中的书籍数量设置按钮的可见性
        for (int i = 1; i <= 9; i++) {
            this.addClickListeners("up14_imageap" + i);
            if (i > cnt) {
                this.getView().setVisible(false, "up14_imageap" + i);
            }
        }
        List<String> dishArray = new ArrayList<>();
        for (int i = 1; i <= cnt; i++) {
            dishArray.add(cache.get("dishSearch" + i));
        }

        String fields = "name,up14_dpicturefield";// 加载字段
        QFilter[] filters = new QFilter[0];
        // 加载书籍列表
        DynamicObject[] dys = BusinessDataServiceHelper.load("up14_dish", fields, filters);
        int index = 0;
        // 设置每个按钮对应的图片
        for (String v : dishArray) {
            index++;
            for (DynamicObject single : dys) {
                if (single.getString("name").replaceAll("\\s+", "").equals(v.replaceAll("\\s+", ""))) {
                    String url = single.getString("up14_dpicturefield");
                    Image image = this.getView().getControl("up14_imageap" + index);
//                      image.setUrl("http://" + MY_IP + ":8881/ierp/attachment/downloadImage/" + url);// 图片地址
                    image.setUrl(System.getProperty("domain.contextUrl") + "/attachment/downloadImage/" + url);// 图片地址
                    break;
                }
            }
        }
    }
}