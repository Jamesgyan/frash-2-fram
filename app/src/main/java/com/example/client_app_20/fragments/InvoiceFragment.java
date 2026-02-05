package com.example.client_app_20.fragments;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.client_app_20.R;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class InvoiceFragment extends Fragment {

    public static final String ARG_ORDER_ID = "arg_order_id";

    private TextView tvInvoiceId, tvInvoiceDate, tvOrderStatus;
    private TextView tvTotalAmount, tvDeliveryCharge, tvPackagingCharge, tvFinalAmount;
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
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount);
        tvDeliveryCharge = view.findViewById(R.id.tvDeliveryCharge);
        tvPackagingCharge = view.findViewById(R.id.tvPackagingCharge);
        tvFinalAmount = view.findViewById(R.id.tvFinalAmount);
        tvItemList = view.findViewById(R.id.tvItemList);
        btnDownloadPdf = view.findViewById(R.id.btnDownloadPdf);

        btnDownloadPdf.setEnabled(false);
        db = AppDatabase.getInstance(requireContext());

        int orderId = getArguments() != null
                ? getArguments().getInt(ARG_ORDER_ID, -1)
                : -1;

        if (orderId == -1) {
            Toast.makeText(requireContext(), "Invalid order", Toast.LENGTH_SHORT).show();
            return view;
        }

        loadInvoice(orderId);
        btnDownloadPdf.setOnClickListener(v -> generatePdf());

        return view;
    }

    private void loadInvoice(int orderId) {
        AppDatabase.getExecutor().execute(() -> {

            order = db.orderDao().getOrderById(orderId);
            orderItems = db.orderItemDao().getOrderItemsByOrderId(orderId);

            if (isAdded()) {
                requireActivity().runOnUiThread(this::bindUI);
            }
        });
    }

    private String getDisplayOrderId() {
        return order.serverOrderId > 0
                ? "ORD-" + order.serverOrderId
                : "ORD-" + order.id;
    }

    private void bindUI() {
        if (order == null || orderItems == null) return;

        SimpleDateFormat sdf =
                new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

        tvInvoiceId.setText(getDisplayOrderId());
        tvInvoiceDate.setText(sdf.format(order.createdAt));
        tvOrderStatus.setText(order.status);

        StringBuilder itemsText = new StringBuilder();
        int subTotal = 0;

        for (OrderItem item : orderItems) {
            subTotal += item.totalPrice;

            itemsText.append(item.productName)
                    .append("\n")
                    .append(item.quantity)
                    .append(" box (")
                    .append((int) item.totalWeight)
                    .append("kg) - ₹")
                    .append((int) item.totalPrice)
                    .append("\n\n");
        }

        tvItemList.setText(itemsText.toString());
        tvTotalAmount.setText("₹" + subTotal);
        tvDeliveryCharge.setText(
                order.deliveryCharge == 0 ? "FREE" : "₹" + (int) order.deliveryCharge
        );
        tvPackagingCharge.setText("₹" + (int) order.packagingCharge);
        tvFinalAmount.setText("₹" + (int) order.totalAmount);

        btnDownloadPdf.setEnabled(true);
    }

    private void generatePdf() {
        try {
            PdfDocument pdf = new PdfDocument();
            Paint paint = new Paint();
            paint.setTextSize(14);

            PdfDocument.Page page = pdf.startPage(
                    new PdfDocument.PageInfo.Builder(595, 842, 1).create()
            );

            Canvas canvas = page.getCanvas();

            int y = 40;
            canvas.drawText("Invoice #" + getDisplayOrderId(), 40, y, paint);
            y += 25;
            canvas.drawText("Date: " + tvInvoiceDate.getText(), 40, y, paint);
            y += 40;

            for (OrderItem item : orderItems) {
                canvas.drawText(
                        item.productName + " - " + item.quantity + " box",
                        40, y, paint
                );
                y += 20;
            }

            y += 30;
            canvas.drawText("Final Total: ₹" + order.totalAmount, 40, y, paint);

            pdf.finishPage(page);

            OutputStream out;
            Uri uri;

            String fileName = "Invoice_" + getDisplayOrderId() + ".pdf";

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/Invoices");

                uri = requireContext().getContentResolver()
                        .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                out = requireContext().getContentResolver().openOutputStream(uri);
            } else {
                File dir = new File(
                        Environment.getExternalStoragePublicDirectory(
                                Environment.DIRECTORY_DOWNLOADS
                        ),
                        "Invoices"
                );
                if (!dir.exists()) dir.mkdirs();

                File file = new File(dir, fileName);
                out = new FileOutputStream(file);
                uri = Uri.fromFile(file);
            }

            pdf.writeTo(out);
            pdf.close();
            out.close();

            Toast.makeText(requireContext(),
                    "Invoice saved", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open Invoice"));

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(),
                    "PDF generation failed",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
