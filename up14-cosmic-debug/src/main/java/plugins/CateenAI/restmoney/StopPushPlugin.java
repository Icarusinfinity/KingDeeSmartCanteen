package plugins.CateenAI.restmoney;


import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.DynamicObjectCollection;
import kd.bos.form.events.BeforeDoOperationEventArgs;
import kd.bos.form.operate.FormOperate;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.QueryServiceHelper;
import kd.bos.logging.Log;
import kd.bos.logging.LogFactory;

public class StopPushPlugin extends AbstractFormPlugin {

    private static final Log logger = LogFactory.getLog(StopPushPlugin.class);

    private static final String PUSH_OPERATION_KEY = "push";
    private static final String STUDENT_FORM_ID = "up14_student"; // 学生表单标识
    private static final String SCORE_FIELD = "up14_integerfield"; // 积分字段标识
    private static final String NAME_FIELD = "name"; // 姓名字段标识

    @Override
    public void beforeDoOperation(BeforeDoOperationEventArgs e) {
        super.beforeDoOperation(e);

        FormOperate operate = (FormOperate) e.getSource();
        String operationKey = operate.getOperateKey();

        if (PUSH_OPERATION_KEY.equals(operationKey)) {
            // 获取当前单据的创建人姓名
            String creatorName = getCreatorName();

            if (creatorName == null || creatorName.isEmpty()) {
                this.getView().showTipNotification("无法获取创建人信息");
                e.setCancel(true);
                return;
            }

            // 通过创建人姓名查询学生积分
            Integer score = getStudentScoreByName(creatorName);

            if (score != null && score < 0) {
                e.setCancel(true);
                this.getView().showMessage("您的积分为负（当前积分：" + score + "），无法通过系统退款，请联系管理员");
            }
        }
    }

    /**
     * 获取当前单据的创建人姓名
     */
    private String getCreatorName() {
        try {
            // 方法1：从当前单据获取创建人姓名
            DynamicObject currentBill = this.getModel().getDataEntity();

            // 获取创建人对象
            DynamicObject creatorObj = currentBill.getDynamicObject("creator");
            if (creatorObj != null) {
                return creatorObj.getString("name");
            }

            // 方法2：直接获取创建人姓名字段
            return currentBill.getString("creator.name");

        } catch (Exception ex) {
            logger.error("获取创建人姓名失败", ex);
            return null;
        }
    }

    /**
     * 通过姓名查询学生积分
     */
    private Integer getStudentScoreByName(String name) {
        try {
            // 创建姓名过滤条件
            QFilter nameFilter = new QFilter("up14_tname", QCP.equals, name);

            // 查询学生记录（只获取积分字段）
            DynamicObjectCollection students = QueryServiceHelper.query(
                    STUDENT_FORM_ID,
                    SCORE_FIELD, // 只查询积分字段
                    new QFilter[]{nameFilter}
            );

            // 处理查询结果
            if (students != null && !students.isEmpty()) {
                // 取第一个匹配的学生记录
                return students.get(0).getInt(SCORE_FIELD);
            }

            logger.warn("未找到姓名为 " + name + " 的学生记录");
            return null;
        } catch (Exception ex) {
            logger.error("查询学生积分失败", ex);
            return null;
        }
    }
}