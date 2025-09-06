package plugins.CateenAI.selectcar;

import kd.bos.bill.AbstractBillPlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.servicehelper.workflow.WorkflowServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.EventObject;

/**
 * 单据界面插件
 */
public class wpay extends AbstractBillPlugIn implements Plugin {
    @Override
    public void registerListener(EventObject e) {
        this.addItemClickListeners("tbmain");
    }

    @Override
    public void afterCreateNewData(EventObject e) {
        int random = (int) (Math.random() * 10000);
        String randomString = String.valueOf(random);
        this.getModel().setValue("up14_textfield4", random);
    }

    @Override
    public void itemClick(ItemClickEvent evt) {
        super.itemClick(evt);
        if (evt.getItemKey().equalsIgnoreCase("bar_submit")) {
            processPaymentAndCreateOrders(evt);
        }
    }

    /**
     * 处理支付逻辑并创建订单
     * @param evt 按钮点击事件对象
     */
    private void processPaymentAndCreateOrders(ItemClickEvent evt) {
        // 1. 支付逻辑
        RequestContext rc = RequestContext.get();
        String nowUser = rc.getUserName();
        String fields = "up14_syamountfield,up14_integerfield,up14_combofield,up14_integerfield1";
        QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
        DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});

        // 获取当前余额
        BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");
        BigDecimal price = (BigDecimal) this.getModel().getValue("up14_price");

        // 学生扣除余额
        BigDecimal newBalance = currentBalance.subtract(price);
        dys.set("up14_syamountfield", newBalance);

        // 会员判断逻辑
        Integer integerBalance = price.intValue();
        if (dys.getString("up14_combofield").equalsIgnoreCase("0")) {
            Integer normal = integerBalance;
            Integer n = dys.getInt("up14_integerfield");
            Integer m = dys.getInt("up14_integerfield1");
            dys.set("up14_integerfield", normal + n);
            dys.set("up14_integerfield1", normal + m);
        } else if (dys.getString("up14_combofield").equalsIgnoreCase("1")) {
            Integer silver = integerBalance * 2;
            Integer n = dys.getInt("up14_integerfield");
            Integer m = dys.getInt("up14_integerfield1");
            dys.set("up14_integerfield", silver + n);
            dys.set("up14_integerfield1", silver + m);
        } else if (dys.getString("up14_combofield").equalsIgnoreCase("2")) {
            Integer gold = integerBalance * 3;
            Integer n = dys.getInt("up14_integerfield");
            Integer m = dys.getInt("up14_integerfield1");
            dys.set("up14_integerfield", gold + n);
            dys.set("up14_integerfield1", gold + m);
        }

        // 保存学生数据
        SaveServiceHelper.save(new DynamicObject[]{dys});

        // 2. 创建订单
        DynamicObject cart = this.getModel().getDataEntity(); // 从表单模型获取数据实体
        createOrders(cart, dys);
    }

    /**
     * 创建订单和触发工作流
     * @param cart 购物车数据
     * @param dys 学生数据
     */
    private void createOrders(DynamicObject cart, DynamicObject dys) {
        // 获取购物车其他数据
        String customer = cart.getString("up14_textfield4");
        String beizhu = cart.getString("up14_beizhu");
        //获取收货地址
        String address = cart.getString("up14_textfield");

        // 添加空值检查
        if (customer == null || beizhu == null) {
            this.getView().showMessage("购物车数据不完整，请检查表单字段");
            return;
        }

        DynamicObjectCollection items = cart.getDynamicObjectCollection("entryentity");
        if (items == null || items.isEmpty()) {
            this.getView().showMessage("购物车为空，请添加商品");
            return;
        }
        // 为每一行数据创建点餐单据
        for (DynamicObject item : items) {
            // 创建点餐单据

            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"));

            DynamicObject order1 = BusinessDataServiceHelper.newDynamicObject("up14_order1");
            // 设置订单编号为15位随机数
            order1.set("billno", String.valueOf((int) (Math.random() * 100000000000000L)));
            // 修复：确保字段名与实体设计器定义完全一致
            order1.set("up14_dpicturefield", item.get("up14_picturefield"));
            order1.set("up14_storename", item.get("up14_textfield3"));
            order1.set("up14_name", item.get("up14_textfield2"));
            order1.set("up14_dishprice", item.get("up14_amountfield2"));
            order1.set("up14_price", item.get("up14_amountfield1"));
            order1.set("up14_address", address);

            // 修复：使用实体实际存在的字段
            order1.set("up14_mealid", customer);
            order1.set("up14_storewenzi", beizhu);
            order1.set("billstatus", "A");
            // 新增：设置时间字段
            order1.set("createtime", Date.from(now.toInstant()));
            order1.set("modifytime", Date.from(now.toInstant()));
            // 设置up14_tijiaotime字段（使用相同的时间）
            order1.set("up14_time", Date.from(ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).toInstant()));




            // 保存点餐单据
            SaveServiceHelper.save(new DynamicObject[]{order1});

            // 启动点餐工作流
            try {
                WorkflowServiceHelper.tryTriggerProcessByProcNumber(
                        order1.getPkValue().toString(),
                        "Proc_up14_order1_audit_3",
                        "up14_order1",
                        null
                );
            } catch (Exception ex) {
                // 添加详细错误日志
                this.getView().showMessage("工作流启动失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }



}