package com.syonai.common.utils;

import cn.idev.excel.EasyExcel;
import cn.idev.excel.ExcelWriter;
import cn.idev.excel.write.metadata.WriteSheet;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Excel处理工具类
 *
 * @author syoNai
 * @since 2024-01-01
 */
public class ExcelUtils {
    /**
     * 导出Excel
     *
     * @param response  响应对象
     * @param fileName  文件名
     * @param sheetName 工作表名称
     * @param data      数据列表
     * @param headers   表头
     * @param columns   列名
     */
    public static void exportExcel(HttpServletResponse response, String fileName, String sheetName,
                                   List<Map<String, Object>> data, List<String> headers, List<String> columns) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");

            // 创建工作簿并写入数据
            try (OutputStream outputStream = response.getOutputStream()) {
                // 转换数据格式
                List<List<Object>> excelData = new ArrayList<>();
                
                // 添加表头
                List<Object> headerRow = new ArrayList<>(headers);
                excelData.add(headerRow);
                
                // 添加数据行
                for (Map<String, Object> row : data) {
                    List<Object> dataRow = new ArrayList<>();
                    for (String column : columns) {
                        dataRow.add(row.get(column));
                    }
                    excelData.add(dataRow);
                }
                
                // 写入Excel
                EasyExcel.write(outputStream)
                        .sheet(sheetName)
                        .doWrite(excelData);
            }
        } catch (IOException e) {
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    /**
     * 导入Excel
     *
     * @param file     Excel文件
     * @param headers  表头列表
     * @param consumer 数据处理函数
     * @param <T>      数据类型
     * @return 数据列表
     */
    public static <T> List<T> importExcel(MultipartFile file, List<String> headers, Consumer<List<String>> consumer) {
        try {
            // 读取Excel数据
            EasyExcel.read(file.getInputStream(), new cn.idev.excel.event.AnalysisEventListener<Map<Integer, String>>() {
                @Override
                public void invoke(Map<Integer, String> data, cn.idev.excel.context.AnalysisContext context) {
                    // 转换数据格式
                    List<String> rowData = new ArrayList<>();
                    for (int i = 0; i < headers.size(); i++) {
                        rowData.add(data.getOrDefault(i, ""));
                    }
                    consumer.accept(rowData);
                }

                @Override
                public void doAfterAllAnalysed(cn.idev.excel.context.AnalysisContext context) {
                    // 读取完成后的处理
                }
            }).sheet().doRead();

            return null;
        } catch (IOException e) {
            throw new RuntimeException("导入Excel失败", e);
        }
    }

    /**
     * 下载导入模板
     *
     * @param response  响应对象
     * @param fileName  文件名
     * @param sheetName 工作表名称
     * @param headers   表头
     */
    public static void downloadTemplate(HttpServletResponse response, String fileName, String sheetName, List<String> headers) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");

            // 创建工作簿并写入表头
            try (OutputStream outputStream = response.getOutputStream()) {
                // 转换表头格式
                List<List<Object>> headerData = new ArrayList<>();
                List<Object> headerRow = new ArrayList<>(headers);
                headerData.add(headerRow);
                
                // 写入Excel
                EasyExcel.write(outputStream)
                        .sheet(sheetName)
                        .doWrite(headerData);
            }
        } catch (IOException e) {
            throw new RuntimeException("下载模板失败", e);
        }
    }
}