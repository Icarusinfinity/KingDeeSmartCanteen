package plugins.CateenAI;

import kd.bos.form.control.IFrame;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 动态表单插件
 */
public class endIframe extends AbstractFormPlugin implements Plugin {


    @Override
    public void afterBindData(EventObject event){

        String url="http://127.0.0.1:5500/dj.html";
        IFrame t=this.getView().getControl("up14_iframeap");
        t.setSrc(url);
    }
}