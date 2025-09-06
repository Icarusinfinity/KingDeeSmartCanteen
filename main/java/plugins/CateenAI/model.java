package plugins.CateenAI;

import kd.bos.form.control.IFrame;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.form.plugin.AbstractMobFormPlugin;
import kd.sdk.plugin.Plugin;

import java.util.EventObject;

/**
 * 动态表单插件
 */
public class model extends AbstractMobFormPlugin implements Plugin {
    @Override
    public void afterCreateNewData(EventObject event) {
        String url="https://www.720yun.com/t/36021qaOmtf?scene_id=1021490";
        IFrame t=this.getView().getControl("up14_iframeap");
        t.setSrc(url);
    }
}