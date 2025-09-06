package plugins.CateenAI.ai;

import kd.bos.form.gpt.IGPTAction;
import kd.bos.form.plugin.AbstractFormPlugin;
import kd.sdk.plugin.Plugin;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态表单插件
 */
public class personEcharts implements IGPTAction {
    @Override
    public Map<String, String> invokeAction(String action, Map<String, String> params) {
        Map<String , String> result = new HashMap<>();
        if ("GET_QING_HTML".equalsIgnoreCase(action)) {
            String htmlString = params.get("htmlResult");
            //以防万一，在代码中我们再次截取一下字符串中的HTML片段
            int indexBegin = htmlString.indexOf("<!DOCTYPE html>");
            int indexEnd = htmlString.indexOf("</html>");
            if (indexBegin != -1 && indexEnd != -1) {
                try {
                    htmlString = htmlString.substring(indexBegin,indexEnd+7);
                } catch (StringIndexOutOfBoundsException exception) {
                    htmlString = htmlString.substring(indexBegin);
                }
            }

            htmlString="<!DOCTYPE html>\n" +
                    "<html lang=\"zh-CN\">\n" +
                    "<head>\n" +
                    "  <meta charset=\"UTF-8\" />\n" +
                    "  <meta name=\"viewport\" content=\"width=device-width,initial-scale=1\" />\n" +
                    "  <title>食堂人流量趋势对比 - 双折线图（紧凑版）</title>\n" +
                    "  <script src=\"https://cdn.jsdelivr.net/npm/echarts@5/dist/echarts.min.js\"></script>\n" +
                    "  <style>\n" +
                    "    body { margin:0; background:#fff; color:#111; font-family:\"Segoe UI\", Roboto, \"PingFang SC\",\"Microsoft YaHei\", Arial; }\n" +
                    "    /* 缩小比例：高度更小，适合在面板中嵌入展示 */\n" +
                    "    #chart { width:100%; height:46vh; min-height:340px; }\n" +
                    "  </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "  <div id=\"chart\"></div>\n" +
                    "\n" +
                    "  <script>\n" +
                    "    // 数据\n" +
                    "    const rows = [\n" +
                    "      {\"fluctuated_traffic\":1115,\"base_traffic\":1056,\"time_slot\":\"7:00-8:00\"},\n" +
                    "      {\"fluctuated_traffic\":1311,\"base_traffic\":1273,\"time_slot\":\"8:00-9:00\"},\n" +
                    "      {\"fluctuated_traffic\":710,\"base_traffic\":650,\"time_slot\":\"9:00-10:00\"},\n" +
                    "      {\"fluctuated_traffic\":320,\"base_traffic\":292,\"time_slot\":\"10:00-11:00\"},\n" +
                    "      {\"fluctuated_traffic\":872,\"base_traffic\":849,\"time_slot\":\"11:00-12:00\"},\n" +
                    "      {\"fluctuated_traffic\":2381,\"base_traffic\":2634,\"time_slot\":\"12:00-13:00\"},\n" +
                    "      {\"fluctuated_traffic\":1781,\"base_traffic\":1930,\"time_slot\":\"13:00-14:00\"},\n" +
                    "      {\"fluctuated_traffic\":482,\"base_traffic\":475,\"time_slot\":\"14:00-15:00\"},\n" +
                    "      {\"fluctuated_traffic\":240,\"base_traffic\":247,\"time_slot\":\"15:00-16:00\"},\n" +
                    "      {\"fluctuated_traffic\":445,\"base_traffic\":455,\"time_slot\":\"16:00-17:00\"},\n" +
                    "      {\"fluctuated_traffic\":1217,\"base_traffic\":1340,\"time_slot\":\"17:00-18:00\"},\n" +
                    "      {\"fluctuated_traffic\":1825,\"base_traffic\":1885,\"time_slot\":\"18:00-19:00\"},\n" +
                    "      {\"fluctuated_traffic\":866,\"base_traffic\":889,\"time_slot\":\"19:00-20:00\"},\n" +
                    "      {\"fluctuated_traffic\":229,\"base_traffic\":220,\"time_slot\":\"20:00-21:00\"}\n" +
                    "    ];\n" +
                    "\n" +
                    "    const hours = rows.map(r => r.time_slot);\n" +
                    "    const actual = rows.map(r => r.fluctuated_traffic);\n" +
                    "    const baseline = rows.map(r => r.base_traffic);\n" +
                    "\n" +
                    "    const maxVal = Math.max(...actual, ...baseline);\n" +
                    "    const yMax = Math.ceil(maxVal / 500) * 500; // 取500的整倍数\n" +
                    "    const fmt = n => Number(n).toLocaleString('en-US');\n" +
                    "\n" +
                    "    const chart = echarts.init(document.getElementById('chart'));\n" +
                    "    chart.setOption({\n" +
                    "      backgroundColor: '#fff',\n" +
                    "      title: {\n" +
                    "        text: '食堂人流量趋势对比',\n" +
                    "        left: 'center',\n" +
                    "        top: 8,\n" +
                    "        textStyle: { fontSize: 18, fontWeight: 700, color: '#111' }\n" +
                    "      },\n" +
                    "      color: ['#3B82F6', '#22C55E'],\n" +
                    "      grid: { left: 56, right: 20, top: 48, bottom: 28, containLabel: true },\n" +
                    "      legend: {\n" +
                    "        top: 8, right: 16,\n" +
                    "        textStyle: { color:'#334155', fontSize: 12 },\n" +
                    "        data: ['实际人流量','基准人流量']\n" +
                    "      },\n" +
                    "      tooltip: {\n" +
                    "        trigger: 'axis',\n" +
                    "        axisPointer: {\n" +
                    "          type: 'cross',\n" +
                    "          label: { backgroundColor: '#64748b', fontSize: 12 },\n" +
                    "          lineStyle: { color: '#cbd5e1', type: 'dashed' }\n" +
                    "        },\n" +
                    "        backgroundColor: '#fff',\n" +
                    "        borderColor: '#e5e7eb',\n" +
                    "        textStyle: { color: '#111', fontSize: 12 },\n" +
                    "        padding: [8,10],\n" +
                    "        formatter: (params) => {\n" +
                    "          const [a, b] = params;\n" +
                    "          return `${a.axisValue}<br/>\n" +
                    "          ${a.marker}${a.seriesName}：<b>${fmt(a.value)}</b><br/>\n" +
                    "          ${b.marker}${b.seriesName}：<b>${fmt(b.value)}</b>`;\n" +
                    "        }\n" +
                    "      },\n" +
                    "      xAxis: {\n" +
                    "        type: 'category',\n" +
                    "        boundaryGap: true,\n" +
                    "        data: hours,\n" +
                    "        axisLine: { lineStyle: { color: '#94a3b8' } },\n" +
                    "        axisTick: { show: false },\n" +
                    "        axisLabel: { color: '#334155', fontSize: 12 }\n" +
                    "      },\n" +
                    "      yAxis: {\n" +
                    "        type: 'value',\n" +
                    "        name: '人流量',\n" +
                    "        min: 0, max: yMax, interval: 500,\n" +
                    "        axisLine: { show: false },\n" +
                    "        axisTick: { show: false },\n" +
                    "        splitLine: { lineStyle: { color: '#e5e7eb' } },\n" +
                    "        axisLabel: { color: '#334155', fontSize: 12, formatter: v => fmt(v) }\n" +
                    "      },\n" +
                    "      series: [\n" +
                    "        {\n" +
                    "          name: '实际人流量',\n" +
                    "          type: 'line',\n" +
                    "          data: actual,\n" +
                    "          smooth: true,\n" +
                    "          symbol: 'circle',\n" +
                    "          symbolSize: 6,\n" +
                    "          lineStyle: { width: 2, color: '#3B82F6' },\n" +
                    "          itemStyle: { color: '#3B82F6', borderColor: '#fff', borderWidth: 2 },\n" +
                    "          z: 3\n" +
                    "        },\n" +
                    "        {\n" +
                    "          name: '基准人流量',\n" +
                    "          type: 'line',\n" +
                    "          data: baseline,\n" +
                    "          smooth: true,\n" +
                    "          symbol: 'circle',\n" +
                    "          symbolSize: 6,\n" +
                    "          lineStyle: { width: 2, color: '#22C55E' },\n" +
                    "          itemStyle: { color: '#22C55E', borderColor: '#fff', borderWidth: 2 },\n" +
                    "          z: 2\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    });\n" +
                    "\n" +
                    "    window.addEventListener('resize', () => chart.resize());\n" +
                    "  </script>\n" +
                    "</body>\n" +
                    "</html>";

            //获取当前时间，我们可以在isv文件夹中根据时间来对相应的文件夹创建HTML文件
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
            String directoryName = simpleDateFormat.format(new Date());
            //获取一个10位的随机文件名称
            StringBuffer sb = new StringBuffer();
            for (int i = 1 ; i<=10; i++) {
                int ascii = 48+(int)(Math.random()*9);
                char c = (char) ascii;
                sb.append(c);
            }
            File directoryGetQing = new File(System.getProperty("JETTY_WEBRES_PATH")+"/isv/gptQing",directoryName);
            //如果文件夹不存在就创建文件夹
            if (!directoryGetQing.exists()) {
                directoryGetQing.mkdirs();
            }

            File targetFile = new File(System.getProperty("JETTY_WEBRES_PATH")+"/isv/gptQing/"+directoryName,sb+".html");
            if (!targetFile.exists()) {
                try {
                    targetFile.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            //写入文件
            byte[] bytes =htmlString.getBytes();
            try {
                FileOutputStream fos=new FileOutputStream(targetFile);
                fos.write(bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
            //返回URL，其中gaiIframeSize={"height":380,"width":1000} 用于调整展示窗口宽高
            result.put("resultHtmlUrl" , System.getProperty("domain.contextUrl")+"/isv/gptQing/"+directoryName+"/"+sb+".html?"+"gaiIframeSize={\"height\":380,\"width\":1000}");
            result.put("htmlNewString", htmlString);
        }
        return result;
    }

}