package plugins.CateenAI.hallui;



import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import kd.bos.cache.CacheFactory;
import kd.bos.cache.DistributeSessionlessCache;
import kd.bos.form.gpt.IGPTAction;

import java.util.HashMap;
import java.util.Map;

public class SearchPluginMid7 implements IGPTAction {
      @Override
      public Map<String, String> invokeAction(String action, Map<String, String> params) {
          Map<String, String> result = new HashMap<>();
          if ("GET_JSON_STRING".equalsIgnoreCase(action)) {
              // 将无效字符进行处理
              String jsonResult = params.get("needResult").replaceAll("\\s*|\r|\n|\t", "");
  
              JSONObject resultJsonObject = JSON.parseObject(jsonResult);
              // 创立一个String 变长数组 bookNames
              //List<String> bookNames = new ArrayList<>();
              // 遍历resultJsonObject的TaskList数组
              String cnt_str = resultJsonObject.get("cnt").toString();
              int cnt = Integer.parseInt(cnt_str);
              DistributeSessionlessCache cache = CacheFactory.getCommonCacheFactory().getDistributeSessionlessCache("customRegion");// 创建缓存对象
  
              for (int i = 1; i <= cnt; ++i) {
                  cache.put("dishSearch" + i, resultJsonObject.getString("dish" + i));
              }
  
              cache.put("dishSearchCnt", "" + cnt);// 添加缓存
  
              String property = System.getProperty("domain.contextUrl");// 获取域名
              String url = property + "/index.html?formId=up14_dishjia";// 返回url
              result.put("formUrl", url);// 返回formUrl
              result.put("cnt", cnt + "");// 返回cnt
              result.put("anatext", params.get("request").replaceAll("\\s*|\r|\n|\t", "") + params.get("needResult").replaceAll("\\s*|\r|\n|\t", ""));// 将参数request和needResult进行拼接
              cache.put("openFlag", "true");// 添加缓存
          }
          return result;
      }
  }