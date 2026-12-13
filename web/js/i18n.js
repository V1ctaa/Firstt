/* GlobalCalc i18n resources.
 * Exposes LANGS and CURRENCIES as globals in the browser,
 * and as CommonJS exports when loaded in Node. */

var LANGS = {
  en: {
    code: 'en',
    name: 'English',
    decimalSep: '.',
    groupSep: ',',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'International Calculator',
      display: 'Display',
      history: 'History',
      clear: 'AC',
      backspace: 'Backspace',
      negate: '±',
      percent: '%',
      error: 'Cannot divide by zero'
    }
  },
  es: {
    code: 'es',
    name: 'Español',
    decimalSep: ',',
    groupSep: '.',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'Calculadora internacional',
      display: 'Pantalla',
      history: 'Historial',
      clear: 'AC',
      backspace: 'Borrar',
      negate: '±',
      percent: '%',
      error: 'No se puede dividir por cero'
    }
  },
  fr: {
    code: 'fr',
    name: 'Français',
    decimalSep: ',',
    groupSep: ' ',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'Calculatrice internationale',
      display: 'Écran',
      history: 'Historique',
      clear: 'AC',
      backspace: 'Effacer',
      negate: '±',
      percent: '%',
      error: 'Division par zéro impossible'
    }
  },
  de: {
    code: 'de',
    name: 'Deutsch',
    decimalSep: ',',
    groupSep: '.',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'Internationale Rechner',
      display: 'Anzeige',
      history: 'Verlauf',
      clear: 'AC',
      backspace: 'Löschen',
      negate: '±',
      percent: '%',
      error: 'Division durch Null nicht möglich'
    }
  },
  hi: {
    code: 'hi',
    name: 'हिन्दी',
    decimalSep: '.',
    groupSep: ',',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'अंतर्राष्ट्रीय कैलकुलेटर',
      display: 'प्रदर्शन',
      history: 'इतिहास',
      clear: 'AC',
      backspace: 'रद्द करें',
      negate: '±',
      percent: '%',
      error: 'शून्य से भाग देना असंभव है'
    }
  },
  ar: {
    code: 'ar',
    name: 'العربية',
    decimalSep: '٫',
    groupSep: '٬',
    strings: {
      title: 'GlobalCalc',
      subtitle: 'المحاسب العالمي',
      display: 'العرض',
      history: 'السجل',
      clear: 'AC',
      backspace: 'حذف',
      negate: '±',
      percent: '%',
      error: 'لا يمكن القسمة على صفر'
    }
  }
};

var CURRENCIES = [
  { code: 'USD', symbol: '$', name: 'US Dollar' },
  { code: 'EUR', symbol: '€', name: 'Euro' },
  { code: 'GBP', symbol: '£', name: 'British Pound' },
  { code: 'INR', symbol: '₹', name: 'Indian Rupee' },
  { code: 'JPY', symbol: '¥', name: 'Japanese Yen' },
  { code: 'BRL', symbol: 'R$', name: 'Brazilian Real' }
];

// Export for Node-based tests.
if (typeof module !== 'undefined' && module.exports) {
  module.exports = { LANGS: LANGS, CURRENCIES: CURRENCIES };
}
