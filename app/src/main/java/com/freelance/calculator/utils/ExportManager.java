package com.freelance.calculator.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import com.freelance.calculator.model.Calculation;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ExportManager {

    private final Context context;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public ExportManager(Context context) {
        this.context = context;
    }

    public interface ExportCallback {
        void onSuccess(String filePath);
        void onError(String error);
    }

    /**
     * Экспорт в CSV (открывается в Excel)
     */
    public void exportToCSV(List<Calculation> calculations, ExportCallback callback) {
        try {
            File exportDir = new File(context.getExternalFilesDir(null), "exports");
            if (!exportDir.exists()) {
                exportDir.mkdirs();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new java.util.Date());
            File file = new File(exportDir, "calculations_" + timestamp + ".csv");

            FileOutputStream fos = new FileOutputStream(file);
            OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);

            // Заголовки
            writer.append("Дата;Сумма заказа;Налог;Площадка;Часы;Ставка;Чистая прибыль;Реальная прибыль;Рентабельность\n");

            // Данные
            for (Calculation calc : calculations) {
                writer.append(dateFormat.format(calc.getCalculationDate())).append(";");
                writer.append(String.valueOf(calc.getOrderAmount())).append(";");
                writer.append(calc.getTaxSystem()).append(";");
                writer.append(calc.getPlatform()).append(";");
                writer.append(String.valueOf(calc.getHoursSpent())).append(";");
                writer.append(String.valueOf(calc.getHourlyRate())).append(";");
                writer.append(String.valueOf(calc.getNetProfit())).append(";");
                writer.append(String.valueOf(calc.getRealProfit())).append(";");
                writer.append(String.format(Locale.US, "%.2f%%", calc.getProfitability())).append("\n");
            }

            writer.flush();
            writer.close();
            fos.close();

            callback.onSuccess(file.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            callback.onError("Ошибка экспорта: " + e.getMessage());
        }
    }

    /**
     * Экспорт в PDF
     */
    public void exportToPDF(List<Calculation> calculations, ExportCallback callback) {
        try {
            android.util.Log.d("ExportManager", "Начало экспорта PDF");

            File exportDir = new File(context.getExternalFilesDir(null), "exports");
            if (!exportDir.exists()) {
                boolean created = exportDir.mkdirs();
                android.util.Log.d("ExportManager", "Папка создана: " + created);
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new java.util.Date());
            File file = new File(exportDir, "calculations_" + timestamp + ".pdf");

            android.util.Log.d("ExportManager", "Путь к файлу: " + file.getAbsolutePath());

            // Создаем PDF документ
            com.itextpdf.text.Document document = new com.itextpdf.text.Document();
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            // Заголовок
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 18, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("История расчетов", titleFont);
            title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(title);
            document.add(new com.itextpdf.text.Paragraph(" "));

            // Дата генерации
            com.itextpdf.text.Font dateFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 10);
            String date = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(new java.util.Date());
            document.add(new com.itextpdf.text.Paragraph("Сгенерировано: " + date, dateFont));
            document.add(new com.itextpdf.text.Paragraph(" "));

            // Таблица
            com.itextpdf.text.pdf.PdfPTable table = new com.itextpdf.text.pdf.PdfPTable(5); // Уменьшим количество колонок для простоты
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Заголовки таблицы
            String[] headers = {"Дата", "Сумма", "Налог", "Площадка", "Прибыль"};
            com.itextpdf.text.Font headerFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.BOLD);

            for (String header : headers) {
                com.itextpdf.text.pdf.PdfPCell cell = new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(header, headerFont));
                cell.setBackgroundColor(com.itextpdf.text.BaseColor.LIGHT_GRAY);
                cell.setPadding(5);
                table.addCell(cell);
            }

            // Данные
            com.itextpdf.text.Font dataFont = new com.itextpdf.text.Font(
                    com.itextpdf.text.Font.FontFamily.HELVETICA, 9);

            for (Calculation calc : calculations) {
                table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(dateFormat.format(calc.getCalculationDate()), dataFont)));
                table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(String.format(Locale.US, "%.2f", calc.getOrderAmount()), dataFont)));
                table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(calc.getTaxSystem(), dataFont)));
                table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(calc.getPlatform(), dataFont)));
                table.addCell(new com.itextpdf.text.pdf.PdfPCell(new com.itextpdf.text.Phrase(String.format(Locale.US, "%.2f", calc.getNetProfit()), dataFont)));
            }

            document.add(table);
            document.close();

            android.util.Log.d("ExportManager", "PDF успешно создан: " + file.getAbsolutePath());
            callback.onSuccess(file.getAbsolutePath());

        } catch (Exception e) {
            android.util.Log.e("ExportManager", "Ошибка PDF: " + e.getMessage(), e);
            callback.onError("Ошибка экспорта PDF: " + e.getMessage());
        }
    }

    /**
     * Поделиться файлом
     */
    public void shareFile(String filePath) {
        try {
            File file = new File(filePath);
            String authority = "com.freelance.calculator.fileprovider";
            Uri fileUri = FileProvider.getUriForFile(context, authority, file);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Поделиться отчетом"));

        } catch (Exception e) {
            Toast.makeText(context, "Ошибка при открытии файла: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}