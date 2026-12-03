package com.gnupr.postureteacher;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowMetrics;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 모든 레이아웃이 846x411dp 가로 화면을 기준으로 절대 좌표로 설계되어 있어서,
 * 기기 화면 크기에 맞게 density 를 다시 계산해 디자인 캔버스가 화면에 꽉 차도록(비율 유지) 맞춘다.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private static final float DESIGN_WIDTH_DP = 846f;
    private static final float DESIGN_HEIGHT_DP = 411f;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        fitScreen(this);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        fitScreen(this);
        super.onResume();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        fitScreen(this);
    }

    @Override
    public void setContentView(int layoutResID) {
        fitScreen(this);
        super.setContentView(layoutResID);
        centerRoot();
    }

    @Override
    public void setContentView(View view) {
        fitScreen(this);
        super.setContentView(view);
        centerRoot();
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        fitScreen(this);
        super.setContentView(view, params);
        centerRoot();
    }

    /** 고정 크기(846x411dp) 루트 레이아웃은 남는 공간이 생기면 가운데에 오도록 한다. */
    private void centerRoot() {
        ViewGroup content = findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        View root = content.getChildAt(0);
        ViewGroup.LayoutParams lp = root.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) lp).gravity = Gravity.CENTER;
            root.setLayoutParams(lp);
        }
    }

    static void fitScreen(Activity activity) {
        int[] size = usableWindowSizePx(activity);
        // 가로 고정 앱이므로 긴 쪽을 가로로 본다.
        float widthPx = Math.max(size[0], size[1]);
        float heightPx = Math.min(size[0], size[1]);
        if (widthPx <= 0 || heightPx <= 0) return;

        float density = Math.min(widthPx / DESIGN_WIDTH_DP, heightPx / DESIGN_HEIGHT_DP);
        int densityDpi = Math.round(density * DisplayMetrics.DENSITY_DEFAULT);

        apply(activity.getResources().getDisplayMetrics(), density, densityDpi);
        apply(activity.getApplication().getResources().getDisplayMetrics(), density, densityDpi);
    }

    private static void apply(DisplayMetrics dm, float density, int densityDpi) {
        dm.density = density;
        // 고정 크기 박스 안의 글자가 넘치지 않도록 시스템 글꼴 배율은 적용하지 않는다.
        dm.scaledDensity = density;
        dm.densityDpi = densityDpi;
    }

    private static int[] usableWindowSizePx(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics metrics = activity.getWindowManager().getCurrentWindowMetrics();
            Rect bounds = metrics.getBounds();
            Insets insets = metrics.getWindowInsets().getInsetsIgnoringVisibility(
                    WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout());
            return new int[]{
                    bounds.width() - insets.left - insets.right,
                    bounds.height() - insets.top - insets.bottom};
        } else {
            Point p = new Point();
            activity.getWindowManager().getDefaultDisplay().getSize(p);
            return new int[]{p.x, p.y};
        }
    }

    // Android 12부터 블루투스 연결에 런타임 권한이 필요하다 (없으면 페어링 목록 조회 시 앱이 죽음)
    protected static final int REQUEST_BLUETOOTH_CONNECT = 7001;

    protected boolean ensureBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, REQUEST_BLUETOOTH_CONNECT);
            return false;
        }
        return true;
    }

    /** 블루투스 권한을 허용받은 뒤 다시 연결을 시도할 화면에서 오버라이드한다. */
    protected void onBluetoothPermissionGranted() {
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_BLUETOOTH_CONNECT) return;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            onBluetoothPermissionGranted();
        } else {
            Toast.makeText(this, "블루투스 권한이 없어 에어마우스를 연결할 수 없어요", Toast.LENGTH_SHORT).show();
        }
    }
}
