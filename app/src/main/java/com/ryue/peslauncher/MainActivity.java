package com.ryue.peslauncher;

import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MainActivity extends Activity {
    private static final String GAME_PACKAGE = "com.pes2018.purple";
    private static final int REQUEST_STORAGE = 4102;
    private static final int BG = 0xFF0B0913, PANEL = 0xFF191426, PANEL_ALT = 0xFF211A32;
    private static final int TEXT = 0xFFF4F0FF, MUTED = 0xFFAAA2BD, PURPLE = 0xFF9B72F5;
    private static final int GREEN = 0xFF76E6B5, RED = 0xFFFF9FAD;
    private static final String PREFS = "pes_hub_state", KEY_DOWNLOAD_ID = "latest_download_id";

    private TextView gameStatus, gameVersion, gameNote, downloadStatus, launchButton, settingsButton;
    private EditText urlInput;
    private String pendingDownloadUrl;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
        refreshGameStatus();
        refreshDownloadStatus();
        receiveSharedUrl(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        receiveSharedUrl(intent);
    }

    @Override protected void onResume() {
        super.onResume();
        if (gameStatus != null) {
            refreshGameStatus();
            refreshDownloadStatus();
        }
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(26), dp(22), dp(28));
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

        LinearLayout gameCard = card();
        page.addView(gameCard, matchWrap());
        addSectionLabel(gameCard, "GAME PACKAGE");
        gameStatus = text("Checking installation…", 21, TEXT, true);
        gameStatus.setPadding(0, dp(12), 0, dp(4));
        gameCard.addView(gameStatus);
        gameVersion = text(GAME_PACKAGE, 12, MUTED, false);
        gameCard.addView(gameVersion);
        gameNote = text("", 13, MUTED, false);
        gameNote.setPadding(0, dp(12), 0, 0);
        gameCard.addView(gameNote);

        addPageSection(page, "GAME CONTROL");
        launchButton = button("LAUNCH PES 2018", true);
        page.addView(launchButton, matchWrap());
        launchButton.setOnClickListener(v -> launchGamePackage());

        settingsButton = button("OPEN GAME APP SETTINGS", false);
        addTopMargin(page, settingsButton, 10);
        settingsButton.setOnClickListener(v -> openGameSettings());

        addPageSection(page, "DATA DOWNLOADER");
        LinearLayout downloaderCard = card();
        page.addView(downloaderCard, matchWrap());
        addSectionLabel(downloaderCard, "DIRECT HTTPS LINK");

        TextView instruction = text(
                "Share a download link from your browser to this app, or paste it below. Only direct HTTPS file links are accepted.",
                13, MUTED, false);
        instruction.setLineSpacing(dp(4), 1.0f);
        instruction.setPadding(0, dp(10), 0, dp(14));
        downloaderCard.addView(instruction);

        urlInput = new EditText(this);
        urlInput.setSingleLine(true);
        urlInput.setTextSize(13);
        urlInput.setTextColor(TEXT);
        urlInput.setHintTextColor(0xFF817991);
        urlInput.setHint("https://example.com/game-data.zip");
        urlInput.setPadding(dp(13), dp(13), dp(13), dp(13));
        urlInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setColor(PANEL_ALT);
        inputBg.setCornerRadius(dp(12));
        inputBg.setStroke(dp(1), 0xFF42365D);
        urlInput.setBackground(inputBg);
        downloaderCard.addView(urlInput, matchWrap());

        TextView pasteButton = button("PASTE LINK FROM CLIPBOARD", false);
        addTopMargin(downloaderCard, pasteButton, 10);
        pasteButton.setOnClickListener(v -> pasteClipboardUrl());

        TextView downloadButton = button("START DOWNLOAD", true);
        addTopMargin(downloaderCard, downloadButton, 10);
        downloadButton.setOnClickListener(v -> queueDownload());

        addPageSection(page, "DOWNLOAD STATUS");
        LinearLayout downloadCard = card();
        page.addView(downloadCard, matchWrap());
        downloadStatus = text("No download started from this app yet.", 13, MUTED, false);
        downloadStatus.setLineSpacing(dp(4), 1.0f);
        downloadCard.addView(downloadStatus);

        TextView checkButton = button("REFRESH DOWNLOAD STATUS", false);
        addTopMargin(downloadCard, checkButton, 12);
        checkButton.setOnClickListener(v -> refreshDownloadStatus());

        TextView downloadsButton = button("OPEN ANDROID DOWNLOADS", false);
        addTopMargin(downloadCard, downloadsButton, 10);
        downloadsButton.setOnClickListener(v -> openSystemDownloads());

        LinearLayout info = card();
        addTopMargin(page, info, 24);
        addSectionLabel(info, "IMPORTANT LIMITATION");
        TextView infoBody = text(
                "The original game activity is private to its own app. This hub opens the official launcher and can download a direct URL you provide. It cannot decrypt or automatically reveal the game's encrypted HTTPS traffic, and it does not bypass browser verification.",
                13, TEXT, false);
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

    private void addPageSection(LinearLayout parent, String label) {
        TextView section = text(label, 11, MUTED, true);
        section.setLetterSpacing(0.12f);
        section.setPadding(0, dp(25), 0, dp(11));
        parent.addView(section);
    }

    private void addSectionLabel(LinearLayout parent, String label) {
        TextView section = text(label, 11, MUTED, true);
        section.setLetterSpacing(0.12f);
        parent.addView(section);
    }

    private void refreshGameStatus() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(GAME_PACKAGE, 0);
            String version = info.versionName == null ? "version unknown" : "version " + info.versionName;
            gameStatus.setText("PES 2018 JP detected");
            gameStatus.setTextColor(GREEN);
            gameVersion.setText(GAME_PACKAGE + "  •  " + version);
            gameNote.setText("Installed. Launch opens the game's official exported launcher.");
            launchButton.setEnabled(true);
            settingsButton.setEnabled(true);
            launchButton.setAlpha(1f);
            settingsButton.setAlpha(1f);
        } catch (PackageManager.NameNotFoundException e) {
            gameStatus.setText("Game app not found");
            gameStatus.setTextColor(RED);
            gameVersion.setText(GAME_PACKAGE);
            gameNote.setText("Install PES 2018 JP first, then return here.");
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
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            Toast.makeText(this, "Unable to open PES 2018 JP: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openGameSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + GAME_PACKAGE));
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            Toast.makeText(this, "Unable to open app settings.", Toast.LENGTH_SHORT).show();
        }
    }

    private void receiveSharedUrl(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())) return;
        if (!"text/plain".equals(intent.getType())) return;
        String extracted = extractUrl(intent.getStringExtra(Intent.EXTRA_TEXT));
        if (extracted != null && urlInput != null) {
            urlInput.setText(extracted);
            urlInput.setSelection(urlInput.length());
            Toast.makeText(this, "Link imported. Review it, then tap Start Download.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No HTTP/HTTPS link found in shared text.", Toast.LENGTH_SHORT).show();
        }
    }

    private String extractUrl(String text) {
        if (text == null) return null;
        Matcher matcher = Pattern.compile("https?://[^\\s<>\\\"']+", Pattern.CASE_INSENSITIVE).matcher(text);
        if (!matcher.find()) return null;
        String candidate = matcher.group();
        while (!candidate.isEmpty() && ".,);]}!".indexOf(candidate.charAt(candidate.length() - 1)) >= 0) {
            candidate = candidate.substring(0, candidate.length() - 1);
        }
        return candidate;
    }

    private void pasteClipboardUrl() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || !clipboard.hasPrimaryClip()) {
            Toast.makeText(this, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipData clip = clipboard.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) return;
        CharSequence value = clip.getItemAt(0).coerceToText(this);
        String extracted = extractUrl(value == null ? null : value.toString());
        if (extracted == null) {
            Toast.makeText(this, "No HTTP/HTTPS link found in clipboard.", Toast.LENGTH_SHORT).show();
            return;
        }
        urlInput.setText(extracted);
        urlInput.setSelection(urlInput.length());
    }

    private void queueDownload() {
        String url = urlInput.getText() == null ? "" : urlInput.getText().toString().trim();
        Uri uri;
        try {
            uri = Uri.parse(url);
        } catch (RuntimeException e) {
            uri = null;
        }
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getHost().trim().isEmpty()
                || uri.getUserInfo() != null) {
            Toast.makeText(this, "Enter a valid HTTPS download URL.", Toast.LENGTH_LONG).show();
            return;
        }
        if (Build.VERSION.SDK_INT <= 28
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            pendingDownloadUrl = uri.toString();
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_STORAGE);
            return;
        }
        startDownload(uri);
    }

    private void startDownload(Uri uri) {
        DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        if (manager == null) {
            Toast.makeText(this, "Android Download Manager is unavailable.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            String fileName = makeDownloadFileName(uri);
            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle("PES 2018 game data");
            request.setDescription("Downloading from " + uri.getHost());
            request.setMimeType("application/octet-stream");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(false);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            long id = manager.enqueue(request);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().putLong(KEY_DOWNLOAD_ID, id).apply();
            downloadStatus.setText("Download queued. File: Downloads/" + fileName + "\\nID: " + id
                    + "\\nUse Refresh Download Status to check progress.");
            downloadStatus.setTextColor(GREEN);
            Toast.makeText(this, "Download added to Android Download Manager.", Toast.LENGTH_LONG).show();
        } catch (RuntimeException e) {
            downloadStatus.setText("Could not queue download: " + safeMessage(e));
            downloadStatus.setTextColor(RED);
        }
    }

    private String makeDownloadFileName(Uri uri) {
        String pathName = uri.getLastPathSegment();
        if (pathName == null || pathName.trim().isEmpty()) pathName = "game-data.bin";
        pathName = pathName.replaceAll("[^A-Za-z0-9._-]", "_");
        if (pathName.equals(".") || pathName.equals("..")) pathName = "game-data.bin";
        return String.format(Locale.US, "PES2018_%d_%s", System.currentTimeMillis(), pathName);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_STORAGE) return;
        String url = pendingDownloadUrl;
        pendingDownloadUrl = null;
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED && url != null) {
            startDownload(Uri.parse(url));
        } else {
            Toast.makeText(this, "Storage permission is needed on Android 9 to save into Downloads.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void refreshDownloadStatus() {
        if (downloadStatus == null) return;
        long id = getSharedPreferences(PREFS, MODE_PRIVATE).getLong(KEY_DOWNLOAD_ID, -1L);
        if (id < 0) {
            downloadStatus.setText("No download started from this app yet.");
            downloadStatus.setTextColor(MUTED);
            return;
        }
        DownloadManager manager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        if (manager == null) return;
        Cursor cursor = null;
        try {
            cursor = manager.query(new DownloadManager.Query().setFilterById(id));
            if (cursor == null || !cursor.moveToFirst()) {
                downloadStatus.setText("Download record not found. It may have been removed from Android Downloads.\\nID: " + id);
                downloadStatus.setTextColor(MUTED);
                return;
            }
            int status = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
            long downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
            long total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
            String progress = total > 0
                    ? String.format(Locale.US, "\\nProgress: %.1f%%  (%s / %s)", downloaded * 100.0 / total,
                            android.text.format.Formatter.formatFileSize(this, downloaded),
                            android.text.format.Formatter.formatFileSize(this, total))
                    : "\\nReceived: " + android.text.format.Formatter.formatFileSize(this, downloaded);
            String statusText;
            int color;
            if (status == DownloadManager.STATUS_SUCCESSFUL) {
                statusText = "Download complete";
                color = GREEN;
            } else if (status == DownloadManager.STATUS_FAILED) {
                int reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                statusText = "Download failed (reason " + reason + ")";
                color = RED;
            } else if (status == DownloadManager.STATUS_PAUSED) {
                int reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON));
                statusText = "Download paused (reason " + reason + ")";
                color = MUTED;
            } else {
                statusText = "Download in progress";
                color = PURPLE;
            }
            downloadStatus.setText(statusText + progress + "\\nDownload ID: " + id
                    + "\\nLocation: Android Downloads");
            downloadStatus.setTextColor(color);
        } catch (RuntimeException e) {
            downloadStatus.setText("Unable to read download status: " + safeMessage(e));
            downloadStatus.setTextColor(RED);
        } finally {
            if (cursor != null) cursor.close();
        }
    }

    private void openSystemDownloads() {
        try {
            startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
        } catch (RuntimeException e) {
            Toast.makeText(this, "Unable to open Android Downloads.", Toast.LENGTH_SHORT).show();
        }
    }

    private String safeMessage(Exception e) {
        String message = e.getMessage();
        return message == null || message.trim().isEmpty() ? e.getClass().getSimpleName() : message;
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
        view.setClickable(true);
        view.setFocusable(true);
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

    private void addTopMargin(LinearLayout parent, View child, int marginDp) {
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(marginDp);
        parent.addView(child, lp);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}