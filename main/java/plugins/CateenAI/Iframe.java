package plugins.CateenAI;

import kd.bos.form.control.IFrame;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 动态表单插件
 */
public class Iframe extends AbstractFormPlugin implements Plugin {
    @Override
   public void afterCreateNewData(EventObject event) {
        String url="http://genshinzhenhaowan.cn/";
        IFrame t=this.getView().getControl("up14_iframeap");
        t.setSrc(url);
    }
}