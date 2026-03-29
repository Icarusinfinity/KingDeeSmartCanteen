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
public class dishEcharts implements IGPTAction {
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
                    "  <title>麻辣香锅数据大屏（紧凑等比缩小版）</title>\n" +
                    "  <script src=\"https://cdn.jsdelivr.net/npm/echarts@5/dist/echarts.min.js\"></script>\n" +
                    "  <style>\n" +
                    "    body { margin: 0; background:#fff; color:#1f2937; font-family:\"Segoe UI\", Roboto, \"PingFang SC\",\"Microsoft YaHei\", Arial; }\n" +
                    "    /* 等比例缩小：整体间距、标题字号、图高均缩小 */\n" +
                    "    .wrap { display:flex; gap:20px; padding:16px; box-sizing:border-box; min-height:100vh; }\n" +
                    "    .card { flex:1; background:#fff; border:none; border-radius:12px; padding:6px 6px 0; box-shadow:none; }\n" +
                    "    .title { font-size:16px; font-weight:700; margin:6px 0 0 6px; color:#111827; letter-spacing:.5px; }\n" +
                    "    .chart { width:100%; height:44vh; min-height:320px; }\n" +
                    "  </style>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "  <div class=\"wrap\">\n" +
                    "    <section class=\"card\">\n" +
                    "      <h3 class=\"title\">麻辣香锅月度销售额</h3>\n" +
                    "      <div id=\"barChart\" class=\"chart\"></div>\n" +
                    "    </section>\n" +
                    "    <section class=\"card\">\n" +
                    "      <h3 class=\"title\">麻辣香锅食材占比</h3>\n" +
                    "      <div id=\"pieChart\" class=\"chart\"></div>\n" +
                    "    </section>\n" +
                    "  </div>\n" +
                    "\n" +
                    "  <script>\n" +
                    "    const barChart = echarts.init(document.getElementById('barChart'));\n" +
                    "    const pieChart = echarts.init(document.getElementById('pieChart'));\n" +
                    "\n" +
                    "    // 数据（0-300，无 k）\n" +
                    "    const months = ['1月','2月','3月','4月','5月','6月'];\n" +
                    "    const salesBar  = [100, 140, 185, 210, 235, 270];\n" +
                    "    const salesLine = [95, 150, 175, 205, 235, 290];\n" +
                    "\n" +
                    "    const ingredients = [\n" +
                    "      { name: '肉类', value: 28 },\n" +
                    "      { name: '海鲜', value: 18 },\n" +
                    "      { name: '豆制品', value: 15 },\n" +
                    "      { name: '蔬菜', value: 22 },\n" +
                    "      { name: '菌类', value: 10 },\n" +
                    "      { name: '其他', value: 7  },\n" +
                    "    ];\n" +
                    "    const total = ingredients.reduce((s,i)=>s+i.value,0);\n" +
                    "\n" +
                    "    const colors = ['#5B8FF9','#61DDAA','#FAC858','#F7766E','#73C0DE','#9A60B4'];\n" +
                    "    const barGradient = (c1, c2) => new echarts.graphic.LinearGradient(0,0,0,1,[\n" +
                    "      { offset:0, color:c1 }, { offset:1, color:c2 }\n" +
                    "    ]);\n" +
                    "\n" +
                    "    // 柱状图 + 折线图（紧凑）\n" +
                    "    barChart.setOption({\n" +
                    "      backgroundColor: '#fff',\n" +
                    "      color: ['#5B8FF9', '#ef4444'],\n" +
                    "      grid: { left: 56, right: 20, bottom: 32, top: 52 },\n" +
                    "      legend: {\n" +
                    "        top: 10, left: 6,\n" +
                    "        textStyle: { color:'#334155', fontSize: 12 },\n" +
                    "        itemWidth: 16, itemHeight: 10,\n" +
                    "        data: ['销售额（柱）','销售趋势（线）']\n" +
                    "      },\n" +
                    "      xAxis: {\n" +
                    "        type: 'category',\n" +
                    "        data: months,\n" +
                    "        axisLine: { lineStyle:{ color:'#94a3b8' } },\n" +
                    "        axisTick: { show:false },\n" +
                    "        axisLabel: { color:'#334155', fontSize: 12 }\n" +
                    "      },\n" +
                    "      yAxis: {\n" +
                    "        type: 'value',\n" +
                    "        name: '销售额',\n" +
                    "        nameTextStyle: { color:'#475569', fontSize: 12 },\n" +
                    "        min: 0, max: 300, interval: 50,\n" +
                    "        axisLine: { show:false }, axisTick: { show:false },\n" +
                    "        splitLine: { lineStyle:{ color:'#e5e7eb' } },\n" +
                    "        axisLabel: { color:'#334155', fontSize: 12 }\n" +
                    "      },\n" +
                    "      tooltip: {\n" +
                    "        trigger: 'axis',\n" +
                    "        axisPointer: { type: 'cross', crossStyle: { color:'#94a3b8' } },\n" +
                    "        backgroundColor:'#ffffff', borderColor:'#e5e7eb',\n" +
                    "        textStyle:{ color:'#111827', fontSize: 12 },\n" +
                    "        padding: [8,10],\n" +
                    "        formatter: (params) => {\n" +
                    "          const lines = params.map(p => `${p.marker}${p.seriesName}：<b>${p.data}</b>`);\n" +
                    "          return `${params[0].axisValue}<br/>${lines.join('<br/>')}`;\n" +
                    "        }\n" +
                    "      },\n" +
                    "      series: [\n" +
                    "        {\n" +
                    "          name: '销售额（柱）',\n" +
                    "          type: 'bar',\n" +
                    "          data: salesBar,\n" +
                    "          barWidth: 22,\n" +
                    "          itemStyle: {\n" +
                    "            borderRadius: [8,8,0,0],\n" +
                    "            color: (p) => {\n" +
                    "              const base = colors[p.dataIndex % colors.length];\n" +
                    "              return barGradient(echarts.color.lift(base, 0.05), echarts.color.lift(base, -0.25));\n" +
                    "            }\n" +
                    "          },\n" +
                    "          label: { show:true, position:'top', color:'#1f2937', fontSize: 12 },\n" +
                    "          z: 2\n" +
                    "        },\n" +
                    "        {\n" +
                    "          name: '销售趋势（线）',\n" +
                    "          type: 'line',\n" +
                    "          data: salesLine,\n" +
                    "          smooth: true,\n" +
                    "          symbol: 'circle',\n" +
                    "          symbolSize: 6,\n" +
                    "          lineStyle: { width: 2, color: '#3b82f6' },\n" +
                    "          itemStyle: { color: '#3b82f6' },\n" +
                    "          areaStyle: {\n" +
                    "            color: new echarts.graphic.LinearGradient(0,0,0,1,[\n" +
                    "              { offset: 0, color: 'rgba(59,130,246,0.18)' },\n" +
                    "              { offset: 1, color: 'rgba(59,130,246,0.00)' }\n" +
                    "            ])\n" +
                    "          },\n" +
                    "          z: 3\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    });\n" +
                    "\n" +
                    "    // 环状饼图（紧凑）\n" +
                    "    pieChart.setOption({\n" +
                    "      color: colors,\n" +
                    "      backgroundColor: '#fff',\n" +
                    "      legend: {\n" +
                    "        type:'scroll', orient:'vertical', right: 8, top: 'center',\n" +
                    "        textStyle:{ color:'#334155', fontSize: 12 },\n" +
                    "        itemWidth: 12, itemHeight: 10\n" +
                    "      },\n" +
                    "      tooltip: {\n" +
                    "        trigger: 'item',\n" +
                    "        backgroundColor:'#ffffff',\n" +
                    "        borderColor:'#e5e7eb',\n" +
                    "        textStyle:{ color:'#111827', fontSize: 12 },\n" +
                    "        padding: [8,10],\n" +
                    "        formatter: p => `${p.marker}${p.name}：<b>${p.value}</b>（${p.percent}%）`\n" +
                    "      },\n" +
                    "      series: [\n" +
                    "        {\n" +
                    "          name:'食材占比',\n" +
                    "          type:'pie',\n" +
                    "          radius:['44%','64%'],\n" +
                    "          center:['40%','52%'],\n" +
                    "          avoidLabelOverlap: true,\n" +
                    "          itemStyle: {\n" +
                    "            borderRadius: 6,\n" +
                    "            borderColor: '#fff',\n" +
                    "            borderWidth: 2\n" +
                    "          },\n" +
                    "          label: {\n" +
                    "            color:'#111827', fontSize: 12,\n" +
                    "            formatter: '{b|{b}}\\n{c}（{d}%）',\n" +
                    "            rich:{ b:{ fontWeight:700, color:'#111827', fontSize: 12 } }\n" +
                    "          },\n" +
                    "          labelLine: { length:10, length2:8 },\n" +
                    "          data: ingredients\n" +
                    "        },\n" +
                    "        {\n" +
                    "          type:'pie',\n" +
                    "          radius:['0%','40%'],\n" +
                    "          center:['40%','52%'],\n" +
                    "          label: {\n" +
                    "            position:'center',\n" +
                    "            formatter: () => `总计\\n{v|${total}}`,\n" +
                    "            rich:{ v:{ fontSize:20, fontWeight:800, lineHeight:24, color:'#111827' } },\n" +
                    "            color:'#334155'\n" +
                    "          },\n" +
                    "          data:[{ value: total, name:'合计', itemStyle:{ color:'transparent' }, labelLine:{ show:false }, tooltip:{ show:false } }]\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    });\n" +
                    "\n" +
                    "    window.addEventListener('resize', () => {\n" +
                    "      barChart.resize();\n" +
                    "      pieChart.resize();\n" +
                    "    });\n" +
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