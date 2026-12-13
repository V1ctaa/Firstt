package com.globalcalc;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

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
