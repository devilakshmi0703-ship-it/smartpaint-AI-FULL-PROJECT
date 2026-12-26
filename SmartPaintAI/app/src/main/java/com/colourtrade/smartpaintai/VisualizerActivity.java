package com.colourtrade.smartpaintai;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.colourtrade.smartpaintai.ai.ColorHarmonyEngine;
import com.colourtrade.smartpaintai.ai.WallPainterEngine;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.util.PdfExportHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VisualizerActivity extends AppCompatActivity {

    private static final int MODE_TAP_WALL = 0;
    private static final int MODE_BRUSH = 1;
    private static final int MODE_ERASE = 2;

    private ImageView imgWallPreview;
    private LinearLayout colorPaletteContainer;
    private TextView tvHint, tvToleranceLabel;
    private ProgressBar progressBar;
    private SeekBar seekCompare;

    private DBHelper dbHelper;
    private WallPainterEngine engine;
    private Bitmap currentOutput;
    private Uri pendingCameraUri;

    private int selectedColor = Color.parseColor("#8EC5FC");
    private int tolerance = 38;
    private float splitRatio = 0f;
    private int touchMode = MODE_TAP_WALL;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final String[] basePaintHexes = {
            "#8EC5FC", "#D7C9F2", "#C86D51", "#2E8B57", "#008080",
            "#EDE3D2", "#F9E784", "#F28B6B", "#9AA5B4", "#3949AB", "#FFF3D6", "#87A96B"
    };

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    loadBitmapFromUri(result.getData().getData());
                }
            }
    );

    private final ActivityResultLauncher<Uri> takePhotoLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (Boolean.TRUE.equals(success) && pendingCameraUri != null) {
                    loadBitmapFromUri(pendingCameraUri);
                }
            }
    );

    private final ActivityResultLauncher<String> cameraPermLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (Boolean.TRUE.equals(granted)) {
                    openCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to capture a room photo", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visualizer);

        dbHelper = new DBHelper(this);

        String incomingHex = getIntent().getStringExtra("paint_hex");
        if (incomingHex != null) {
            try {
                selectedColor = Color.parseColor(incomingHex);
            } catch (Exception ignored) {
            }
        }

        ImageButton btnBack = findViewById(R.id.btnVisualizerBack);
        imgWallPreview = findViewById(R.id.imgWallPreview);
        colorPaletteContainer = findViewById(R.id.colorPaletteContainer);
        tvHint = findViewById(R.id.tvVisualizerHint);
        tvToleranceLabel = findViewById(R.id.tvToleranceLabel);
        progressBar = findViewById(R.id.progressVisualizer);
        SeekBar seekTolerance = findViewById(R.id.seekTolerance);
        seekCompare = findViewById(R.id.seekCompare);
        ChipGroup modeGroup = findViewById(R.id.chipGroupVizMode);

        MaterialButton btnCamera = findViewById(R.id.btnCameraPhoto);
        MaterialButton btnGallery = findViewById(R.id.btnUploadPhoto);
        MaterialButton btnReset = findViewById(R.id.btnResetMask);
        MaterialButton btnSave = findViewById(R.id.btnSaveViz);
        MaterialButton btnShare = findViewById(R.id.btnShareViz);
        MaterialButton btnHistory = findViewById(R.id.btnVizHistory);

        btnBack.setOnClickListener(v -> finish());
        setupColorPalette();

        btnGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickImageLauncher.launch(intent);
        });

        btnCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                cameraPermLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        modeGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipBrush) touchMode = MODE_BRUSH;
            else if (id == R.id.chipErase) touchMode = MODE_ERASE;
            else touchMode = MODE_TAP_WALL;
        });

        seekTolerance.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tolerance = 10 + progress;
                tvToleranceLabel.setText("Sensitivity: " + tolerance);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekCompare.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                splitRatio = progress / 100f;
                if (engine != null && engine.hasMask()) {
                    rerenderAsync(false);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        imgWallPreview.setOnTouchListener((v, event) -> {
            if (engine == null) return false;
            int[] xy = mapTouchToBitmap(event.getX(), event.getY());
            if (xy == null) return false;

            if (touchMode == MODE_TAP_WALL && event.getAction() == MotionEvent.ACTION_UP) {
                segmentWallAt(xy[0], xy[1]);
                return true;
            } else if ((touchMode == MODE_BRUSH || touchMode == MODE_ERASE)
                    && (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE)) {
                int brushRadius = Math.max(12, engine.getWidth() / 36);
                engine.paintMaskCircle(xy[0], xy[1], brushRadius, touchMode == MODE_ERASE);
                currentOutput = engine.render(selectedColor, splitRatio, false);
                imgWallPreview.setImageBitmap(currentOutput);
                return true;
            }
            return true;
        });

        btnReset.setOnClickListener(v -> {
            if (engine != null) {
                engine.clearMask();
                seekCompare.setProgress(0);
                splitRatio = 0f;
                rerenderAsync(false);
                tvHint.setText("Mask cleared. Tap on a wall to detect and paint it.");
            }
        });

        btnSave.setOnClickListener(v -> saveVisualization());
        btnShare.setOnClickListener(v -> shareVisualization());
        btnHistory.setOnClickListener(v -> showHistoryDialog());
    }

    private void openCamera() {
        try {
            File camDir = new File(getCacheDir(), "camera");
            if (!camDir.exists()) camDir.mkdirs();
            File photo = new File(camDir, "room_" + System.currentTimeMillis() + ".jpg");
            pendingCameraUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photo);
            takePhotoLauncher.launch(pendingCameraUri);
        } catch (Exception e) {
            Toast.makeText(this, "Could not launch camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBitmapFromUri(Uri uri) {
        progressBar.setVisibility(View.VISIBLE);
        tvHint.setText("Analyzing room edges & lighting...");
        executor.execute(() -> {
            try {
                Bitmap raw;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.Source src = ImageDecoder.createSource(getContentResolver(), uri);
                    raw = ImageDecoder.decodeBitmap(src, (decoder, info, source) -> decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE));
                } else {
                    raw = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                }
                Bitmap scaled = WallPainterEngine.scaleDown(raw, 720);
                WallPainterEngine newEngine = new WallPainterEngine(scaled);
                Bitmap initial = newEngine.render(selectedColor, 0f, false);

                runOnUiThread(() -> {
                    engine = newEngine;
                    currentOutput = initial;
                    imgWallPreview.setImageBitmap(currentOutput);
                    progressBar.setVisibility(View.GONE);
                    tvHint.setText("Tap on any wall area to segment & paint (furniture/doors preserved).");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    tvHint.setText("Failed to load photo. Please try another image.");
                    Toast.makeText(this, "Image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void segmentWallAt(int x, int y) {
        progressBar.setVisibility(View.VISIBLE);
        tvHint.setText("Detecting wall boundaries...");
        final int tol = tolerance;
        executor.execute(() -> {
            int pixels = engine.segmentWallFromSeed(x, y, tol);
            Bitmap out = engine.render(selectedColor, splitRatio, false);
            runOnUiThread(() -> {
                currentOutput = out;
                imgWallPreview.setImageBitmap(currentOutput);
                progressBar.setVisibility(View.GONE);
                String name = ColorHarmonyEngine.nearestColorName(selectedColor);
                tvHint.setText("Applied " + name + " (" + pixels + " px). Tap more walls, drag Before/After, or change color.");
            });
        });
    }

    private void rerenderAsync(boolean showMask) {
        if (engine == null) return;
        executor.execute(() -> {
            Bitmap out = engine.render(selectedColor, splitRatio, showMask);
            runOnUiThread(() -> {
                currentOutput = out;
                imgWallPreview.setImageBitmap(currentOutput);
            });
        });
    }

    private int[] mapTouchToBitmap(float viewX, float viewY) {
        if (engine == null || imgWallPreview.getDrawable() == null) return null;
        Matrix inv = new Matrix();
        if (!imgWallPreview.getImageMatrix().invert(inv)) return null;
        float[] pt = new float[]{viewX, viewY};
        inv.mapPoints(pt);
        int bx = Math.round(pt[0]);
        int by = Math.round(pt[1]);
        if (bx < 0 || by < 0 || bx >= engine.getWidth() || by >= engine.getHeight()) return null;
        return new int[]{bx, by};
    }

    private void setupColorPalette() {
        colorPaletteContainer.removeAllViews();
        List<Integer> colors = new ArrayList<>();
        colors.add(selectedColor);
        for (String h : basePaintHexes) {
            int c = Color.parseColor(h);
            if (!colors.contains(c)) colors.add(c);
        }
        // Append real inventory shades
        for (Item item : dbHelper.getAllItemsList()) {
            try {
                int c = Color.parseColor(item.getColorCode());
                if (!colors.contains(c)) colors.add(c);
            } catch (Exception ignored) {
            }
        }

        for (int color : colors) {
            View circle = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(92, 92);
            lp.setMargins(8, 0, 8, 0);
            circle.setLayoutParams(lp);
            styleCircle(circle, color, color == selectedColor);

            circle.setOnClickListener(v -> {
                selectedColor = color;
                for (int i = 0; i < colorPaletteContainer.getChildCount(); i++) {
                    View child = colorPaletteContainer.getChildAt(i);
                    int c = (int) child.getTag();
                    styleCircle(child, c, c == selectedColor);
                }
                if (engine != null && engine.hasMask()) {
                    rerenderAsync(false);
                }
            });
            circle.setTag(color);
            colorPaletteContainer.addView(circle);
        }
    }

    private void styleCircle(View v, int color, boolean selected) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setStroke(selected ? 8 : 3, selected ? Color.parseColor("#1A237E") : Color.LTGRAY);
        v.setBackground(d);
    }

    private void saveVisualization() {
        if (currentOutput == null) {
            Toast.makeText(this, "Upload a room photo first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String hex = ColorHarmonyEngine.toHex(selectedColor);
            String colorName = ColorHarmonyEngine.nearestColorName(selectedColor);
            String filename = "SmartPaintAI_" + System.currentTimeMillis() + ".jpg";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SmartPaintAI");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out != null) currentOutput.compress(Bitmap.CompressFormat.JPEG, 92, out);
                }
                dbHelper.saveVisualizerHistory(hex, colorName, uri.toString());
                Toast.makeText(this, "Saved to Pictures/SmartPaintAI!", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareVisualization() {
        if (currentOutput == null) {
            Toast.makeText(this, "Upload a room photo first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File dir = new File(getCacheDir(), "images");
            if (!dir.exists()) dir.mkdirs();
            File f = new File(dir, "SmartPaint_Preview.jpg");
            try (FileOutputStream fos = new FileOutputStream(f)) {
                currentOutput.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            }
            PdfExportHelper.shareFile(this, f, "image/jpeg", "Share Painted Wall Preview");
        } catch (Exception e) {
            Toast.makeText(this, "Share failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showHistoryDialog() {
        List<String> list = dbHelper.getVisualizerHistorySummary();
        if (list.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Visualization History")
                    .setMessage("No visualizations saved yet.")
                    .setPositiveButton("Close", null)
                    .show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Saved Visualizations")
                .setItems(list.toArray(new String[0]), null)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
