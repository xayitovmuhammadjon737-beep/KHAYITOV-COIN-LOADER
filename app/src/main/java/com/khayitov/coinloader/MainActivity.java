package com.khayitov.coinloader;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private static final String PREFS = "coin_loader_settings";
    private EditText amountInput, packageInput;
    private Switch infiniteSwitch;
    private TextView balanceText, statusText;
    private SharedPreferences prefs;

    private final int bg = Color.rgb(10,16,31);
    private final int panel = Color.rgb(27,38,60);
    private final int blue = Color.rgb(40,115,255);

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        buildUI();
        loadSettings();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22,28,22,28);
        scroll.addView(root);

        root.addView(text("KHAYITOV",27,Color.WHITE,true));

        TextView subtitle = text(
            "COIN LOADER  •  TEST TOOL v1.0",
            12,0xFF8FA9D8,true
        );
        root.addView(subtitle);

        addGap(root,24);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20,20,20,20);
        card.setBackground(shape(panel,22));

        card.addView(text("TEST BALANCE",12,0xFF9FB4D8,true));

        balanceText = text("0",36,Color.WHITE,true);
        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1,-2);
        bp.topMargin = 8;
        card.addView(balanceText,bp);
        root.addView(card);

        addGap(root,22);
        root.addView(text("Tanga miqdori",16,Color.WHITE,true));

        amountInput = new EditText(this);
        amountInput.setSingleLine(true);
        amountInput.setInputType(2);
        amountInput.setTextColor(Color.WHITE);
        amountInput.setHintTextColor(0xFF8192B0);
        amountInput.setHint("Masalan: 99999999");
        amountInput.setPadding(16,12,16,12);
        amountInput.setBackground(shape(panel,14));

        root.addView(amountInput,
            new LinearLayout.LayoutParams(-1,56));

        addGap(root,16);

        infiniteSwitch = new Switch(this);
        infiniteSwitch.setText("CHEKSIZ TEST REJIMI");
        infiniteSwitch.setTextColor(Color.WHITE);
        infiniteSwitch.setTextSize(15);
        root.addView(infiniteSwitch);

        infiniteSwitch.setOnCheckedChangeListener(
            (button, checked) -> updateBalance()
        );

        addGap(root,22);
        root.addView(text(
            "O‘zingning ilovang paketi",
            16,Color.WHITE,true
        ));

        packageInput = new EditText(this);
        packageInput.setSingleLine(true);
        packageInput.setTextColor(Color.WHITE);
        packageInput.setHintTextColor(0xFF8192B0);
        packageInput.setHint("com.khayitov.mygame");
        packageInput.setPadding(16,12,16,12);
        packageInput.setBackground(shape(panel,14));

        root.addView(packageInput,
            new LinearLayout.LayoutParams(-1,56));

        addGap(root,22);

        Button save = button("SAQLASH",blue);
        root.addView(save);
        save.setOnClickListener(v -> saveSettings());

        addGap(root,10);

        Button export = button(
            "TEST JSON'NI ULASHISH",0xFF243B61
        );
        root.addView(export);
        export.setOnClickListener(v -> exportConfig());

        addGap(root,10);

        Button reset = button(
            "QAYTA TIKLASH",0xFF354052
        );
        root.addView(reset);

        reset.setOnClickListener(v -> {
            amountInput.setText("0");
            infiniteSwitch.setChecked(false);
            packageInput.setText("");
            saveSettings();
        });

        statusText = text(
            "Faqat o‘zing yaratgan ilovalarning test konfiguratsiyasi uchun.",
            12,0xFF9FB4D8,false
        );

        addGap(root,20);
        root.addView(statusText);

        setContentView(scroll);
    }

    private void addGap(LinearLayout root,int height) {
        Space s = new Space(this);
        root.addView(s,
            new LinearLayout.LayoutParams(1,height));
    }

    private Button button(String label,int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(shape(color,15));
        b.setPadding(12,8,12,8);
        b.setLayoutParams(
            new LinearLayout.LayoutParams(-1,54)
        );
        return b;
    }

    private long getAmount() {
        try {
            return Math.max(0,
                Long.parseLong(
                    amountInput.getText().toString().trim()
                )
            );
        } catch(Exception e) {
            return 0;
        }
    }

    private void loadSettings() {
        amountInput.setText(
            String.valueOf(prefs.getLong("amount",99999999L))
        );

        infiniteSwitch.setChecked(
            prefs.getBoolean("infinite",false)
        );

        packageInput.setText(
            prefs.getString("package","")
        );

        updateBalance();
    }

    private void saveSettings() {
        prefs.edit()
            .putLong("amount",getAmount())
            .putBoolean("infinite",infiniteSwitch.isChecked())
            .putString("package",
                packageInput.getText().toString().trim())
            .apply();

        updateBalance();
        statusText.setText("Sozlamalar saqlandi.");
    }

    private void updateBalance() {
        balanceText.setText(
            infiniteSwitch.isChecked()
            ? "∞"
            : String.format(
                java.util.Locale.US,
                "%,d",getAmount()
            )
        );
    }

    private void exportConfig() {
        try {
            JSONObject json = new JSONObject();

            json.put("app_package",
                packageInput.getText().toString().trim());

            json.put("test_mode",true);
            json.put("infinite_coins",
                infiniteSwitch.isChecked());

            json.put("coin_balance",getAmount());
            json.put("currency_name","coins");

            String data = json.toString(2);

            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("application/json");
            send.putExtra(Intent.EXTRA_SUBJECT,
                "KHAYITOV Coin Loader test config");
            send.putExtra(Intent.EXTRA_TEXT,data);

            startActivity(Intent.createChooser(
                send,"Test konfiguratsiyasini ulashish"
            ));

            statusText.setText(
                "Test konfiguratsiyasi tayyor."
            );

        } catch(Exception e) {
            statusText.setText(
                "JSON xatoligi: "+e.getMessage()
            );
        }
    }
}
