package plugins.CateenAI.zixunIframe;

import kd.bos.form.control.IFrame;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 动态表单插件
 */
public class zhaoping extends AbstractFormPlugin implements Plugin {

    @Override
    public void afterBindData(EventObject e){
        String url="http://127.0.0.1:5500/middle.html";
        IFrame t=this.getView().getControl("up14_iframeap");
        t.setSrc(url);
    }

}