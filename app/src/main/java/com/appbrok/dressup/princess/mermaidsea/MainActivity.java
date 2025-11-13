package com.appbrok.dressup.princess.mermaidsea;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.net.Uri;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class MainActivity extends AppCompatActivity {

    private EditText inputBarcodeText;
    private AppCompatButton btnGenerateBarcode, btnCopyBarcode, btnShareBarcode, btnResetBarcode;
    private CardView resultCardBarGenPro;
    private ImageView imageBarcode;
    private Bitmap barcodeBitmap;
    private String barcodeContent = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputBarcodeText = findViewById(R.id.inputBarcodeText);
        btnGenerateBarcode = findViewById(R.id.btnGenerateBarcode);
        btnCopyBarcode = findViewById(R.id.btnCopyBarcode);
        btnShareBarcode = findViewById(R.id.btnShareBarcode);
        btnResetBarcode = findViewById(R.id.btnResetBarcode);
        resultCardBarGenPro = findViewById(R.id.resultCardBarGenPro);
        imageBarcode = findViewById(R.id.imageBarcode);

        btnGenerateBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateBarcode();
            }
        });

        btnCopyBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyBarcodeContent();
            }
        });

        btnShareBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareBarcode();
            }
        });

        btnResetBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void generateBarcode() {
        String content = inputBarcodeText.getText().toString().trim();
        if (TextUtils.isEmpty(content)) {
            Toast.makeText(this, "Please enter some text or code.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            barcodeBitmap = barcodeEncoder.encodeBitmap(content, BarcodeFormat.CODE_128, 600, 140);
            imageBarcode.setImageBitmap(barcodeBitmap);
            resultCardBarGenPro.setVisibility(View.VISIBLE);
            btnCopyBarcode.setVisibility(View.VISIBLE);
            btnShareBarcode.setVisibility(View.VISIBLE);
            barcodeContent = content;
        } catch (WriterException e) {
            Toast.makeText(this, "Failed to generate barcode.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyBarcodeContent() {
        if (!TextUtils.isEmpty(barcodeContent)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Barcode Content", barcodeContent);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Content copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareBarcode() {
        if (barcodeBitmap != null) {
            String path = android.provider.MediaStore.Images.Media.insertImage(getContentResolver(), barcodeBitmap, "Barcode", null);
            Uri uri = Uri.parse(path);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.putExtra(Intent.EXTRA_TEXT, barcodeContent);
            startActivity(Intent.createChooser(shareIntent, "Share Barcode"));
        }
    }

    private void resetAll() {
        inputBarcodeText.setText("");
        resultCardBarGenPro.setVisibility(View.GONE);
        btnCopyBarcode.setVisibility(View.GONE);
        btnShareBarcode.setVisibility(View.GONE);
        imageBarcode.setImageBitmap(null);
        barcodeContent = "";
        barcodeBitmap = null;
    }
}