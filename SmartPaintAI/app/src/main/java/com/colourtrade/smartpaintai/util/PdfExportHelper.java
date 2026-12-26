package com.colourtrade.smartpaintai.util;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;

import androidx.core.content.FileProvider;

import com.colourtrade.smartpaintai.model.BillItem;
import com.colourtrade.smartpaintai.model.Sale;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class PdfExportHelper {

    public static File generateInvoicePdf(Context context, String invoiceNo, String customerName,
                                          String paymentMethod, String dateStr,
                                          List<BillItem> items, double subtotal,
                                          double discount, double gstPercent,
                                          double gstAmount, double grandTotal) throws IOException {
        SharedPreferences prefs = context.getSharedPreferences("SmartPaintSettings", Context.MODE_PRIVATE);
        String shopName = prefs.getString("shop_name", "SmartPaint AI Store");
        String shopAddress = prefs.getString("shop_address", "");
        String shopPhone = prefs.getString("shop_phone", "");
        String shopGst = prefs.getString("gst_number", "");

        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas c = page.getCanvas();

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Header banner
        p.setColor(Color.parseColor("#1A237E"));
        c.drawRect(0, 0, 595, 110, p);

        p.setColor(Color.WHITE);
        p.setTextSize(24);
        p.setFakeBoldText(true);
        c.drawText(shopName, 36, 48, p);

        p.setTextSize(11);
        p.setFakeBoldText(false);
        String sub = (shopAddress.isEmpty() ? "Paint Retail & AI Color Solutions" : shopAddress);
        c.drawText(sub, 36, 70, p);
        if (!shopPhone.isEmpty() || !shopGst.isEmpty()) {
            c.drawText("Ph: " + shopPhone + (shopGst.isEmpty() ? "" : "  |  GSTIN: " + shopGst), 36, 88, p);
        }

        p.setTextAlign(Paint.Align.RIGHT);
        p.setTextSize(18);
        p.setFakeBoldText(true);
        c.drawText("TAX INVOICE", 559, 52, p);
        p.setTextSize(11);
        p.setFakeBoldText(false);
        c.drawText("#" + invoiceNo, 559, 72, p);
        c.drawText(dateStr, 559, 88, p);
        p.setTextAlign(Paint.Align.LEFT);

        // Customer details
        int y = 140;
        p.setColor(Color.parseColor("#1A237E"));
        p.setTextSize(12);
        p.setFakeBoldText(true);
        c.drawText("Bill To:", 36, y, p);
        p.setColor(Color.BLACK);
        p.setFakeBoldText(false);
        c.drawText(customerName, 92, y, p);
        c.drawText("Payment: " + paymentMethod, 400, y, p);

        // Table Header
        y += 28;
        p.setColor(Color.parseColor("#E8EAF6"));
        c.drawRect(36, y, 559, y + 28, p);
        p.setColor(Color.parseColor("#1A237E"));
        p.setFakeBoldText(true);
        p.setTextSize(11);
        c.drawText("Item", 44, y + 18, p);
        c.drawText("Qty", 310, y + 18, p);
        c.drawText("Rate (₹)", 375, y + 18, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Amount (₹)", 550, y + 18, p);
        p.setTextAlign(Paint.Align.LEFT);

        y += 44;
        p.setColor(Color.BLACK);
        p.setFakeBoldText(false);
        for (BillItem bi : items) {
            if (y > 700) break;
            String name = bi.getDisplayName();
            if (name.length() > 38) name = name.substring(0, 37) + "…";
            c.drawText(name, 44, y, p);
            c.drawText(String.valueOf(bi.getQuantity()), 310, y, p);
            c.drawText(String.format(Locale.getDefault(), "%.2f", bi.getUnitPrice()), 375, y, p);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(String.format(Locale.getDefault(), "%.2f", bi.getLineTotal()), 550, y, p);
            p.setTextAlign(Paint.Align.LEFT);

            p.setColor(Color.parseColor("#EEEEEE"));
            c.drawLine(36, y + 8, 559, y + 8, p);
            p.setColor(Color.BLACK);
            y += 24;
        }

        // Totals
        y += 20;
        drawTotalLine(c, p, "Subtotal", String.format(Locale.getDefault(), "₹ %.2f", subtotal), y, false);
        y += 22;
        if (discount > 0) {
            drawTotalLine(c, p, "Discount", String.format(Locale.getDefault(), "- ₹ %.2f", discount), y, false);
            y += 22;
        }
        drawTotalLine(c, p, String.format(Locale.getDefault(), "GST (%.1f%%)", gstPercent),
                String.format(Locale.getDefault(), "₹ %.2f", gstAmount), y, false);
        y += 14;
        p.setColor(Color.parseColor("#1A237E"));
        c.drawLine(330, y, 559, y, p);
        y += 24;
        drawTotalLine(c, p, "Grand Total", String.format(Locale.getDefault(), "₹ %.2f", grandTotal), y, true);

        // Footer
        p.setColor(Color.GRAY);
        p.setTextSize(10);
        p.setFakeBoldText(false);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText("Thank you for shopping with " + shopName + "!", 297, 800, p);
        c.drawText("Generated by SmartPaint AI", 297, 816, p);

        doc.finishPage(page);

        File dir = new File(context.getCacheDir(), "reports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "Invoice_" + invoiceNo + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            doc.writeTo(fos);
        }
        doc.close();
        return file;
    }

    private static void drawTotalLine(Canvas c, Paint p, String label, String value, int y, boolean bold) {
        p.setTextSize(bold ? 14 : 11);
        p.setFakeBoldText(bold);
        p.setColor(bold ? Color.parseColor("#1A237E") : Color.DKGRAY);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText(label, 340, y, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(value, 550, y, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    public static File generateSalesReportPdf(Context context, String periodTitle, List<Sale> sales,
                                              double totalRevenue, double totalExpenses) throws IOException {
        PdfDocument doc = new PdfDocument();
        PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = doc.startPage(info);
        Canvas c = page.getCanvas();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        p.setColor(Color.parseColor("#1A237E"));
        c.drawRect(0, 0, 595, 88, p);
        p.setColor(Color.WHITE);
        p.setTextSize(20);
        p.setFakeBoldText(true);
        c.drawText("SmartPaint AI — Sales Report", 36, 44, p);
        p.setTextSize(12);
        p.setFakeBoldText(false);
        c.drawText("Period: " + periodTitle, 36, 68, p);

        int y = 120;
        p.setColor(Color.BLACK);
        p.setTextSize(12);
        p.setFakeBoldText(true);
        c.drawText(String.format(Locale.getDefault(), "Total Revenue: ₹ %.2f   |   Bills: %d   |   Expenses: ₹ %.2f",
                totalRevenue, sales.size(), totalExpenses), 36, y, p);

        y += 30;
        p.setColor(Color.parseColor("#E8EAF6"));
        c.drawRect(36, y, 559, y + 24, p);
        p.setColor(Color.parseColor("#1A237E"));
        p.setTextSize(10);
        c.drawText("Item", 42, y + 16, p);
        c.drawText("Customer", 240, y + 16, p);
        c.drawText("Qty", 360, y + 16, p);
        c.drawText("Date", 400, y + 16, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Total (₹)", 552, y + 16, p);
        p.setTextAlign(Paint.Align.LEFT);

        y += 38;
        p.setColor(Color.BLACK);
        p.setFakeBoldText(false);
        for (Sale s : sales) {
            if (y > 790) break;
            String item = s.getItemName().length() > 30 ? s.getItemName().substring(0, 29) + "…" : s.getItemName();
            String cust = s.getCustomerName().length() > 16 ? s.getCustomerName().substring(0, 15) + "…" : s.getCustomerName();
            String d = s.getDate() != null && s.getDate().length() >= 10 ? s.getDate().substring(0, 10) : "";
            c.drawText(item, 42, y, p);
            c.drawText(cust, 240, y, p);
            c.drawText(String.valueOf(s.getQuantity()), 360, y, p);
            c.drawText(d, 400, y, p);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(String.format(Locale.getDefault(), "%.2f", s.getTotalPrice()), 552, y, p);
            p.setTextAlign(Paint.Align.LEFT);
            y += 20;
        }

        doc.finishPage(page);
        File dir = new File(context.getCacheDir(), "reports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "SalesReport_" + System.currentTimeMillis() + ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            doc.writeTo(fos);
        }
        doc.close();
        return file;
    }

    public static File generateSalesCsv(Context context, List<Sale> sales) throws IOException {
        File dir = new File(context.getCacheDir(), "reports");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "SalesReport_" + System.currentTimeMillis() + ".csv");
        try (FileWriter fw = new FileWriter(file)) {
            fw.append("Invoice,Item,Customer,Quantity,Total,Payment,Date\n");
            for (Sale s : sales) {
                fw.append(csv(s.getInvoiceNo())).append(",")
                        .append(csv(s.getItemName())).append(",")
                        .append(csv(s.getCustomerName())).append(",")
                        .append(String.valueOf(s.getQuantity())).append(",")
                        .append(String.format(Locale.US, "%.2f", s.getTotalPrice())).append(",")
                        .append(csv(s.getPaymentMethod())).append(",")
                        .append(csv(s.getDate())).append("\n");
            }
        }
        return file;
    }

    private static String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    public static void shareFile(Context context, File file, String mimeType, String title) {
        Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, title));
    }

    public static void printPdf(Context context, File pdfFile, String jobName) {
        PrintManager pm = (PrintManager) context.getSystemService(Context.PRINT_SERVICE);
        if (pm == null) return;
        pm.print(jobName, new PrintDocumentAdapter() {
            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                                 CancellationSignal cancellationSignal, LayoutResultCallback callback,
                                 android.os.Bundle extras) {
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }
                PrintDocumentInfo info = new PrintDocumentInfo.Builder(pdfFile.getName())
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build();
                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destination,
                                CancellationSignal cancellationSignal, WriteResultCallback callback) {
                try (FileInputStream in = new FileInputStream(pdfFile);
                     FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = in.read(buf)) > 0) {
                        out.write(buf, 0, len);
                    }
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (Exception e) {
                    callback.onWriteFailed(e.getMessage());
                }
            }
        }, null);
    }
}
