package com.globalcalc;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.HashMap;
import java.util.Map;

/**
 * Locale-aware calculator engine.
 * Semantics match the web engine (web/js/engine.js):
 *  - digits append to the current entry
 *  - binary operators chain immediately (left to right)
 *  - "=" evaluates the pending operation
 *  - "%" divides the current entry by 100
 *  - "±" negates the current entry
 *  - "⌫" removes the last character of the current entry
 *  - "AC" resets everything
 */
public class CalcEngine {
  private static final Map<String, String> OP_TO_INTERNAL = new HashMap<>();
  private static final Map<String, String> INTERNAL_TO_SYMBOL = new HashMap<>();

  static {
    OP_TO_INTERNAL.put("+", "+");
    OP_TO_INTERNAL.put("-", "-");
    OP_TO_INTERNAL.put("×", "*");
    OP_TO_INTERNAL.put("÷", "/");
    OP_TO_INTERNAL.put("*", "*");
    OP_TO_INTERNAL.put("/", "/");
    INTERNAL_TO_SYMBOL.put("+", "+");
    INTERNAL_TO_SYMBOL.put("-", "−");
    INTERNAL_TO_SYMBOL.put("*", "×");
    INTERNAL_TO_SYMBOL.put("/", "÷");
  }

  private final LocaleConfig locale;
  private String current = "";
  private Double stored = null;
  private String op = null;
  private boolean waiting = true;
  private boolean error = false;

  public CalcEngine(LocaleConfig locale) {
    this.locale = locale;
  }

  public boolean isError() {
    return error;
  }

  public void clear() {
    current = "";
    stored = null;
    op = null;
    waiting = true;
    error = false;
  }

  private void setError() {
    error = true;
    current = "";
    stored = null;
    op = null;
    waiting = true;
  }

  private void resetIfError() {
    if (error) {
      current = "";
      stored = null;
      op = null;
      waiting = true;
      error = false;
    }
  }

  public void inputDigit(String d) {
    resetIfError();
    if (waiting) {
      current = d;
      waiting = false;
    } else {
      current += d;
    }
  }

  public void inputDecimal() {
    resetIfError();
    if (waiting) {
      if (current.isEmpty()) current = "0";
      if (current.indexOf(locale.decimalSep) == -1) current += locale.decimalSep;
      waiting = false;
    } else if (current.indexOf(locale.decimalSep) == -1) {
      current += locale.decimalSep;
    }
  }

  public void inputOperator(String symbol) {
    resetIfError();
    String op = OP_TO_INTERNAL.get(symbol);
    if (op == null) return;
    if (!waiting) {
      double rhs = parse(current);
      if (this.op != null) {
        Double res = compute(this.stored, this.op, rhs);
        if (res == null) { setError(); return; }
        this.stored = res;
      } else {
        this.stored = rhs;
      }
      current = "";
      this.op = op;
      waiting = true;
    } else {
      this.op = op;
    }
  }

  public void inputEquals() {
    resetIfError();
    if (!waiting && op != null) {
      double rhs = parse(current);
      Double res = compute(this.stored, this.op, rhs);
      if (res == null) { setError(); return; }
      current = format(res);
      stored = null;
      op = null;
      waiting = true;
    }
  }

  public void inputPercent() {
    resetIfError();
    if (!waiting) {
      double v = parse(current);
      current = format(v / 100);
    }
  }

  public void inputNegate() {
    resetIfError();
    if (!waiting) {
      double v = parse(current);
      current = format(-v);
    }
  }

  public void inputBackspace() {
    resetIfError();
    if (!waiting) {
      current = current.substring(0, current.length() - 1);
      if (current.isEmpty()) current = "0";
    }
  }

  public Double compute(double a, String op, double b) {
    switch (op) {
      case "+": return a + b;
      case "-": return a - b;
      case "*": return a * b;
      case "/":
        if (b == 0) return null;
        return a / b;
      default: return null;
    }
  }

  public double parse(String str) {
    String s = str == null ? "" : str;
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < s.length(); i++) {
      char ch = s.charAt(i);
      if (ch >= '0' && ch <= '9') out.append(ch);
      else if (ch == locale.decimalSep.charAt(0)) out.append('.');
    }
    try {
      return Double.parseDouble(out.toString());
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  public String format(double n) {
    if (Double.isNaN(n) || Double.isInfinite(n)) return "Error";
    BigDecimal bd;
    try {
      bd = new BigDecimal(Double.toString(n));
    } catch (NumberFormatException e) {
      return "Error";
    }
    bd = bd.round(new MathContext(12));
    String s = bd.toPlainString();
    if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
    boolean neg = s.startsWith("-");
    if (neg) s = s.substring(1);
    String intPart = s;
    String decPart = null;
    int dot = s.indexOf('.');
    if (dot >= 0) {
      intPart = s.substring(0, dot);
      decPart = s.substring(dot + 1);
    }
    String grouped = groupDigits(intPart, locale.groupSep);
    StringBuilder sb = new StringBuilder();
    if (neg) sb.append('-');
    sb.append(grouped);
    if (decPart != null && !decPart.isEmpty()) {
      sb.append(locale.decimalSep);
      sb.append(decPart);
    }
    return sb.toString();
  }

  private String groupDigits(String intPart, String groupSep) {
    int n = intPart.length();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < n; i++) {
      sb.append(intPart.charAt(i));
      if (i + 1 < n && (n - (i + 1)) % 3 == 0) {
        sb.append(groupSep);
      }
    }
    return sb.toString();
  }

  public String getExpression() {
    if (error) return "";
    if (op != null) {
      StringBuilder sb = new StringBuilder();
      if (stored != null) {
        sb.append(format(stored.doubleValue())).append(' ');
      }
      sb.append(INTERNAL_TO_SYMBOL.get(op)).append(' ');
      return sb.toString();
    }
    return "";
  }

  public String getDisplay() {
    if (error) return "Error";
    return current.isEmpty() ? "0" : current;
  }
}
