package com.example.client_app_20.fragments;

import android.content.ContentValues;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.client_app_20.R;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class InvoiceFragment extends Fragment {

    public static final String ARG_ORDER_ID = "arg_order_id";

    private TextView tvInvoiceId, tvInvoiceDate, tvOrderStatus;
    private TextView tvSubtotal, tvDeliveryCharge, tvPackagingCharge, tvFinalAmount;
    private TextView tvItemList;
    private Button btnDownloadPdf;

    private AppDatabase db;
    private Order order;
    private List<OrderItem> orderItems;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.fragment_invoice, container, false);

        tvInvoiceId = view.findViewById(R.id.tvInvoiceId);
        tvInvoiceDate = view.findViewById(R.id.tvInvoiceDate);
        tvOrderStatus = view.findViewById(R.id.tvOrderStatus);

        // ✅ FIXED IDS
        tvSubtotal = view.findViewById(R.id.tvSubtotal);
        tvDeliveryCharge = view.findViewById(R.id.tvDeliveryCharge);
        tvPackagingCharge = view.findViewById(R.id.tvPackagingCharge);
        tvFinalAmount = view.findViewById(R.id.tvFinalAmount);

        tvItemList = view.findViewById(R.id.tvItemList);
        btnDownloadPdf = view.findViewById(R.id.btnDownloadPdf);

        btnDownloadPdf.setEnabled(false);

        db = AppDatabase.getInstance(requireContext());

        long orderId = getArguments() != null
                ? getArguments().getLong(ARG_ORDER_ID, -1)
                : -1;

        if (orderId > 0) {
            loadInvoice(orderId);
        }

        btnDownloadPdf.setOnClickListener(v -> generatePdf());

        return view;
    }

    /* ================= LOAD DATA ================= */

    private void loadInvoice(long orderId) {

        AppDatabase.getExecutor().execute(() -> {

            order = db.orderDao().getOrderById(orderId);
            orderItems = db.orderItemDao().getOrderItemsByOrderId(orderId);

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                bindUI();
                btnDownloadPdf.setEnabled(true);
            });
        });
    }

    /* ================= UI BIND ================= */

    private void bindUI() {

        if (order == null) return;

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

        String invoiceId = "ORD-" +
                (order.serverOrderId > 0 ? order.serverOrderId : order.id);

        tvInvoiceId.setText(invoiceId);
        tvInvoiceDate.setText(sdf.format(new Date(order.createdAt)));
        tvOrderStatus.setText(order.status);

        StringBuilder items = new StringBuilder();

        if (orderItems != null && !orderItems.isEmpty()) {
            for (OrderItem item : orderItems) {
                items.append(item.productName)
                        .append("\n")
                        .append(item.quantity)
                        .append(" box (")
                        .append((int) item.totalWeight)
                        .append("kg)  ₹")
                        .append((int) item.totalPrice)
                        .append("\n\n");
            }
        } else {
            items.append("No items found");
        }

        tvItemList.setText(items.toString());

        // ✅ CORRECT VALUES
        tvSubtotal.setText("₹" + (int) order.subTotal);

        tvDeliveryCharge.setText(
                order.deliveryCharge == 0
                        ? "FREE"
                        : "₹" + (int) order.deliveryCharge
        );

        tvPackagingCharge.setText("₹" + (int) order.packagingCharge);
        tvFinalAmount.setText("₹" + (int) order.totalAmount);
    }

    /* ================= PDF GENERATION ================= */

    private void generatePdf() {

        if (order == null || orderItems == null) return;

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            Toast.makeText(
                    requireContext(),
                    "PDF download not supported on this Android version",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        OutputStream out = null;

        try {
            PdfDocument pdf = new PdfDocument();

            Paint titlePaint = new Paint();
            titlePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            titlePaint.setTextSize(18);

            Paint textPaint = new Paint();
            textPaint.setTextSize(14);

            PdfDocument.Page page = pdf.startPage(
                    new PdfDocument.PageInfo.Builder(595, 842, 1).create()
            );

            Canvas canvas = page.getCanvas();
            int y = 40;

            String invoiceId = "ORD-" +
                    (order.serverOrderId > 0 ? order.serverOrderId : order.id);

            canvas.drawText("INVOICE", 40, y, titlePaint);
            y += 30;

            canvas.drawText("Invoice ID: " + invoiceId, 40, y, textPaint);
            y += 20;

            canvas.drawText("Date: " + tvInvoiceDate.getText(), 40, y, textPaint);
            y += 25;

            canvas.drawText("---------------------------------------------", 40, y, textPaint);
            y += 25;

            for (OrderItem item : orderItems) {
                canvas.drawText(
                        item.productName + " - " +
                                item.quantity + " box - ₹" + (int) item.totalPrice,
                        40, y, textPaint
                );
                y += 22;
            }

            y += 20;
            canvas.drawText("---------------------------------------------", 40, y, textPaint);
            y += 25;

            canvas.drawText("Subtotal: ₹" + (int) order.subTotal, 40, y, textPaint);
            y += 20;

            canvas.drawText(
                    "Delivery: " +
                            (order.deliveryCharge == 0
                                    ? "FREE"
                                    : "₹" + (int) order.deliveryCharge),
                    40, y, textPaint
            );
            y += 20;

            canvas.drawText(
                    "Packaging: ₹" + (int) order.packagingCharge,
                    40, y, textPaint
            );
            y += 25;

            canvas.drawText(
                    "Final Amount: ₹" + (int) order.totalAmount,
                    40, y, titlePaint
            );

            pdf.finishPage(page);

            String fileName = "Invoice_" + invoiceId + ".pdf";

            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/Invoices");

            Uri uri = requireContext()
                    .getContentResolver()
                    .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri == null) throw new Exception("File creation failed");

            out = requireContext()
                    .getContentResolver()
                    .openOutputStream(uri);

            if (out == null) throw new Exception("OutputStream null");

            pdf.writeTo(out);
            pdf.close();

            Toast.makeText(
                    requireContext(),
                    "Invoice saved in Downloads/Invoices",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                    requireContext(),
                    "Failed to generate invoice",
                    Toast.LENGTH_LONG
            ).show();
            e.printStackTrace();
        } finally {
            try {
                if (out != null) out.close();
            } catch (Exception ignored) {}
        }
    }
}
