package com.ryue.peslauncher;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final String GAME_PACKAGE = "com.pes2018.purple";
    private static final int BG = 0xFF0B0913, PANEL = 0xFF191426, PANEL_ALT = 0xFF211A32;
    private static final int TEXT = 0xFFF4F0FF, MUTED = 0xFFAAA2BD, PURPLE = 0xFF9B72F5;
    private static final int GREEN = 0xFF76E6B5, RED = 0xFFFF9FAD;
    private TextView statusValue, versionValue, statusNote, launchButton, settingsButton;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
        refreshGameStatus();
    }

    @Override protected void onResume() {
        super.onResume();
        if (statusValue != null) refreshGameStatus();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(24));
        scroll.addView(page, new ScrollView.LayoutParams(-1, -1));

        TextView eyebrow = text("COMMUNITY PROJECT  /  ANDROID", 11, MUTED, true);
        eyebrow.setLetterSpacing(0.13f);
        page.addView(eyebrow);
        TextView title = text("PES 2018", 38, TEXT, true);
        title.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        title.setPadding(0, dp(9), 0, 0);
        page.addView(title);
        TextView subtitle = text("CUSTOM HUB  •  JP EDITION", 12, PURPLE, true);
        subtitle.setLetterSpacing(0.10f);
        subtitle.setPadding(0, dp(2), 0, dp(24));
        page.addView(subtitle);

        LinearLayout statusCard = card();
        page.addView(statusCard, matchWrap());
        TextView section = text("GAME PACKAGE", 11, MUTED, true);
        section.setLetterSpacing(0.12f);
        statusCard.addView(section);
        statusValue = text("Checking installation…", 21, TEXT, true);
        statusValue.setPadding(0, dp(12), 0, dp(4));
        statusCard.addView(statusValue);
        versionValue = text(GAME_PACKAGE, 12, MUTED, false);
        statusCard.addView(versionValue);
        statusNote = text("", 13, MUTED, false);
        statusNote.setPadding(0, dp(12), 0, 0);
        statusCard.addView(statusNote);

        TextView section2 = text("GAME CONTROL", 11, MUTED, true);
        section2.setLetterSpacing(0.12f);
        section2.setPadding(0, dp(27), 0, dp(11));
        page.addView(section2);
        launchButton = button("LAUNCH PES 2018", true);
        page.addView(launchButton, matchWrap());
        launchButton.setOnClickListener(v -> launchGamePackage());
        settingsButton = button("OPEN APP SETTINGS", false);
        LinearLayout.LayoutParams settingsLp = matchWrap();
        settingsLp.topMargin = dp(10);
        page.addView(settingsButton, settingsLp);
        settingsButton.setOnClickListener(v -> openGameSettings());
        TextView copyButton = button("COPY PACKAGE NAME", false);
        LinearLayout.LayoutParams copyLp = matchWrap();
        copyLp.topMargin = dp(10);
        page.addView(copyButton, copyLp);
        copyButton.setOnClickListener(v -> copyPackageName());

        LinearLayout info = card();
        LinearLayout.LayoutParams infoLp = matchWrap();
        infoLp.topMargin = dp(26);
        page.addView(info, infoLp);
        TextView infoTitle = text("LAUNCH METHOD", 11, PURPLE, true);
        infoTitle.setLetterSpacing(0.12f);
        info.addView(infoTitle);
        TextView infoBody = text("This hub opens the official PES 2018 JP app entry point. The game's own launcher then checks its data and prepares the game before play.", 13, TEXT, false);
        infoBody.setLineSpacing(dp(4), 1.0f);
        infoBody.setPadding(0, dp(10), 0, 0);
        info.addView(infoBody);

        TextView footer = text("INDEPENDENT COMPANION APP  •  NOT AFFILIATED WITH KONAMI", 9, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.04f);
        footer.setPadding(0, dp(22), 0, 0);
        page.addView(footer, matchWrap());
        setContentView(scroll);
    }

    private void refreshGameStatus() {
        PackageManager pm = getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(GAME_PACKAGE, 0);
            String version = info.versionName == null ? "version unknown" : "version " + info.versionName;
            statusValue.setText("PES 2018 JP detected");
            statusValue.setTextColor(GREEN);
            versionValue.setText(GAME_PACKAGE + "  •  " + version);
            statusNote.setText("Installed. Launch opens the game's exported main activity.");
            launchButton.setEnabled(true);
            settingsButton.setEnabled(true);
            launchButton.setAlpha(1f);
            settingsButton.setAlpha(1f);
        } catch (PackageManager.NameNotFoundException e) {
            statusValue.setText("Game app not found");
            statusValue.setTextColor(RED);
            versionValue.setText(GAME_PACKAGE);
            statusNote.setText("Install PES 2018 JP first, then return here.");
            launchButton.setEnabled(false);
            settingsButton.setEnabled(false);
            launchButton.setAlpha(0.45f);
            settingsButton.setAlpha(0.45f);
        }
    }

    private void launchGamePackage() {
        Intent intent = getPackageManager().getLaunchIntentForPackage(GAME_PACKAGE);
        if (intent == null) {
            Toast.makeText(this, "PES 2018 JP is not installed or has no launcher activity.", Toast.LENGTH_LONG).show();
            refreshGameStatus();
            return;
        }
        try { startActivity(intent); }
        catch (RuntimeException e) {
            Toast.makeText(this, "Unable to open PES 2018 JP: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openGameSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + GAME_PACKAGE));
        try { startActivity(intent); }
        catch (RuntimeException e) { Toast.makeText(this, "Unable to open app settings.", Toast.LENGTH_SHORT).show(); }
    }

    private void copyPackageName() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("PES 2018 package", GAME_PACKAGE));
            Toast.makeText(this, "Package name copied.", Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(18), dp(18), dp(18), dp(18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PANEL);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), 0xFF332A48);
        layout.setBackground(bg);
        return layout;
    }

    private TextView button(String label, boolean primary) {
        TextView view = text(label, 14, primary ? 0xFFFFFFFF : TEXT, true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(54));
        view.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                primary ? new int[]{0xFF9B72F5, 0xFF7046C5} : new int[]{PANEL_ALT, PANEL_ALT});
        bg.setCornerRadius(dp(14));
        if (!primary) bg.setStroke(dp(1), 0xFF42365D);
        view.setBackground(bg);
        view.setElevation(dp(2));
        return view;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(true);
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}