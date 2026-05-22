package com.xm.util.img;

import cn.hutool.core.io.IoUtil;
import com.spire.xls.PageSetup;
import com.spire.xls.Workbook;
import com.spire.xls.Worksheet;
import com.xm.advice.exception.exception.CommonException;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.function.Consumer;

@Slf4j
public class ImgUtil {

    public static void excelToImg(byte[] workbookData,Integer sheetIndex, Consumer<ByteArrayOutputStream> consumer){
        if (workbookData==null){
            return;
        }
        if (sheetIndex == null || sheetIndex < 0) {
            throw new IllegalArgumentException("工作表索引不能为负数");
        }
        Workbook workbook = null;
        try (InputStream is = IoUtil.toStream(workbookData)){
            workbook = new Workbook();
            workbook.loadFromStream(is,true);

            int worksheetCount = workbook.getWorksheets().getCount();
            if (sheetIndex >= worksheetCount) {
                throw new IllegalArgumentException(
                        String.format("工作表索引超出范围。总工作表数：%d，请求的索引：%d",
                                worksheetCount, sheetIndex));
            }

            Worksheet sheet = workbook.getWorksheets().get(sheetIndex);
            if (sheet.getLastRow() < sheet.getFirstRow() ||
                    sheet.getLastColumn() < sheet.getFirstColumn()) {
                throw new CommonException("指定的工作表为空，无法转换为图片");
            }

            PageSetup pageSetup = sheet.getPageSetup();
            pageSetup.setLeftMargin(0);
            pageSetup.setRightMargin(0);
            pageSetup.setTopMargin(0);
            pageSetup.setBottomMargin(0);

            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()){
                BufferedImage image = sheet.toImage(sheet.getFirstRow(), sheet.getFirstColumn(), sheet.getLastRow(), sheet.getLastColumn());
                ImageIO.write(image, "PNG", outputStream);
                if (consumer != null) {
                    consumer.accept(outputStream);
                }
            }
        }catch (Exception e){
            throw new CommonException("Excel转换图片流失败"+e.getMessage());
        }finally {
            // 确保资源被释放
            if (workbook != null) {
                try {
                    workbook.dispose();
                } catch (Exception e) {
                    // 记录日志，但不要抛出异常
                    log.error("释放Workbook资源时出错：{}", e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        try (FileInputStream fileInputStream=new FileInputStream("D:\\导出 (48).xlsx")){
            excelToImg(fileInputStream.readAllBytes(),0,byteArrayOutputStream -> {
                try {
                    FileOutputStream fileOutputStream=new FileOutputStream("D:\\output_entire_sheet.png");
                    IoUtil.write(fileOutputStream,true,byteArrayOutputStream.toByteArray());
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
