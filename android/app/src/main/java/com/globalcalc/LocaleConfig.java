package com.globalcalc;

public class LocaleConfig {
  public final String code;
  public final String decimalSep;
  public final String groupSep;

  private LocaleConfig(String code, String decimalSep, String groupSep) {
    this.code = code;
    this.decimalSep = decimalSep;
    this.groupSep = groupSep;
  }

  public static LocaleConfig fromCode(String code) {
    switch (code) {
      case "es": return new LocaleConfig("es", ",", ".");
      case "fr": return new LocaleConfig("fr", ",", " ");
      case "de": return new LocaleConfig("de", ",", ".");
      case "hi": return new LocaleConfig("hi", ".", ",");
      case "ar": return new LocaleConfig("ar", "\u066B", "\u066C");
      default: return new LocaleConfig("en", ".", ",");
    }
  }
}
