package plugins.CateenAI.business;

import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.LocaleString;
import kd.bos.exception.KDException;
import kd.bos.orm.query.QFilter;
import kd.bos.schedule.executor.AbstractTask;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.user.UserServiceHelper;
import kd.bos.servicehelper.workflow.MessageCenterServiceHelper;
import kd.bos.workflow.engine.msg.info.MessageInfo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 后台任务插件
 */
public class autofoodtest extends AbstractTask  {
    @Override
    public void execute(RequestContext requestContext, Map<String, Object> map) throws KDException {
        // 获取食材库中所有食材信息
        String fields = "modifytime,up14_shelflife,up14_decimalfield,name";
        QFilter[] filters = new QFilter[0];
        DynamicObject[] dys = BusinessDataServiceHelper.load("up14_ingredients", fields, filters);

        String info = "警告，以下食材数量已小于五个单位:\n";

        for (DynamicObject single : dys) {
            // 获取食材库中食材单位数量
            BigDecimal seatState = single.getBigDecimal("up14_decimalfield");
            // 如果食材单位数量大于5，则跳过
            if (seatState.compareTo(BigDecimal.valueOf(5)) > 0) continue;


            String orderNumber = single.getString("name");
            // 添加信息
            info += orderNumber + "\n";

            // 删除超时堂食订单


        }
        // 如果当前没有订单超时，则直接返回
        if (info.equals("警告，以下食材数量已小于五个单位:\n")) return;


        // 开始发送站内消息
        MessageInfo messageInfo = new MessageInfo();
        LocaleString title = new LocaleString();
        title.setLocaleValue_zh_CN("警告，食材数量低");
        messageInfo.setMessageTitle(title);
        LocaleString content = new LocaleString();
        content.setLocaleValue_zh_CN(info);
        messageInfo.setMessageContent(content);

        //获取当前的业务单元
        long orgId = requestContext.getOrgId();

        // 获取业务单元中所有的用户
        List<Long> allUsersOfOrg = UserServiceHelper.getAllUsersOfOrg(orgId);
        ArrayList<Long> ids = new ArrayList<Long>();

        // 获取当前作业负责人id
        ids.add(requestContext.getCurrUserId());
        messageInfo.setUserIds(ids);
        messageInfo.setType(MessageInfo.TYPE_MESSAGE);
        messageInfo.setTag("食材数量低");
        // 发送消息
        MessageCenterServiceHelper.sendMessage(messageInfo);

        /**
         * 食材即将过保质期
         */
        String info1 = "食材库中以下食材将过期:\n";


        for (DynamicObject single : dys) {


            // 获取生产时间和保质期信息
            String submitTimeStr = single.getString("modifytime");//生产日期
            LocalDateTime now = LocalDateTime.now();//当前时间

            String shelfLife = single.getString("up14_shelflife");//保质期
            LocalDateTime productionDate = ProductionDateCalculator.calculateProductionDate(shelfLife, now);// 计算生产日期
            LocalDateTime time =productionDate.minusDays(7);//减去7天
            if (!(compareTimeStrings(productionDate.toString(), submitTimeStr)>=0&&compareTimeStrings(submitTimeStr,time.toString() )>=0)) continue;

            String orderNumber = single.getString("name");


            // 添加信息
            info1 += orderNumber + "\n";


        }
        // 如果当前没有订单超时，则直接返回
        if (info1.equals("食材库中以下食材将过期:\n")) return;


        // 开始发送站内消息
        MessageInfo messageInfo1 = new MessageInfo();
        LocaleString title1 = new LocaleString();
        title1.setLocaleValue_zh_CN("食材即将过期");
        messageInfo1.setMessageTitle(title1);
        LocaleString content1 = new LocaleString();
        content1.setLocaleValue_zh_CN(info1);
        messageInfo1.setMessageContent(content1);

        //获取当前的业务单元
        long orgId1 = requestContext.getOrgId();

        // 获取业务单元中所有的用户
        List<Long> allUsersOfOrg1 = UserServiceHelper.getAllUsersOfOrg(orgId1);
        ArrayList<Long> ids1 = new ArrayList<Long>();

        // 获取当前作业负责人id
        ids1.add(requestContext.getCurrUserId());
        messageInfo1.setUserIds(ids1);
        messageInfo1.setType(MessageInfo.TYPE_MESSAGE);
        messageInfo1.setTag("食材过期预警");

        // 发送消息
        MessageCenterServiceHelper.sendMessage(messageInfo1);
/**
 * 食材过保质期
 */
        String info2 = "食材库中以下食材将过期:\n";
        for (DynamicObject single : dys) {


            // 获取生产时间和保质期信息
            String submitTimeStr = single.getString("modifytime");//生产日期
            LocalDateTime now = LocalDateTime.now();//当前时间

            String shelfLife = single.getString("up14_shelflife");//保质期
            LocalDateTime productionDate = ProductionDateCalculator.calculateProductionDate(shelfLife, now);// 计算生产日期
            if (!(compareTimeStrings(productionDate.toString(), submitTimeStr)>=0)) continue;

            String orderNumber = single.getString("name");


            // 添加信息
            info2 += orderNumber + "\n";


        }
        // 如果当前没有订单超时，则直接返回
        if (info2.equals("食材库中以下食材将过期:\n")) return;


        // 开始发送站内消息
        MessageInfo messageInfo2 = new MessageInfo();
        LocaleString title2 = new LocaleString();
        title2.setLocaleValue_zh_CN("食材即将过期");
        messageInfo2.setMessageTitle(title2);
        LocaleString content2 = new LocaleString();
        content2.setLocaleValue_zh_CN(info1);
        messageInfo2.setMessageContent(content2);

        //获取当前的业务单元
        long orgId2 = requestContext.getOrgId();

        // 获取业务单元中所有的用户
        List<Long> allUsersOfOrg2 = UserServiceHelper.getAllUsersOfOrg(orgId2);
        ArrayList<Long> ids2 = new ArrayList<Long>();

        // 获取当前作业负责人id
        ids2.add(requestContext.getCurrUserId());
        messageInfo2.setUserIds(ids2);
        messageInfo2.setType(MessageInfo.TYPE_MESSAGE);
        messageInfo2.setTag("食材过期预警");

        // 发送消息
        MessageCenterServiceHelper.sendMessage(messageInfo2);
    }

    public static int compareTimeStrings(String time1, String time2) {
        // 标准化两个时间字符串
        String normalized1 = robustNormalize(time1);
        String normalized2 = robustNormalize(time2);

        // 直接比较标准化后的字符串
        return normalized1.compareTo(normalized2);
    }

    private static String robustNormalize(String timeStr) {
        // 处理空值情况
        if (timeStr == null || timeStr.isEmpty()) {
            return "0000-00-00 00:00:00";
        }

        // 统一分隔符：将T替换为空格
        String unified = timeStr.replace('T', ' ');

        // 查找毫秒部分的位置
        int dotIndex = unified.indexOf('.');
        if (dotIndex != -1) {
            // 截断毫秒部分
            unified = unified.substring(0, dotIndex);
        }

        // 分割日期和时间部分
        String[] parts = unified.split(" ");
        if (parts.length < 2) {
            // 如果只有日期部分，补充默认时间
            return parts[0] + " 00:00:00";
        }

        // 处理时间部分
        String[] timeParts = parts[1].split(":");
        StringBuilder timeBuilder = new StringBuilder();

        // 确保时、分、秒都存在
        for (int i = 0; i < 3; i++) {
            if (i < timeParts.length) {
                // 确保两位数格式
                String segment = timeParts[i];
                if (segment.length() == 1) {
                    timeBuilder.append('0');
                }
                timeBuilder.append(segment);
            } else {
                // 补充缺失的部分
                timeBuilder.append("00");
            }

            if (i < 2) timeBuilder.append(':');
        }

        // 返回标准格式：yyyy-MM-dd HH:mm:ss
        return parts[0] + " " + timeBuilder.toString();
    }
}