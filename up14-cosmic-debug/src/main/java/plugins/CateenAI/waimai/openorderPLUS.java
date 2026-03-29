package plugins.CateenAI.waimai;

import kd.bos.bill.AbstractBillPlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.OperateOption;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.operate.result.OperationResult;
import kd.bos.form.ConfirmCallBackListener;
import kd.bos.form.MessageBoxOptions;
import kd.bos.form.MessageBoxResult;
import kd.bos.form.control.events.ItemClickEvent;
import kd.bos.form.events.BeforeClosedEvent;
import kd.bos.form.events.MessageBoxClosedEvent;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.OperationServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.math.BigDecimal;
import java.util.EventObject;

/**
 * 标准单据列表插件
 */
public class openorderPLUS extends AbstractBillPlugIn implements Plugin {

    @Override
    public void beforeClosed(BeforeClosedEvent e){            //忽略关闭受到的阻碍
        super.beforeClosed(e);
        e.setCheckDataChange(false);
    }


    @Override
    public void registerListener(EventObject e) {
        this.addItemClickListeners("tbmain");
    }


    @Override
    public void beforeBindData(EventObject e) {
        try {
            long pkValue = this.getView().getFormShowParameter().getCustomParam("dish");
            this.getModel().setValue("up14_basedatafield1", pkValue);    //使基础资料字段对其进行携带
        }catch (NullPointerException ne){
            return;
        }
    }

    @Override
    public void afterCreateNewData(EventObject e){
        long billNo=(long)(Math.random()*Math.pow(10,15));
        this.getModel().setValue("billNo",billNo);
        long randomFourDigit = 1000 + (long)(Math.random() * 9000);
        this.getModel().setValue("up14_mealid",randomFourDigit);




    }
    @Override
    public void itemClick(ItemClickEvent evt) {
        super.itemClick(evt);
        if(evt.getItemKey().equalsIgnoreCase("up14_baritemap")){
            try{
                //收货地址不填不能提交
                String address=(String)this.getModel().getValue("up14_address");
                if(address==null||address.isEmpty()){
                    this.getView().showMessage("请填写收货地址！");
                    return ;
                }
                //余额的逻辑
                RequestContext rc= RequestContext.get();
                String nowUser=rc.getUserName();
                String fields="up14_syamountfield,up14_integerfield,up14_combofield,up14_integerfield1";
                //想要查询的字段名
                QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);
                DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});
                // 获取当前余额
                BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");
                BigDecimal price = (BigDecimal)this.getModel().getValue("up14_price");
                //判断会员身份
                Integer comboMoney=dys.getInt("up14_integerfield1");
                String combo=dys.getString("up14_combofield");
                if(!combo.equalsIgnoreCase("2")) {

                    if (comboMoney >= 200 && comboMoney <= 500) {
                        dys.set("up14_combofield", "1");
                    } else if (comboMoney > 500) {
                        dys.set("up14_combofield", "2");
                    } else {
                        dys.set("up14_combofield", "0");
                    }
                }
//如果currentBalance小于price，则return
                if(currentBalance.compareTo(price)<0){
                    this.getView().showMessage("余额不足！");
                    return ;
                }else{

                String callBackId="IsSetValue";
                ConfirmCallBackListener listener = new ConfirmCallBackListener(callBackId,this);
                this.getView().showConfirm("确认支付订单吗？", MessageBoxOptions.YesNoCancel,listener);}
            }catch (Exception ex){
                this.getView().showMessage(ex.getMessage());
            }
        }
    }



    @Override
    public void confirmCallBack(MessageBoxClosedEvent messageBoxClosedEvent) {
        super.confirmCallBack(messageBoxClosedEvent);
        try {
            String callBackId= messageBoxClosedEvent.getCallBackId();
            MessageBoxResult callBackResult = messageBoxClosedEvent.getResult();

            if(callBackId.equals("IsSetValue")){
                if(callBackResult.equals(MessageBoxResult.Yes)){
                    long pkValue = this.getView().getFormShowParameter().getCustomParam("dish");
                    int num = (int) this.getModel().getValue("up14_number");
                    if (num <= 0) {
                        this.getView().showMessage("菜品数量必须大于0");
                        return;
                    }
//余额的逻辑
                    RequestContext rc = RequestContext.get();
                    String nowUser = rc.getUserName();
                    String fields = "up14_syamountfield,up14_integerfield,up14_combofield,up14_integerfield1";
                    //想要查询的字段名
                    QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
                    DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});
                    // 获取当前余额
                    BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");
                    BigDecimal price = (BigDecimal) this.getModel().getValue("up14_price");

//如果currentBalance小于price，则return
                    if (currentBalance.compareTo(price) < 0) {
                        this.getView().showMessage("余额不足！");
                        return;
                    } else {
                        //扣除余额
                        BigDecimal newBalance = currentBalance.subtract(price);
                        dys.set("up14_syamountfield", newBalance);

                        //会员判断逻辑
                        Integer integerBalance = price.intValue();
                        if (dys.getString("up14_combofield").equalsIgnoreCase("0")) {
                            Integer normal=integerBalance;
                            Integer n=dys.getInt("up14_integerfield");
                            Integer m=dys.getInt("up14_integerfield1");
                            dys.set("up14_integerfield", normal+n);
                            dys.set("up14_integerfield1", normal+m);
                        }

                        else if (dys.getString("up14_combofield").equalsIgnoreCase("1")) {
                            //定义一个Integer变量，变量名字是silver,silver的值为integerBalance的2倍
                            Integer silver=integerBalance*2;
                            Integer n=dys.getInt("up14_integerfield");
                            Integer m=dys.getInt("up14_integerfield1");
                            dys.set("up14_integerfield", silver+n);
                            dys.set("up14_integerfield1", silver+m);
                        }else if (dys.getString("up14_combofield").equalsIgnoreCase("2")) {
                            Integer gold=integerBalance*3;
                            Integer n=dys.getInt("up14_integerfield");
                            Integer m=dys.getInt("up14_integerfield1");
                            dys.set("up14_integerfield", gold+n);
                            dys.set("up14_integerfield1", gold+m);
                        }

                        SaveServiceHelper.save(new DynamicObject[]{dys});

                        //商家赚米
                        String bname=this.getModel().getValue("up14_storename").toString();
                        QFilter[] bFilter = new QFilter[]{new QFilter("name", QCP.equals, bname)};
                        DynamicObject bys=BusinessDataServiceHelper.loadSingle("up14_business","up14_money,up14_monthlysales", bFilter);
                        BigDecimal currentMoney = bys.getBigDecimal("up14_money");
                        bys.set("up14_money", currentMoney.add(price));
                        //月销售量
                        Integer monthSales = bys.getInt("up14_monthlysales");
                        Integer newMonthSales = monthSales +(Integer) this.getModel().getValue("up14_number");
                        bys.set("up14_monthlysales", newMonthSales);
                        SaveServiceHelper.save(new DynamicObject[]{bys});


                        //根据焦点行id获取基础资料
                        DynamicObject dishSingle = BusinessDataServiceHelper.loadSingle("up14_dish", new QFilter[]{new QFilter("id", QCP.equals, pkValue)});
                        Integer monAmount = dishSingle.getInt("up14_monamount");
                        Integer number = (Integer) this.getModel().getValue("up14_number");
                        dishSingle.set("up14_monamount", monAmount + number);
                        //刷新一下
                        SaveServiceHelper.save(new DynamicObject[]{dishSingle});

                        //消费记录
                        DynamicObject purchaseHistory = BusinessDataServiceHelper.newDynamicObject("up14_purchase_history");
                        purchaseHistory.set("billno", this.getModel().getValue("billno"));
                        purchaseHistory.set("up14_time1", this.getModel().getValue("up14_time"));
                        purchaseHistory.set("up14_name", this.getModel().getValue("up14_name"));
                        purchaseHistory.set("up14_number", this.getModel().getValue("up14_number"));
                        purchaseHistory.set("up14_price", this.getModel().getValue("up14_price"));
                        purchaseHistory.set("up14_dishway", "外卖");
                        purchaseHistory.set("up14_store",this.getModel().getValue("up14_storename"));
                        purchaseHistory.set("creator",this.getModel().getValue("creator"));
                        purchaseHistory.set("billstatus",this.getModel().getValue("billstatus"));
                        if (dys.getString("up14_combofield").equalsIgnoreCase("0")) {
                            Integer normal=integerBalance;
                            purchaseHistory.set("up14_textfield", normal.toString());
                        }
                        else if (dys.getString("up14_combofield").equalsIgnoreCase("1")) {
                            //定义一个Integer变量，变量名字是silver,silver的值为integerBalance的2倍
                            Integer normal=integerBalance;
                            purchaseHistory.set("up14_textfield", normal.toString()+"X2");

                        }else if (dys.getString("up14_combofield").equalsIgnoreCase("2")) {
                            Integer normal=integerBalance;
                            purchaseHistory.set("up14_textfield", normal.toString()+"X3");
                        }
                        SaveServiceHelper.save(new DynamicObject[]{purchaseHistory});
                        //商家端的订单记录
                        DynamicObject businessOrder=BusinessDataServiceHelper.newDynamicObject("up14_waimai");
                        businessOrder.set("billstatus","B");
                        businessOrder.set("up14_picturefield",this.getModel().getValue("up14_dpicturefield"));
                        businessOrder.set("billno",this.getModel().getValue("billno"));
                        businessOrder.set("up14_dishname",this.getModel().getValue("up14_name"));
                        businessOrder.set("up14_storename",this.getModel().getValue("up14_storename"));
                        businessOrder.set("up14_danprice",this.getModel().getValue("up14_dishprice"));
                        businessOrder.set("up14_dishprice",this.getModel().getValue("up14_price"));
                        businessOrder.set("up14_tijaiotime",this.getModel().getValue("up14_time"));
                        businessOrder.set("up14_isbn",this.getModel().getValue("up14_mealid"));
                        businessOrder.set("up14_number",this.getModel().getValue("up14_number"));
                        businessOrder.set("up14_address",this.getModel().getValue("up14_address"));
                        businessOrder.set("up14_storewenzi",this.getModel().getValue("up14_storewenzi"));
                        businessOrder.set("up14_adrivetime",this.getModel().getValue("up14_adrivetime"));
                        businessOrder.set("up14_combofield","1"); // 设置订单状态为已支付
                        SaveServiceHelper.save(new DynamicObject[]{businessOrder});
                        this.getModel().setValue("up14_combofield","1");




                        OperationResult submit = OperationServiceHelper.executeOperate("submit", "up14_order1", new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
                        this.getView().showMessage("订单支付成功！");

                        this.getView().close();


                    }
                }else if(callBackResult.equals(MessageBoxResult.No)){
                    long pkValue = this.getView().getFormShowParameter().getCustomParam("dish");
                    int num = (int) this.getModel().getValue("up14_number");
                    if (num <= 0) {
                        this.getView().showMessage("菜品数量必须大于0");
                        return;
                    }


                    //商家端的订单记录
                    DynamicObject businessOrder=BusinessDataServiceHelper.newDynamicObject("up14_waimai");

                    businessOrder.set("up14_picturefield",this.getModel().getValue("up14_dpicturefield"));
                    businessOrder.set("billno",this.getModel().getValue("billno"));
                    businessOrder.set("up14_dishname",this.getModel().getValue("up14_name"));
                    businessOrder.set("up14_storename",this.getModel().getValue("up14_storename"));
                    businessOrder.set("up14_danprice",this.getModel().getValue("up14_dishprice"));
                    businessOrder.set("up14_dishprice",this.getModel().getValue("up14_price"));
                    businessOrder.set("up14_tijaiotime",this.getModel().getValue("up14_time"));
                    businessOrder.set("up14_isbn","暂未支付");
                    businessOrder.set("up14_number",this.getModel().getValue("up14_number"));
                    businessOrder.set("up14_address",this.getModel().getValue("up14_address"));
                    businessOrder.set("up14_storewenzi",this.getModel().getValue("up14_storewenzi"));
                    businessOrder.set("up14_adrivetime",this.getModel().getValue("up14_adrivetime"));
                    businessOrder.set("billstatus","A");
                    businessOrder.set("up14_combofield","0"); // 设置订单状态为已支付
                    SaveServiceHelper.save(new DynamicObject[]{businessOrder});
                    this.getModel().setValue("up14_combofield","0");
                    this.getModel().setValue("up14_mealid","暂未支付");

                    OperationResult submit = OperationServiceHelper.executeOperate("submit", "up14_order1", new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
                    if (submit.isSuccess()) {
                        // 获取当前单据的数据实体
                        DynamicObject billEntity = this.getModel().getDataEntity();

                        // 设置 billstatus 字段的值为 "A"
                        billEntity.set("billstatus", "A");
                        this.getModel().setValue("up14_adrivetime",null);
                        // 保存更改
                        OperationResult saveResult = SaveServiceHelper.saveOperate("up14_order", new DynamicObject[]{billEntity}, OperateOption.create());
                        this.getView().showMessage("订单已流转！");}

                    this.getView().close();


                }

                else if(callBackResult.equals(MessageBoxResult.Cancel)){
                    this.getView().showMessage("用户取消了订单！");
                }
            }
        }catch (Exception ex){



            String callBackId= messageBoxClosedEvent.getCallBackId();
            MessageBoxResult callBackResult = messageBoxClosedEvent.getResult();

            if(callBackId.equals("IsSetValue")){
                if(callBackResult.equals(MessageBoxResult.Yes)){
                    long pkValue = this.getView().getFormShowParameter().getCustomParam("dish");
                    int num = (int) this.getModel().getValue("up14_number");
                    if (num <= 0) {
                        this.getView().showMessage("菜品数量必须大于0");
                        return;
                    }
//余额的逻辑
                    RequestContext rc = RequestContext.get();
                    String nowUser = rc.getUserName();
                    String fields = "up14_syamountfield";
                    //想要查询的字段名
                    QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
                    DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});
                    // 获取当前余额
                    BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");
                    BigDecimal price = (BigDecimal) this.getModel().getValue("up14_price");

//如果currentBalance小于price，则return
                    if (currentBalance.compareTo(price) < 0) {
                        this.getView().showMessage("余额不足！");
                        return;
                    } else {
                        //扣除余额
                        BigDecimal newBalance = currentBalance.subtract(price);
                        dys.set("up14_syamountfield", newBalance);
                        SaveServiceHelper.save(new DynamicObject[]{dys});

                        //根据焦点行id获取基础资料
                        DynamicObject dishSingle = BusinessDataServiceHelper.loadSingle("up14_dish", new QFilter[]{new QFilter("id", QCP.equals, pkValue)});
                        Integer monAmount = dishSingle.getInt("up14_monamount");
                        Integer number = (Integer) this.getModel().getValue("up14_number");
                        dishSingle.set("up14_monamount", monAmount + number);
                        //刷新一下
                        SaveServiceHelper.save(new DynamicObject[]{dishSingle});

                        //消费记录
                        DynamicObject purchaseHistory = BusinessDataServiceHelper.newDynamicObject("up14_purchase_history");
                        purchaseHistory.set("billno", this.getModel().getValue("billno"));
                        purchaseHistory.set("up14_time1", this.getModel().getValue("up14_time"));
                        purchaseHistory.set("up14_name", this.getModel().getValue("up14_name"));
                        purchaseHistory.set("up14_number", this.getModel().getValue("up14_number"));
                        purchaseHistory.set("up14_price", this.getModel().getValue("up14_price"));
                        purchaseHistory.set("up14_dishway", "外卖");
                        purchaseHistory.set("up14_store",this.getModel().getValue("up14_storename"));
                        purchaseHistory.set("creator",this.getModel().getValue("creator"));
                        purchaseHistory.set("billstatus",this.getModel().getValue("billstatus"));
                        SaveServiceHelper.save(new DynamicObject[]{purchaseHistory});
                        //商家端的订单记录
                        DynamicObject businessOrder=BusinessDataServiceHelper.newDynamicObject("up14_waimai");
                        businessOrder.set("billstatus","B");
                        businessOrder.set("up14_picturefield",this.getModel().getValue("up14_dpicturefield"));
                        businessOrder.set("billno",this.getModel().getValue("billno"));
                        businessOrder.set("up14_dishname",this.getModel().getValue("up14_name"));
                        businessOrder.set("up14_storename",this.getModel().getValue("up14_storename"));
                        businessOrder.set("up14_danprice",this.getModel().getValue("up14_dishprice"));
                        businessOrder.set("up14_dishprice",this.getModel().getValue("up14_price"));
                        businessOrder.set("up14_tijaiotime",this.getModel().getValue("up14_time"));
                        businessOrder.set("up14_isbn",this.getModel().getValue("up14_mealid"));
                        businessOrder.set("up14_number",this.getModel().getValue("up14_number"));
                        businessOrder.set("up14_address",this.getModel().getValue("up14_address"));
                        businessOrder.set("up14_storewenzi",this.getModel().getValue("up14_storewenzi"));
                        businessOrder.set("up14_adrivetime",this.getModel().getValue("up14_adrivetime"));
                        businessOrder.set("up14_combofield","1"); // 设置订单状态为已支付
                        SaveServiceHelper.save(new DynamicObject[]{businessOrder});
                        this.getModel().setValue("up14_combofield","1");




                        OperationResult submit = OperationServiceHelper.executeOperate("submit", "up14_order1", new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
                        this.getView().showMessage("订单支付成功！");

                        this.getView().close();


                    }
                }else if(callBackResult.equals(MessageBoxResult.No)){
                    long pkValue = this.getView().getFormShowParameter().getCustomParam("dish");
                    int num = (int) this.getModel().getValue("up14_number");
                    if (num <= 0) {
                        this.getView().showMessage("菜品数量必须大于0");
                        return;
                    }


                    //商家端的订单记录
                    DynamicObject businessOrder=BusinessDataServiceHelper.newDynamicObject("up14_waimai");

                    businessOrder.set("up14_picturefield",this.getModel().getValue("up14_dpicturefield"));
                    businessOrder.set("billno",this.getModel().getValue("billno"));
                    businessOrder.set("up14_dishname",this.getModel().getValue("up14_name"));
                    businessOrder.set("up14_storename",this.getModel().getValue("up14_storename"));
                    businessOrder.set("up14_danprice",this.getModel().getValue("up14_dishprice"));
                    businessOrder.set("up14_dishprice",this.getModel().getValue("up14_price"));
                    businessOrder.set("up14_tijaiotime",this.getModel().getValue("up14_time"));
                    businessOrder.set("up14_isbn","暂未支付");
                    businessOrder.set("up14_number",this.getModel().getValue("up14_number"));
                    businessOrder.set("up14_address",this.getModel().getValue("up14_address"));
                    businessOrder.set("up14_storewenzi",this.getModel().getValue("up14_storewenzi"));
                    businessOrder.set("up14_adrivetime",this.getModel().getValue("up14_adrivetime"));
                    businessOrder.set("billstatus","A");
                    businessOrder.set("up14_combofield","0"); // 设置订单状态为已支付
                    SaveServiceHelper.save(new DynamicObject[]{businessOrder});
                    this.getModel().setValue("up14_combofield","0");
                    this.getModel().setValue("up14_mealid","暂未支付");

                    OperationResult submit = OperationServiceHelper.executeOperate("submit", "up14_order1", new DynamicObject[]{this.getModel().getDataEntity()}, OperateOption.create());
                    if (submit.isSuccess()) {
                        // 获取当前单据的数据实体
                        DynamicObject billEntity = this.getModel().getDataEntity();

                        // 设置 billstatus 字段的值为 "A"
                        billEntity.set("billstatus", "A");
                        this.getModel().setValue("up14_adrivetime",null);
                        // 保存更改
                        OperationResult saveResult = SaveServiceHelper.saveOperate("up14_order", new DynamicObject[]{billEntity}, OperateOption.create());
                        this.getView().showMessage("订单未支付！");}

                    this.getView().close();


                }

                else if(callBackResult.equals(MessageBoxResult.Cancel)){
                    this.getView().showMessage("用户取消了订单！");
                }
            }
        }
    }


}