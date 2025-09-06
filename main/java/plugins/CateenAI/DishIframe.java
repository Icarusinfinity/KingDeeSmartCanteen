package plugins.CateenAI;

import kd.bos.base.AbstractBasePlugIn;
import kd.bos.form.control.IFrame;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 基础资料插件
 */
public class DishIframe extends AbstractBasePlugIn implements Plugin {
    @Override
    public void afterBindData(EventObject event) {

        String url="http://127.0.0.1:5500/test.html";
        IFrame t=this.getView().getControl("up14_iframeap");
        t.setSrc(url);
    }
}