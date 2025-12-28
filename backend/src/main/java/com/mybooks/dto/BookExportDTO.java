package com.mybooks.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书导出数据传输对象
 * <p>
 * 用于图书数据导出为 Excel 文件
 * 使用 EasyExcel 注解定义导出格式
 * </p>
 *
 * @author mybooks
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ContentRowHeight(20)
@HeadRowHeight(30)
public class BookExportDTO {

    @ExcelProperty("图书ID")
    @ColumnWidth(15)
    private Long id;

    @ExcelProperty("ISBN")
    @ColumnWidth(20)
    private String isbn;

    @ExcelProperty("书名")
    @ColumnWidth(30)
    private String title;

    @ExcelProperty("作者")
    @ColumnWidth(20)
    private String author;

    @ExcelProperty("出版社")
    @ColumnWidth(20)
    private String publisher;

    @ExcelProperty("出版日期")
    @ColumnWidth(15)
    private LocalDate publishDate;

    @ExcelProperty("分类")
    @ColumnWidth(15)
    private String categoryName;

    @ExcelProperty("价格")
    @ColumnWidth(12)
    private BigDecimal price;

    @ExcelProperty("总数量")
    @ColumnWidth(12)
    private Integer totalQuantity;

    @ExcelProperty("可借数量")
    @ColumnWidth(12)
    private Integer availableQuantity;

    @ExcelProperty("状态")
    @ColumnWidth(12)
    private String statusText;
}