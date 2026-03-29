package plugins.CateenAI.waimai;

import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.entity.datamodel.events.PackageDataEvent;
import kd.bos.form.events.AfterDoOperationEventArgs;
import kd.bos.form.operatecol.OperationColItem;
import kd.bos.list.IListView;
import kd.bos.list.column.ListOperationColumnDesc;
import kd.bos.list.plugin.AbstractListPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;
import java.util.Date;
import java.math.BigDecimal;
import java.util.List;

/**
 * 标准单据列表插件
 */
public class wmturnzhifu extends AbstractListPlugin implements Plugin {

    @Override
    public void packageData(PackageDataEvent e) {
        super.packageData(e);

        // 判断是否是操作列
        if (e.getSource() instanceof ListOperationColumnDesc) {
            // 获取当前行数据
            DynamicObject rowData = e.getRowData();

            // 获取操作列标识
            String columnKey = ((ListOperationColumnDesc) e.getSource()).getKey();

            // 只处理特定的操作列
            if ("up14_listoperationcolumna".equals(columnKey)) {
                // 获取 up14_combofield 字段值
                Object comboValue = rowData.get("up14_combofield");

                // 获取操作列的所有操作项
                List<OperationColItem> operationColItems = (List<OperationColItem>) e.getFormatValue();

                // 遍历操作项，根据条件设置显隐性
                for (OperationColItem item : operationColItems) {
                    // 只有当 up14_combofield 字段值为 0 时才显示按钮
                    boolean shouldShow = comboValue != null && "0".equals(comboValue.toString());
                    item.setVisible(shouldShow);


                }
            }
        }
    }

    @Override
    public void afterDoOperation(AfterDoOperationEventArgs args) {
        super.afterDoOperation(args);
        if ("wmpay".equals(args.getOperateKey())) {
            IListView listview = (IListView) this.getView();
            long rowPkId = (long) listview.getFocusRowPkId(); // 获取当前行主键ID
            DynamicObject tangshi = BusinessDataServiceHelper.loadSingle("up14_order1", new QFilter[]{new QFilter("id", QCP.equals, rowPkId)});


            // 使用Calendar进行时间计算
            Date currentTime = new Date();
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTime(currentTime);
            calendar.add(java.util.Calendar.MINUTE, 15);  // 增加15分钟
            Date newTime = calendar.getTime();

// 将计算后的时间赋值给长日期字段
            tangshi.set("up14_adrivetime", newTime);



            //余额的逻辑
            RequestContext rc = RequestContext.get();
            String nowUser = rc.getUserName();
            String fields = "up14_syamountfield,up14_integerfield,up14_combofield,up14_integerfield1";
            //想要查询的字段名
            QFilter qFilter = new QFilter("up14_tname", QCP.equals, nowUser);
            DynamicObject dys = BusinessDataServiceHelper.loadSingle("up14_student", fields, new QFilter[]{qFilter});
            // 获取当前余额
            BigDecimal currentBalance = dys.getBigDecimal("up14_syamountfield");
            BigDecimal price = (BigDecimal) tangshi.getBigDecimal("up14_price");
            //获取该订单的单据编号
            String billNo = (String) tangshi.getString("billno");
            //获取该订单的状态
            String billStatus = (String) tangshi.getString("up14_combofield");
//如果currentBalance小于price，则return
            if (!billStatus.equalsIgnoreCase("0")) {
               this.getView().showMessage("已支付该订单!");
               return;
            } else {
                //扣除余额
                BigDecimal newBalance = currentBalance.subtract(price);
                dys.set("up14_syamountfield", newBalance);

                //判断会员身份
                if(dys.getInt("up14_integerfield1")>=200&&dys.getInt("up14_integerfield")<=500){
                    dys.set("up14_combofield","1");
                }else if(dys.getInt("up14_integerfield1")>=500){
                    dys.set("up14_combofield","2");}
                //会员判断逻辑
                Integer integerBalance = price.intValue();
                if (dys.getString("up14_combofield").equalsIgnoreCase("0")) {
                    Integer normal=integerBalance;
                    Integer n=dys.getInt("up14_integerfield");
                    dys.set("up14_integerfield", normal+n);
                    dys.set("up14_integerfield1", normal+n);
                }
                else if (dys.getString("up14_combofield").equalsIgnoreCase("1")) {
                    //定义一个Integer变量，变量名字是silver,silver的值为integerBalance的2倍
                    Integer silver=integerBalance*2;
                    Integer n=dys.getInt("up14_integerfield");
                    dys.set("up14_integerfield", silver+n);
                    dys.set("up14_integerfield1", silver+n);
                }else if (dys.getString("up14_combofield").equalsIgnoreCase("2")) {
                    Integer gold=integerBalance*3;
                    Integer n=dys.getInt("up14_integerfield");
                    dys.set("up14_integerfield", gold+n);
                    dys.set("up14_integerfield1", gold+n);
                }
                SaveServiceHelper.save(new DynamicObject[]{dys});

                //商家赚米
                String bname=tangshi.getString("up14_storename");
                QFilter[] bFilter = new QFilter[]{new QFilter("name", QCP.equals, bname)};
                DynamicObject bys=BusinessDataServiceHelper.loadSingle("up14_business","up14_money,up14_monthlysales", bFilter);
                BigDecimal currentMoney = bys.getBigDecimal("up14_money");
                bys.set("up14_money", currentMoney.add(price));

                //月销售量
                Integer monthSales = bys.getInt("up14_monthlysales");
                Integer newMonthSales = monthSales +(Integer) tangshi.get("up14_number");
                bys.set("up14_monthlysales", newMonthSales);
                SaveServiceHelper.save(new DynamicObject[]{bys});


                SaveServiceHelper.save(new DynamicObject[]{bys});


//执行学生端订单支付的逻辑
                int randomNumber = (int) (Math.random() * 9000) + 1000;
                tangshi.set("up14_mealid", randomNumber);
                tangshi.set("up14_combofield","1");
                tangshi.set("billstatus","B");
                SaveServiceHelper.save(new DynamicObject[]{tangshi});

//执行商家端订单支付的逻辑
                QFilter qFilter1 = new QFilter("billno", QCP.equals, billNo);
                DynamicObject dys1=BusinessDataServiceHelper.loadSingle("up14_waimai", "up14_isbn,up14_combofield,billstatus", new QFilter[]{qFilter1});
                dys1.set("up14_isbn",randomNumber);
                dys1.set("up14_combofield","1");
                dys1.set("billstatus","B");
                SaveServiceHelper.save(new DynamicObject[]{dys1});

                this.getView().showSuccessNotification("订单支付成功！");
                ((IListView) this.getView()).refresh();




            }




        }
    }
}