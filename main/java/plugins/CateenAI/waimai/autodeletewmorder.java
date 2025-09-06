package plugins.CateenAI.waimai;


import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;

import kd.bos.context.RequestContext;
import kd.bos.exception.KDException;
import kd.bos.form.field.DateTimeEdit;
import kd.bos.orm.query.QCP;
import kd.bos.schedule.executor.AbstractTask;
import com.alibaba.druid.util.StringUtils;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.entity.LocaleString;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.DeleteServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.bos.servicehelper.user.UserServiceHelper;
import kd.bos.servicehelper.workflow.MessageCenterServiceHelper;
import kd.bos.workflow.engine.msg.info.MessageInfo;

import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * 后台任务插件
 */
public class autodeletewmorder extends AbstractTask {
    @Override
    public void execute(RequestContext requestContext, Map<String, Object> map) throws KDException {
        // 获取堂食订单的支付信息
        String fields = "billno,up14_time,up14_combofield";
        QFilter[] filters = new QFilter[0];
        DynamicObject[] dys = BusinessDataServiceHelper.load("up14_order1", fields, filters);

        String info = "订单超时未支付已自动取消:\n";



        for (DynamicObject single : dys) {
            // 获取堂食订单编号
            String order = single.getString("billno");
            String seatState = single.getString("up14_combofield");

            // 如果已经是支付或出餐了, 则跳过
            if (StringUtils.equals(seatState, "1")) continue;
            if (StringUtils.equals(seatState, "2")) continue;


            String submitTimeStr = single.getString("up14_time");
            if (submitTimeStr == null || submitTimeStr.isEmpty()) {
                continue; // 跳过空时间的订单
            }

            LocalDateTime now = LocalDateTime.now();


            LocalDateTime past = now.minusMinutes(15);
            String pastTime = past.toString();
            // 直接进行时间比较
            if (compareTimeStrings(submitTimeStr, pastTime)>0) continue;



            String orderNumber = single.getString("billno");
            System.out.println("seatName info" + orderNumber);

            // 添加信息
            info += orderNumber + "\n";

            // 删除超时堂食订单
            DeleteServiceHelper.delete("up14_order1",new QFilter[]{new QFilter("billno", QCP.equals,orderNumber )});
            DeleteServiceHelper.delete("up14_waimai",new QFilter[]{new QFilter("billno", QCP.equals,orderNumber )});


        }
        // 如果当前没有订单超时，则直接返回
        if (info.equals("订单超时未支付已自动取消:\n")) return;


        // 开始发送站内消息
        MessageInfo messageInfo = new MessageInfo();
        LocaleString title = new LocaleString();
        title.setLocaleValue_zh_CN("订单超时已取消");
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
        messageInfo.setTag("订单超时");

        // 发送消息
        MessageCenterServiceHelper.sendMessage(messageInfo);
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