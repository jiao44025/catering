package com.ruoyi.biz.controller;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.biz.mapper.BizAnalysisMapper;

// iText7 相关包
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;

/**
 * 报表导出模块 Controller
 * 满足不可编辑报表的汇报、存档与对外展示场景
 *
 * @author 焦美
 */
@RestController
@RequestMapping("/biz/report")
public class BizReportController extends BaseController
{
    @Autowired
    private BizAnalysisMapper bizAnalysisMapper;
    
    /**
     * 导出综合运营数据 PDF 报表
     */
    @PreAuthorize("@ss.hasPermi('biz:report:export')")
    @PostMapping("/exportPdf") // 改成 PostMapping
    public void exportPdf(HttpServletResponse response,
                          @RequestParam(required = false) String startDate,
                          @RequestParam(required = false) String endDate)
    {
        try {
            // 1. 设置文件下载的 HTTP 响应头
            response.setContentType("application/pdf");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("餐厅综合运营分析报表", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".pdf");
            
            // 2. 从分析引擎获取核心客流数据
            List<Map<String, Object>> flowData = bizAnalysisMapper.selectCustomerFlowPeak(startDate, endDate);
            
            // 3. 初始化 PDF 生成器与文档对象
            OutputStream out = response.getOutputStream();
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            /* * 注意：iText7 默认不支持中文字体。
             * 实际部署时，若出现中文不显示，需解开以下代码，并确保系统存在对应的 TTF 字体库
             * PdfFont chineseFont = PdfFontFactory.createFont("STSong-Light", "UniGB-UTF16-H", PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
             * document.setFont(chineseFont);
             */
            
            // 4. 构建 PDF 内容排版
            Paragraph title = new Paragraph("餐厅综合运营分析报表")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBold()
                    .setFontSize(22);
            document.add(title);
            
            String timeRange = "统计区间: " + (startDate != null ? startDate : "建店至今") + " 至 " + (endDate != null ? endDate : "最新");
            document.add(new Paragraph(timeRange).setTextAlignment(TextAlignment.RIGHT).setMarginBottom(20));
            
            // 5. 插入客流分析表格
            document.add(new Paragraph("一、 客流时段分布概览").setBold().setFontSize(14));
            
            // 定义表格列宽
            float[] columnWidths = {250F, 250F};
            Table table = new Table(columnWidths);
            
            // 表头
            table.addHeaderCell(new Paragraph("营业时段").setBold());
            table.addHeaderCell(new Paragraph("客流总人数").setBold());
            
            // 填充数据库查询出的动态数据
            for (Map<String, Object> map : flowData) {
                table.addCell(map.get("mealPeriod") != null ? map.get("mealPeriod").toString() : "未知时段");
                table.addCell(map.get("totalHeadcount") != null ? map.get("totalHeadcount").toString() : "0");
            }
            document.add(table);
            
            // 6. 安全关闭文档流，向客户端输出文件
            document.close();
            
        } catch (Exception e) {
            logger.error("导出 PDF 报表执行异常", e);
        }
    }
}