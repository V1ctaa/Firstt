package com.globalcalc;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
  private CalcEngine engine;
  private TextView expressionView;
  private TextView displayView;
  private String currentLang = "en";
  private String currentCurrency = "$";

  private static final String[] LANG_CODES = {"en", "es", "fr", "de", "hi", "ar"};
  private static final int[] LANG_BUTTON_IDS = {
      R.id.langBtnEn, R.id.langBtnEs, R.id.langBtnFr, R.id.langBtnDe, R.id.langBtnHi, R.id.langBtnAr
  };
  private static final String[] CURRENCY_SYMBOLS = {"$", "\u20AC", "\u00A3", "\u20B9", "\u00A5", "R$"};
  private static final int[] CURRENCY_BUTTON_IDS = {
      R.id.curBtnUSD, R.id.curBtnEUR, R.id.curBtnGBP, R.id.curBtnINR, R.id.curBtnJPY, R.id.curBtnBRL
  };

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);
    expressionView = findViewById(R.id.expressionText);
    displayView = findViewById(R.id.displayText);
    displayView.setText("");
    TextView caption = findViewById(R.id.displayCaption);
    caption.setText(getString(R.string.display_caption));
    engine = new CalcEngine(LocaleConfig.fromCode(currentLang));
    bindKeypad();
    bindLanguageButtons();
    bindCurrencyButtons();
    updateLanguageButtonLabels();
    updateViews();
    checkForUpdate();
  }

  private static final String UPDATE_CHECK_URL =
      "https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@v1.0.1/updates.json";

  private void checkForUpdate() {
    new Thread(new Runnable() {
      @Override
      public void run() {
        try {
          URL url = new URL(UPDATE_CHECK_URL);
          HttpURLConnection conn = (HttpURLConnection) url.openConnection();
          conn.setConnectTimeout(8000);
          conn.setReadTimeout(8000);
          conn.setInstanceFollowRedirects(true);
          InputStream in = conn.getInputStream();
          JSONObject obj = new JSONObject(readStream(in));
          int remoteCode = obj.getInt("versionCode");
          int localCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
          if (remoteCode > localCode) {
            final String version = obj.getString("version");
            final String apkUrl = obj.getString("apkUrl");
            runOnUiThread(new Runnable() {
              @Override
              public void run() {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle(getString(R.string.update_available))
                    .setMessage(getString(R.string.update_available_msg, version))
                    .setPositiveButton(R.string.update, new DialogInterface.OnClickListener() {
                      @Override
                      public void onClick(DialogInterface dialog, int which) {
                        downloadAndInstall(apkUrl);
                      }
                    })
                    .setNegativeButton(getString(R.string.later), null)
                    .show();
              }
            });
          }
        } catch (Exception e) {
          // update check failed — ignore
        }
      }
    }).start();
  }

  private static String readStream(InputStream in) throws Exception {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    int b;
    while ((b = in.read()) != -1) {
      out.write(b);
    }
    return out.toString("UTF-8");
  }

  private void downloadAndInstall(final String apkUrl) {
    new Thread(new Runnable() {
      @Override
      public void run() {
        try {
          URL url = new URL(apkUrl);
          HttpURLConnection conn = (HttpURLConnection) url.openConnection();
          conn.setConnectTimeout(15000);
          conn.setReadTimeout(15000);
          File apkFile = new File(getCacheDir(), "update.apk");
          try (OutputStream os = new FileOutputStream(apkFile)) {
            InputStream in = conn.getInputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
              os.write(buf, 0, n);
            }
          }
          runOnUiThread(new Runnable() {
            @Override
            public void run() {
              Intent intent = new Intent(Intent.ACTION_VIEW);
              intent.setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive");
              startActivity(intent);
            }
          });
        } catch (Exception e) {
          // download failed — ignore
        }
      }
    }).start();
  }

  private void bindSimple(final int id, final String action) {
    Button b = findViewById(id);
    b.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        apply(action);
        updateViews();
      }
    });
  }

  private void bindDigit(final int id, final String d) {
    Button b = findViewById(id);
    b.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        engine.inputDigit(d);
        updateViews();
      }
    });
  }

  private void bindOperator(final int id, final String symbol) {
    Button b = findViewById(id);
    b.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        engine.inputOperator(symbol);
        updateViews();
      }
    });
  }

  private void bindKeypad() {
    bindSimple(R.id.btnClear, "clear");
    bindSimple(R.id.btnBackspace, "backspace");
    bindSimple(R.id.btnNegate, "negate");
    bindSimple(R.id.btnPercent, "percent");
    bindDigit(R.id.btn7, "7");
    bindDigit(R.id.btn8, "8");
    bindDigit(R.id.btn9, "9");
    bindOperator(R.id.btnDivide, "\u00F7");
    bindDigit(R.id.btn4, "4");
    bindDigit(R.id.btn5, "5");
    bindDigit(R.id.btn6, "6");
    bindOperator(R.id.btnMultiply, "\u00D7");
    bindDigit(R.id.btn1, "1");
    bindDigit(R.id.btn2, "2");
    bindDigit(R.id.btn3, "3");
    bindOperator(R.id.btnSubtract, "\u2212");
    bindSimple(R.id.btnDecimal, "decimal");
    bindDigit(R.id.btn0, "0");
    bindOperator(R.id.btnAdd, "+");
    bindSimple(R.id.btnEquals, "equals");
  }

  private void apply(String action) {
    if (action.equals("clear")) {
      engine.clear();
    } else if (action.equals("backspace")) {
      engine.inputBackspace();
    } else if (action.equals("negate")) {
      engine.inputNegate();
    } else if (action.equals("percent")) {
      engine.inputPercent();
    } else if (action.equals("equals")) {
      engine.inputEquals();
    } else if (action.equals("decimal")) {
      engine.inputDecimal();
    } else {
      engine.inputOperator(action);
    }
  }

  private void bindLanguageButtons() {
    for (int i = 0; i < LANG_CODES.length; i++) {
      final int idx = i;
      Button b = findViewById(LANG_BUTTON_IDS[idx]);
      b.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          currentLang = LANG_CODES[idx];
          engine = new CalcEngine(LocaleConfig.fromCode(currentLang));
          updateLanguageButtonLabels();
          updateViews();
        }
      });
    }
  }

  private void updateLanguageButtonLabels() {
    for (int i = 0; i < LANG_CODES.length; i++) {
      Button langBtn = findViewById(LANG_BUTTON_IDS[i]);
      langBtn.setText(getString(R.string.label_en + i));
    }
  }

  private void bindCurrencyButtons() {
    for (int i = 0; i < CURRENCY_SYMBOLS.length; i++) {
      final int idx = i;
      Button b = findViewById(CURRENCY_BUTTON_IDS[idx]);
      b.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          currentCurrency = CURRENCY_SYMBOLS[idx];
          updateViews();
        }
      });
    }
  }

  private void updateViews() {
    String expr = engine.getExpression();
    String disp;
    if (engine.isError()) {
      disp = getString(R.string.error_divide_by_zero);
    } else {
      disp = engine.getDisplay();
    }
    expressionView.setText(expr);
    displayView.setText(currentCurrency + " " + disp);
  }
}
