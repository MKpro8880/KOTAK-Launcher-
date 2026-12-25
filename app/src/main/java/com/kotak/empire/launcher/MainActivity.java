package com.kotak.empire.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(9, 12, 15);
    private static final int PANEL = Color.rgb(15, 20, 24);
    private static final int GREEN = Color.rgb(115, 235, 160);
    private static final int MUTED = Color.rgb(130, 148, 143);
    private static final int WHITE = Color.rgb(225, 235, 230);

    private LinearLayout output;
    private ScrollView scroll;
    private EditText commandInput;
    private final List<AppEntry> apps = new ArrayList<>();

    private static class AppEntry {
        final String label;
        final String packageName;

        AppEntry(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadApps();
        buildTerminal();
        printWelcome();
    }

    private void buildTerminal() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(18), dp(18), dp(12));

        TextView brand = new TextView(this);
        brand.setText("K O T A K");
        brand.setTextColor(GREEN);
        brand.setTextSize(22);
        brand.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        brand.setLetterSpacing(0.12f);
        root.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("TERMINAL HOME  /  ANDROID");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(10);
        subtitle.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.bottomMargin = dp(16);
        root.addView(subtitle, subParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(37, 52, 46));
        root.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));

        scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        output = new LinearLayout(this);
        output.setOrientation(LinearLayout.VERTICAL);
        output.setPadding(0, dp(14), 0, dp(14));
        scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(dp(10), dp(3), dp(8), dp(3));
        GradientDrawable fieldBg = new GradientDrawable();
        fieldBg.setColor(PANEL);
        fieldBg.setCornerRadius(dp(9));
        fieldBg.setStroke(dp(1), Color.rgb(42, 62, 52));
        inputRow.setBackground(fieldBg);

        TextView prompt = new TextView(this);
        prompt.setText("➜ ");
        prompt.setTextColor(GREEN);
        prompt.setTextSize(16);
        prompt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        inputRow.addView(prompt);

        commandInput = new EditText(this);
        commandInput.setSingleLine(true);
        commandInput.setTextColor(WHITE);
        commandInput.setHintTextColor(MUTED);
        commandInput.setHint("enter command...");
        commandInput.setTextSize(14);
        commandInput.setTypeface(Typeface.MONOSPACE);
        commandInput.setPadding(0, dp(9), 0, dp(9));
        commandInput.setBackgroundColor(Color.TRANSPARENT);
        commandInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        inputRow.addView(commandInput, new LinearLayout.LayoutParams(0, -2, 1f));

        TextView run = new TextView(this);
        run.setText("RUN");
        run.setTextColor(GREEN);
        run.setTextSize(11);
        run.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        run.setPadding(dp(10), dp(10), dp(4), dp(10));
        run.setOnClickListener(v -> executeInput());
        inputRow.addView(run);

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(10);
        root.addView(inputRow, inputParams);

        commandInput.setOnEditorActionListener((v, actionId, event) -> {
            executeInput();
            return true;
        });

        setContentView(root);
    }

    private void printWelcome() {
        line("KOTAK SYSTEM [version 0.1.0]", GREEN, true);
        line("A terminal for your Android home screen.", MUTED, false);
        line("");
        line("Type 'help' to see available commands.", WHITE, false);
        line("Type 'apps' to list installed applications.", WHITE, false);
        line("");
    }

    private void loadApps() {
        apps.clear();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> results = pm.queryIntentActivities(query, 0);
        for (ResolveInfo info : results) {
            String label = info.loadLabel(pm).toString();
            String packageName = info.activityInfo.packageName;
            if (!packageName.equals(getPackageName())) {
                apps.add(new AppEntry(label, packageName));
            }
        }
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase(Locale.ROOT)));
    }

    private void executeInput() {
        String raw = commandInput.getText().toString().trim();
        commandInput.setText("");
        if (raw.isEmpty()) return;

        line("➜ " + raw, GREEN, true);
        String[] parts = raw.split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        switch (command) {
            case "help":
                line("Available commands:", WHITE, true);
                line("  help              show this help", MUTED, false);
                line("  apps              list installed apps", MUTED, false);
                line("  launch <app>      open an application", MUTED, false);
                line("  l <app>           shortcut to launch", MUTED, false);
                line("  clear             clear terminal output", MUTED, false);
                break;
            case "apps":
                loadApps();
                line("Applications (" + apps.size() + "):", WHITE, true);
                for (AppEntry app : apps) line("  " + app.label, MUTED, false);
                break;
            case "launch":
            case "l":
                if (argument.isEmpty()) {
                    line("Usage: " + command + " <app name>", Color.YELLOW, false);
                } else {
                    launchApp(argument);
                }
                break;
            case "clear":
                output.removeAllViews();
                break;
            default:
                line("Command not found: " + command, Color.rgb(255, 130, 130), false);
                line("Type 'help' for available commands.", MUTED, false);
        }
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void launchApp(String requestedName) {
        loadApps();
        String needle = requestedName.toLowerCase(Locale.ROOT);
        AppEntry match = null;
        for (AppEntry app : apps) {
            if (app.label.equalsIgnoreCase(requestedName)) {
                match = app;
                break;
            }
        }
        if (match == null) {
            for (AppEntry app : apps) {
                if (app.label.toLowerCase(Locale.ROOT).contains(needle)) {
                    match = app;
                    break;
                }
            }
        }
        if (match == null) {
            line("App not found: " + requestedName, Color.rgb(255, 130, 130), false);
            line("Use 'apps' to see available names.", MUTED, false);
            return;
        }

        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(match.packageName);
        if (launchIntent == null) {
            line("Cannot open " + match.label, Color.rgb(255, 130, 130), false);
            return;
        }
        line("Launching " + match.label + "...", GREEN, false);
        try {
            startActivity(launchIntent);
        } catch (Exception e) {
            line("Launch failed: " + e.getMessage(), Color.rgb(255, 130, 130), false);
        }
    }

    private void line(String text) {
        line(text, WHITE, false);
    }

    private void line(String text, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(color);
        view.setTextSize(13);
        view.setTypeface(Typeface.MONOSPACE, bold ? Typeface.BOLD : Typeface.NORMAL);
        view.setPadding(0, dp(3), 0, dp(3));
        output.addView(view);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
