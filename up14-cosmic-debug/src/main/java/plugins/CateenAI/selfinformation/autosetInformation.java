package plugins.CateenAI.selfinformation;

import kd.bos.base.AbstractBasePlugIn;
import kd.bos.context.RequestContext;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.orm.query.QCP;
import kd.bos.orm.query.QFilter;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.bos.servicehelper.operation.SaveServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 基础资料插件
 */
public class autosetInformation extends AbstractBasePlugIn implements Plugin {

    public void afterCreateNewData(EventObject e){
        RequestContext rc= RequestContext.get();
        String nowUser=rc.getUserName();

        String fields="up14_spicturefield,number,up14_tname,name,up14_ssex,up14_selfid,up14_roomid,up14_sheight,up14_sweight,up14_bmi,up14_saccount,up14_stelephonefield,up14_semail,up14_scode,up14_syamountfield,up14_integerfield,up14_combofield";

        //想要查询的字段名
        QFilter qFilter=new QFilter("up14_tname", QCP.equals,nowUser);                            //过滤器,因为要获取所有所以不过滤

        DynamicObject dys= BusinessDataServiceHelper.loadSingle("up14_student",fields,new QFilter[]{qFilter});
        this.getModel().setValue("up14_spicturefield",dys.get("up14_spicturefield"));
        this.getModel().setValue("number",dys.get("number"));
        this.getModel().setValue("up14_tname",dys.get("up14_tname"));
        this.getModel().setValue("name",dys.get("name"));
        this.getModel().setValue("up14_ssex",dys.get("up14_ssex"));
        this.getModel().setValue("up14_selfid",dys.get("up14_selfid"));
        this.getModel().setValue("up14_roomid",dys.get("up14_roomid"));
        this.getModel().setValue("up14_sheight",dys.get("up14_sheight"));
        this.getModel().setValue("up14_sweight",dys.get("up14_sweight"));
        this.getModel().setValue("up14_bmi",dys.get("up14_bmi"));
        this.getModel().setValue("up14_saccount",dys.get("up14_saccount"));
        this.getModel().setValue("up14_stelephonefield",dys.get("up14_stelephonefield"));
        this.getModel().setValue("up14_semail",dys.get("up14_semail"));
        this.getModel().setValue("up14_scode",dys.get("up14_scode"));
        this.getModel().setValue("up14_syamountfield",dys.get("up14_syamountfield"));
        this.getModel().setValue("up14_integerfield",dys.get("up14_integerfield"));
        this.getModel().setValue("up14_combofield",dys.get("up14_combofield"));
SaveServiceHelper.save(new DynamicObject[]{dys});
    }

}