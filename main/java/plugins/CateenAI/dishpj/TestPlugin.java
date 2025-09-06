package plugins.CateenAI.dishpj;


import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.form.control.Control;
import kd.bos.form.control.Rate;
import kd.bos.form.control.events.RateEvent;
import kd.bos.form.control.events.RateListener;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;

import java.util.Arrays;
import java.util.EventObject;

public class TestPlugin extends AbstractFormPlugin implements RateListener {

    @Override
    public void registerListener(EventObject e) {
        Rate rate = this.getControl("up14_rateap");
        rate.addRateListener(this);
    }

    @Override
    public void afterCreateNewData(EventObject e) {
        super.afterCreateNewData(e);

        // 设置默认分数为0
        setDefaultScore();
    }

    /**
     * 设置默认分数
     */
    private void setDefaultScore() {
        // 设置评分控件默认值
        Rate rate = this.getControl("up14_rateap");
        rate.setRateScore(0);

        // 设置文本字段默认值
        this.getModel().setValue("up14_textfield2", "0");
    }

    @Override
    public void update(RateEvent rateEvent) {
        // 获取当前评分值
        Number rateScore = rateEvent.getRateScore();
        String rateScoreStr = rateScore.toString();

        // 更新当前表单的文本字段
        this.getModel().setValue("up14_textfield2", rateScoreStr);

        // 如果单据已保存到数据库，更新数据库记录
        updateDatabaseIfSaved(rateScoreStr);
    }

    /**
     * 如果单据已保存到数据库，更新数据库记录
     */
    private void updateDatabaseIfSaved(String rateScoreStr) {
        Object currentBillId = this.getModel().getDataEntity().getPkValue();

        // 检查单据是否已保存（有ID表示已保存）
        if (currentBillId != null) {
            // 设置查询字段和过滤条件
            String fields = "number,up14_textfield2";
            QFilter idFilter = new QFilter("id", QCP.equals, currentBillId);

            // 加载当前单据
            DynamicObject[] dys = BusinessDataServiceHelper.load(
                    "up14_comments",
                    fields,
                    new QFilter[]{idFilter}
            );

            // 更新当前单据的字段
            for (DynamicObject obj : dys) {
                obj.set("up14_textfield2", rateScoreStr);
                // 保存更新
                SaveServiceHelper.update(new DynamicObject[]{obj});
            }
        }
    }
}