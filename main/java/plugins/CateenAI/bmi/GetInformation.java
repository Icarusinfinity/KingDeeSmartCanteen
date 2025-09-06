package plugins.CateenAI.bmi;

import kd.bos.cache.CacheFactory;
import kd.bos.cache.DistributeSessionlessCache;
import kd.bos.dataentity.entity.DynamicObject;
import kd.bos.dataentity.utils.StringUtils;
import kd.bos.entity.ValueMapItem;
import kd.bos.entity.property.ComboProp;
import kd.bos.form.control.Button;
import kd.bos.form.field.CheckboxGroupEdit;
import kd.bos.form.field.ComboItem;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.bos.servicehelper.BusinessDataServiceHelper;
import kd.sdk.plugin.Plugin;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 动态表单插件
 */
public class GetInformation extends AbstractFormPlugin implements Plugin {

public void afterCreateNewData(EventObject e) {
        // 获取缓存
        DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");
        // 初始化页码
        cache.put("pageId", "1");
        // 总页数
    }


    public void afterLoadData(EventObject e) {
    }

    @Override
    public void registerListener(EventObject e) {
        super.registerListener(e);
        // 添加按钮监听
        Button button1 = this.getView().getControl("up14_submit");//提交
        Button button2 = this.getView().getControl("btnprev");//上一步
        Button button3 = this.getView().getControl("btnnext");//下一步
        // 监听
        button1.addClickListener(this);
        button2.addClickListener(this);
        button3.addClickListener(this);

    }

    /**
     * 获取多选字段的选项映射
     * @param formId 表单标识
     * @param fieldKey 字段标识
     * @return 值到标题的映射
     */
    public static Map<String, String> getCheckboxOptionsMap(String formId, String fieldKey) {
        DynamicObject metaObj = BusinessDataServiceHelper.newDynamicObject(formId);
        ComboProp prop = (ComboProp) metaObj.getDataEntityType().getProperties().get(fieldKey);

        Map<String, String> optionsMap = new HashMap<>();
        for (ValueMapItem item : prop.getComboItems()) {
            optionsMap.put(item.getValue(), String.valueOf(item.getName()));
        }
        return optionsMap;
    }





    @Override
    public void click(EventObject evt) {
        super.click(evt);
        Object source = evt.getSource();
        String pageId = this.getView().getMainView().getPageId();

        // 获取缓存
        DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");

        if (source instanceof Button) {
            Button button = (Button) source;
            String key = button.getKey();

            //提交
            if (StringUtils.equals("up14_submit", key)) {

                   String favour=cache.get("List1");
                   String maindish=cache.get("List2");
                   String meat=cache.get("List3");
                   String cookway=cache.get("List4");
                   String vegetable=cache.get("List5");
                   String cookie=cache.get("List6");
                   String canteen=cache.get("List7");

                   String allstuffs=favour+","+maindish+","+meat+","+cookway+","+vegetable+","+cookie+","+canteen;
                   this.getView().showSuccessNotification(allstuffs);
            }

            //下一页
            if (StringUtils.equals("btnnext", key)) {
                String pg = cache.get("pageId");

                if(pg.equalsIgnoreCase("1")){
                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield1");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield1");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List1",selectedTitles.toString());
                }
                if (pg.equalsIgnoreCase("2")){
                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield2");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield2");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List2",selectedTitles.toString());
                }
                if (pg.equalsIgnoreCase("3")){
                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield3");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield3");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List3",selectedTitles.toString());
                }else if (pg.equalsIgnoreCase("4")){
                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield4");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield4");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List4",selectedTitles.toString());
                }else if (pg.equalsIgnoreCase("5")){

                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield5");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield5");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List5",selectedTitles.toString());
                }else if (pg.equalsIgnoreCase("6")){


                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield6");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield6");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List6",selectedTitles.toString());
                }else if (pg.equalsIgnoreCase("7")){


                    Map<String, String> optionsMap = getCheckboxOptionsMap("up14_xuanxiang", "up14_checkboxgroupfield7");
                    String selectedValues = (String) this.getModel().getValue("up14_checkboxgroupfield7");
                    List<String> selectedTitles = Arrays.stream(selectedValues.split(","))
                            .filter(optionsMap::containsKey)
                            .map(optionsMap::get)
                            .collect(Collectors.toList());
                    cache.put("List7",selectedTitles.toString());
                }






                int pgInt = Integer.parseInt(pg) + 1;
                String nxtPg = String.valueOf(pgInt);
                if (StringUtils.equals(nxtPg, "8")) {
                    //this.getView().showErrorNotification("已经是最后一页了");
                    return;
                }
                cache.put("pageId", nxtPg);
                //上一页
            } else if (StringUtils.equals("btnprev", key)) {
                String pg = cache.get("pageId");
                int pgInt = Integer.parseInt(pg) - 1;
                if (pgInt < 1) {
                  //  this.getView().showErrorNotification("已经是第一页了");
                    return;
                }
                cache.put("pageId", String.valueOf(pgInt));
            }



        }

    }

}