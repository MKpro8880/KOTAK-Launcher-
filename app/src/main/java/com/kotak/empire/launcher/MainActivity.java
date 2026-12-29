package com.kotak.empire.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.view.WindowInsets;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.BLACK;
    private static final int PANEL = Color.rgb(12, 15, 18);
    private static final int GREEN = Color.rgb(105, 240, 165);
    private static final int CYAN = Color.rgb(90, 210, 235);
    private static final int MUTED = Color.rgb(125, 140, 145);
    private static final int WHITE = Color.rgb(230, 238, 240);
    private static final int RED = Color.rgb(255, 115, 115);

    private LinearLayout output;
    private ScrollView scroll;
    private EditText commandInput;
    private LinearLayout inputRow;
    private TextView clockView;
    private final List<AppEntry> apps = new ArrayList<>();
    private final List<String> history = new ArrayList<>();
    private int historyPosition = 0;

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
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadApps();
        buildTerminal();
        printWelcome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateClock();
        loadApps();
    }

    private void updateClock() {
        if (clockView != null) {
            clockView.setText(new SimpleDateFormat("EEE, dd MMM  •  HH:mm", Locale.getDefault()).format(new Date()));
        }
    }

    private void buildTerminal() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(16), dp(18), dp(12));
        // Keep the terminal clear of the Android status/navigation bars and keyboard.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets ime = insets.getInsets(WindowInsets.Type.ime());
                int bottomInset = Math.max(bars.bottom, ime.bottom);
                view.setPadding(
                        dp(18) + bars.left,
                        dp(16) + bars.top,
                        dp(18) + bars.right,
                        dp(12) + bottomInset
                );
                return insets;
            });
        }

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = new TextView(this);
        brand.setText("K O T A K");
        brand.setTextColor(GREEN);
        brand.setTextSize(23);
        brand.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        brand.setLetterSpacing(0.12f);
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1f));

        clockView = new TextView(this);
        clockView.setTextColor(MUTED);
        clockView.setTextSize(10);
        clockView.setTypeface(Typeface.MONOSPACE);
        clockView.setGravity(Gravity.END);
        top.addView(clockView);
        root.addView(top);
        updateClock();

        TextView subtitle = new TextView(this);
        subtitle.setText("TERMINAL HOME  /  ANDROID");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(10);
        subtitle.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.bottomMargin = dp(14);
        root.addView(subtitle, subParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(35, 48, 45));
        root.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        output = new LinearLayout(this);
        output.setOrientation(LinearLayout.VERTICAL);
        // Make the unused space beneath the last terminal line respond to taps too.
        output.setClickable(true);
        output.setOnClickListener(v -> {
            commandInput.requestFocus();
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                    .showSoftInput(commandInput, InputMethodManager.SHOW_IMPLICIT);
        });
        output.setPadding(0, dp(14), 0, dp(14));
        scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        // A plain terminal prompt: no card, border, or RUN button.
        inputRow = new LinearLayout(this);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(0, dp(5), 0, dp(5));

        TextView prompt = new TextView(this);
        prompt.setText("└─➜ ");
        prompt.setTextColor(GREEN);
        prompt.setTextSize(14);
        prompt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        inputRow.addView(prompt);

        commandInput = new EditText(this);
        commandInput.setSingleLine(true);
        commandInput.setTextColor(WHITE);
        commandInput.setHintTextColor(MUTED);
        commandInput.setHint("");
        commandInput.setTextSize(14);
        commandInput.setTypeface(Typeface.MONOSPACE);
        commandInput.setPadding(0, dp(5), 0, dp(5));
        commandInput.setBackgroundColor(Color.TRANSPARENT);
        commandInput.setSelectAllOnFocus(false);
        commandInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        commandInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        inputRow.addView(commandInput, new LinearLayout.LayoutParams(0, -2, 1f));

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(-1, -2);
        inputParams.topMargin = dp(6);
        output.addView(inputRow, inputParams);

        View.OnClickListener focusPrompt = v -> {
            commandInput.requestFocus();
            ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                    .showSoftInput(commandInput, InputMethodManager.SHOW_IMPLICIT);
        };
        // Tap anywhere on the terminal's non-action areas to bring up the keyboard.
        root.setOnClickListener(focusPrompt);
        top.setOnClickListener(focusPrompt);
        brand.setOnClickListener(focusPrompt);
        clockView.setOnClickListener(focusPrompt);
        subtitle.setOnClickListener(focusPrompt);
        divider.setOnClickListener(focusPrompt);
        scroll.setOnClickListener(focusPrompt);
        output.setOnClickListener(focusPrompt);
        prompt.setOnClickListener(focusPrompt);
        inputRow.setOnClickListener(focusPrompt);

        commandInput.setOnEditorActionListener((v, actionId, event) -> {
            executeInput();
            return true;
        });
        commandInput.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
                showPreviousCommand();
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                showNextCommand();
                return true;
            }
            return false;
        });
        setContentView(root);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.requestApplyInsets();
        }
    }

    private void printWelcome() {
        line("KOTAK SYSTEM  /  v0.2.0", GREEN, true);
        line("A terminal for your Android home screen.", MUTED, false);
        line("");
        line("Type 'help' to explore commands.", WHITE, false);
        line("Tip: use ↑ and ↓ to browse command history.", CYAN, false);
        line("");
        line(apps.size() + " launchable apps detected.", MUTED, false);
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
            if (!packageName.equals(getPackageName())) apps.add(new AppEntry(label, packageName));
        }
        Collections.sort(apps, Comparator.comparing(a -> a.label.toLowerCase(Locale.ROOT)));
    }

    private void showPreviousCommand() {
        if (history.isEmpty()) return;
        if (historyPosition > 0) historyPosition--;
        commandInput.setText(history.get(historyPosition));
        commandInput.setSelection(commandInput.length());
    }

    private void showNextCommand() {
        if (historyPosition < history.size() - 1) {
            historyPosition++;
            commandInput.setText(history.get(historyPosition));
        } else {
            historyPosition = history.size();
            commandInput.setText("");
        }
        commandInput.setSelection(commandInput.length());
    }

    private void executeInput() {
        String raw = commandInput.getText().toString().trim();
        commandInput.setText("");
        if (raw.isEmpty()) return;
        if (raw.equals("!!") && !history.isEmpty()) raw = history.get(history.size() - 1);
        history.add(raw);
        if (history.size() > 50) history.remove(0);
        historyPosition = history.size();

        line("└─➜ " + raw, GREEN, true);
        String[] parts = raw.split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT);
        String argument = parts.length > 1 ? parts[1].trim() : "";

        switch (command) {
            case "help":
                line("COMMANDS", CYAN, true);
                line("  help              show commands", MUTED, false);
                line("  apps              list all apps", MUTED, false);
                line("  find <text>       search installed apps", MUTED, false);
                line("  launch <app>      open an application", MUTED, false);
                line("  l <app>           launch shortcut", MUTED, false);
                line("  open <app>        launch shortcut", MUTED, false);
                line("  history           show recent commands", MUTED, false);
                line("  date              show date and time", MUTED, false);
                line("  info              show launcher info", MUTED, false);
                line("  refresh           rescan installed apps", MUTED, false);
                line("  clear             clear terminal output", MUTED, false);
                line("  !!                repeat last command", MUTED, false);
                break;
            case "apps":
                loadApps();
                line("APPLICATIONS  /  " + apps.size(), CYAN, true);
                for (AppEntry app : apps) addAppLine(app);
                break;
            case "find":
            case "search":
                findApps(argument);
                break;
            case "launch":
            case "l":
            case "open":
                if (argument.isEmpty()) line("Usage: " + command + " <app name>", Color.YELLOW, false);
                else launchApp(argument);
                break;
            case "history":
                if (history.isEmpty()) line("No command history.", MUTED, false);
                else {
                    line("RECENT COMMANDS", CYAN, true);
                    int start = Math.max(0, history.size() - 15);
                    for (int i = start; i < history.size(); i++) line("  " + (i + 1) + "  " + history.get(i), MUTED, false);
                }
                break;
            case "date":
                line(new SimpleDateFormat("EEEE, dd MMMM yyyy  •  HH:mm:ss", Locale.getDefault()).format(new Date()), WHITE, false);
                break;
            case "info":
                line("KOTAK Launcher v0.2.0", GREEN, true);
                line("Android terminal-style home screen", MUTED, false);
                line("Installed apps: " + apps.size(), MUTED, false);
                line("Command history: " + history.size() + " entries", MUTED, false);
                break;
            case "refresh":
                loadApps();
                line("App index refreshed. " + apps.size() + " apps found.", GREEN, false);
                break;
            case "clear":
                output.removeAllViews();
                output.addView(inputRow);
                break;
            default:
                line("Command not found: " + command, RED, false);
                line("Type 'help' to see available commands.", MUTED, false);
        }
        updateClock();
        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private void findApps(String query) {
        if (query.isEmpty()) {
            line("Usage: find <app name>", Color.YELLOW, false);
            return;
        }
        loadApps();
        String needle = query.toLowerCase(Locale.ROOT);
        int count = 0;
        for (AppEntry app : apps) {
            if (app.label.toLowerCase(Locale.ROOT).contains(needle)) {
                addAppLine(app);
                count++;
            }
        }
        line(count + " matching app(s). Tap a result to launch.", count > 0 ? GREEN : MUTED, false);
    }

    private void addAppLine(AppEntry app) {
        TextView view = new TextView(this);
        view.setText("  ›  " + app.label);
        view.setTextColor(WHITE);
        view.setTextSize(13);
        view.setTypeface(Typeface.MONOSPACE);
        view.setPadding(0, dp(5), 0, dp(5));
        view.setOnClickListener(v -> launchApp(app.label));
        output.addView(view, Math.max(0, output.getChildCount() - 1));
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
            line("App not found: " + requestedName, RED, false);
            line("Try 'find " + requestedName + "' or use 'apps'.", MUTED, false);
            return;
        }
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(match.packageName);
        if (launchIntent == null) {
            line("Cannot open " + match.label, RED, false);
            return;
        }
        line("Launching " + match.label + "...", GREEN, false);
        try {
            startActivity(launchIntent);
        } catch (Exception e) {
            line("Launch failed: " + e.getMessage(), RED, false);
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
        output.addView(view, Math.max(0, output.getChildCount() - 1));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
