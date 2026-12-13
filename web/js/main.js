/* GlobalCalc web UI wiring. */

(function () {
  var engine = null;
  var currentLocale = null;
  var APP_VERSION = '1.0.0';

  function checkForUpdate() {
    try {
      fetch('/version.json')
        .then(function (r) { return r.json(); })
        .then(function (data) {
          if (data && data.version && data.version !== APP_VERSION) {
            $('updateBanner').style.display = 'flex';
            $('updateBannerText').textContent =
              'Update available (v' + APP_VERSION + ' → v' + data.version + '). Reload to update.';
            var reloadBtn = $('updateReloadBtn');
            reloadBtn.onclick = function () { location.reload(); };
          }
        })
        .catch(function () {});
    } catch (e) {
      // fetch/version.json unavailable (e.g., file://) — ignore
    }
  }

  function $(id) { return document.getElementById(id); }

  function refreshDisplay() {
    var expr = engine.getExpression();
    var disp = engine.getDisplay();
    $('expression').textContent = expr;
    $('displayValue').textContent = disp;
  }

  function updateStrings() {
    var l = currentLocale;
    $('appTitle').textContent = l.strings.title;
    $('subtitle').textContent = l.strings.subtitle;
    $('displayCaption').textContent = l.strings.display;
    $('btnClear').textContent = l.strings.clear;
    $('btnBackspace').textContent = l.strings.backspace;
    $('btnNegate').textContent = l.strings.negate;
    $('btnPercent').textContent = l.strings.percent;
    $('btnDivide').textContent = '÷';
    $('btnMultiply').textContent = '×';
    $('btnSubtract').textContent = '−';
    $('btnAdd').textContent = '+';
    $('btnEquals').textContent = '=';
    $('btnDecimal').textContent = currentLocale.decimalSep;
  }

  function bindButtons() {
    var buttons = document.querySelectorAll('.btn');
    for (var i = 0; i < buttons.length; i++) {
      (function (btn) {
        btn.addEventListener('click', function () {
          var action = btn.getAttribute('data-action');
          if (action === 'digit') {
            engine.inputDigit(btn.getAttribute('data-value'));
          } else if (action === 'decimal') {
            engine.inputDecimal();
          } else if (action === 'op') {
            engine.inputOperator(btn.getAttribute('data-op'));
          } else if (action === 'equals') {
            engine.inputEquals();
          } else if (action === 'percent') {
            engine.inputPercent();
          } else if (action === 'negate') {
            engine.inputNegate();
          } else if (action === 'backspace') {
            engine.inputBackspace();
          } else if (action === 'clear') {
            engine.clear();
          }
          refreshDisplay();
        });
      })(buttons[i]);
    }
  }

  function init() {
    var langSelect = $('langSelect');
    var currencySelect = $('currencySelect');

    currentLocale = LANGS.en;
    engine = createCalculator(currentLocale);

    var currency = null;
    for (var i = 0; i < CURRENCIES.length; i++) {
      if (CURRENCIES[i].code === 'USD') { currency = CURRENCIES[i]; break; }
    }
    $('currencySymbol').textContent = currency ? currency.symbol : '';

    updateStrings();
    refreshDisplay();
    bindButtons();
    checkForUpdate();

    langSelect.addEventListener('change', function () {
      currentLocale = LANGS[this.value];
      engine.locale = currentLocale;
      updateStrings();
      refreshDisplay();
    });

    currencySelect.addEventListener('change', function () {
      for (var i = 0; i < CURRENCIES.length; i++) {
        if (CURRENCIES[i].code === this.value) {
          $('currencySymbol').textContent = CURRENCIES[i].symbol;
          break;
        }
      }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
