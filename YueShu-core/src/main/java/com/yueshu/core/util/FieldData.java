package com.yueshu.core.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
public class FieldData {
    @ExcelProperty("Fieldname")
    private String fieldname;

    @ExcelProperty("HasValue")
    private String hasvalue;

    @ExcelProperty("FieldTitle")
    private String fieldtitle;


    public static void main(String[] args) throws Exception {
        HashMap<String, String> tableMap = new HashMap<>();
        tableMap.put("tm_receipt", "1088034722912665600");
//        tableMap.put("tm_demandorder", "1127550055360761856");
//        tableMap.put("tm_demandtransport", "1159091002997211136");
//        tableMap.put("tm_demanddetailed", "804355570361438208");


        HashMap<String, String> tableMap2 = new HashMap<>();
        tableMap2.put("tm_receipt", "receipt");
//        tableMap2.put("tm_demandorder", "demandOrder");
//        tableMap2.put("tm_demandtransport", "demandTransport");
//        tableMap2.put("tm_demanddetailed", "demandDetailed");

//        Set<String> strings = tableMap.keySet();
//        List<String> list = Arrays.asList("tm_planrelation", "tm_planorder", "tm_plantransport", "tm_plancarrier", "tm_plandetailed");

        String authorization = "Bearer 92fbf4cba5a74c128d70c6968278cd3c";

        String testUrl = "https://tms.fiberhome.com/napi/custom/testkb";
        HttpHeaders header = new HttpHeaders();
        header.set("Authorization", authorization); // 常见格式：Bearer <token>
        header.setContentType(MediaType.APPLICATION_JSON);
        header.set("User-Agent", "MyApp/1.0");
        String jsonBody = "[\n" +
                "  {\"andOr\":\"and\",\"txtValue\":\"1088034724380672000\",\"field\":\"businessid\",\"operator\":\"eq\"},\n" +
                "  {\"andOr\":\"and\",\"txtValue\":\"%%\",\"brackets\":\"left_1\",\"field\":\"fieldname\",\"operator\":\"like\"},\n" +
                "  {\"andOr\":\"or\",\"txtValue\":\"%%\",\"field\":\"fieldtitle\",\"operator\":\"like\"},\n" +
                "  {\"andOr\":\"or\",\"txtValue\":\"%%\",\"field\":\"createUserName\",\"operator\":\"like\"},\n" +
                "  {\"brackets\":\"right_1\"}\n" +
                "]";
        HttpEntity<String> requestEntity = new HttpEntity<>(jsonBody, header);
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(
                testUrl,
                HttpMethod.POST,
                requestEntity,
                String.class  // 返回类型
        );
//        byte[] bytes = new byte[]

        // 处理响应
        JSONObject root = JSON.parseObject(response.getBody());
        // 2. 获取 data 对象
        JSONObject data = root.getJSONObject("data");

        HashMap<String, List<FieldData>> excelData = new HashMap<>();

        tableMap.keySet().forEach(table -> {


            List<String> fieldList = data.getJSONArray(table).toJavaList(String.class);
            List<String> collect = fieldList.stream().map(i -> {
                return toCamelCase(i).replaceAll(",", "").replaceAll("\"", "").trim();
            }).collect(Collectors.toList());

            RestTemplate modelrRestTemplate = new RestTemplate();
            // 目标 URL
            String url = "https://tms.fiberhome.com/api/newmeta/metafield/search?parentKey=" + tableMap2.get(table) + "&parentModel=MetaModel&order=createDate+desc&size=0&8tRjYKcj=00VZSTalqWqK93Q8_Xz8AIYFdmBDZ_CCwUiFkICx.5nIfa7uFsjpUqWEXknbngvrLFgDwWEEJI0kl06w8HWgE9PnxsI4DyZYG10auSI02peCJZgUim79MGr5_xVQlFQxIlB2uWaY8ds3gUALRVfEoJqzA3r5CSSpj";
            // 1. 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authorization);
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("User-Agent", "MyApp/1.0");
            String businessId = tableMap.get(table); // ← 这里可以是任意值

            // 构建 JSONArray
            JSONArray jsonArray = new JSONArray();

            // 条件1: businessid = ?
            JSONObject cond1 = new JSONObject();
            cond1.put("andOr", "and");
            cond1.put("txtValue", businessId);         // ← 使用变量
            cond1.put("field", "businessid");
            cond1.put("operator", "eq");
            jsonArray.add(cond1);

            // 条件2: fieldname like '%%'
            JSONObject cond2 = new JSONObject();
            cond2.put("andOr", "and");
            cond2.put("txtValue", "%%");
            cond2.put("brackets", "left_1");
            cond2.put("field", "fieldname");
            cond2.put("operator", "like");
            jsonArray.add(cond2);

            // 条件3: fieldtitle like '%%'
            JSONObject cond3 = new JSONObject();
            cond3.put("andOr", "or");
            cond3.put("txtValue", "%%");
            cond3.put("field", "fieldtitle");
            cond3.put("operator", "like");
            jsonArray.add(cond3);

            // 条件4: createUserName like '%%'
            JSONObject cond4 = new JSONObject();
            cond4.put("andOr", "or");
            cond4.put("txtValue", "%%");
            cond4.put("field", "createUserName");
            cond4.put("operator", "like");
            jsonArray.add(cond4);

            // 条件5: 右括号
            JSONObject cond5 = new JSONObject();
            cond5.put("brackets", "right_1");
            jsonArray.add(cond5);

            // 转成 JSON 字符串
            String modelJsonBody = JSON.toJSONString(jsonArray); // true 表示格式化（可选）
            HttpEntity<String> modelRequestEntity = new HttpEntity<>(modelJsonBody, headers);
            ResponseEntity<String> modelresponse = modelrRestTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    modelRequestEntity,
                    String.class  // 返回类型
            );
            JSONObject jsonResponse = JSON.parseObject(modelresponse.getBody());
            List<Map> maps = JSONArray.parseArray(jsonResponse.get("data").toString(), Map.class);

            List<FieldData> filteredList = maps.stream()
                    .filter(m -> m.get("blockflag").toString().equals("false"))
                    .map(map -> {
                        Map<String, Object> filteredMap = new HashMap<>();
                        // 显式只放入需要的字段
                        if (map.get("fieldtitle").toString().contains("zh")) {
                            JSONObject fieldname = JSONObject.parseObject(map.get("fieldtitle").toString());
                            filteredMap.put("fieldtitle", fieldname.get("zh").toString());
                        } else {
                            filteredMap.put("fieldtitle", map.get("fieldtitle").toString());

                        }
                        filteredMap.put("fieldname", map.get("fieldname").toString());
                        filteredMap.put("hasvalue", collect.contains(map.get("fieldname").toString()) ? "有值" : "没值");
                        FieldData fieldData = new FieldData(filteredMap.get("fieldname").toString(), filteredMap.get("hasvalue").toString(), filteredMap.get("fieldtitle").toString());
                        return fieldData;
                    })
                    .collect(Collectors.toList());
            excelData.put(table, filteredList);
        });
        String fileName = "/Users/yuetao/Desktop/dynamic_sheets_output1111a.xlsx";

        try (var writer = EasyExcel.write(fileName, FieldData.class)
                .registerWriteHandler(new RedRowStyleHandler())
                .build()) {

            // 遍历 map，每个 entry 写一个 sheet
            for (var entry : excelData.entrySet()) {
                String sheetName = entry.getKey();
                List<FieldData> sheetData = entry.getValue();
                writer.write(sheetData, EasyExcel.writerSheet(sheetName).build());
            }

        }
    }

    public static String toCamelCase(String underlineName) {
        if (underlineName == null || underlineName.isEmpty()) {
            return underlineName;
        }

        String[] parts = underlineName.split("_");
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
            if (i == 0) {
                sb.append(parts[i].toLowerCase()); // 第一个单词全小写
            } else {
                sb.append(capitalize(parts[i]));  // 其他单词首字母大写
            }
        }
        return sb.toString();
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}
