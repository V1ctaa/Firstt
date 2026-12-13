/* Minimal DOM stub test for the web UI wiring (main.js). */
var assert = require('assert');
var i18n = require('../js/i18n.js');
var engineMod = require('../js/engine.js');

global.LANGS = i18n.LANGS;
global.CURRENCIES = i18n.CURRENCIES;
global.createCalculator = engineMod.createCalculator;

var els = {};
function el(id) {
  if (!els[id]) {
    els[id] = {
      id: id,
      textContent: '',
      value: 'en',
      attrs: {},
      listeners: {},
      addEventListener: function (ev, fn) { this.listeners[ev] = fn; },
      getAttribute: function (a) { return this.attrs[a]; }
    };
  }
  return els[id];
}

var buttonIds = ['btnClear', 'btnBackspace', 'btnNegate', 'btnPercent', 'btnDivide',
  'btn7', 'btn8', 'btn9', 'btnMultiply', 'btn4', 'btn5', 'btn6', 'btnSubtract',
  'btn1', 'btn2', 'btn3', 'btnDecimal', 'btn0', 'btnAdd', 'btnEquals'];

var allButtons = [];
buttonIds.forEach(function (id) {
  var b = el(id);
  b.attrs['data-action'] = id === 'btnClear' ? 'clear'
    : id === 'btnBackspace' ? 'backspace'
    : id === 'btnNegate' ? 'negate'
    : id === 'btnPercent' ? 'percent'
    : id === 'btnEquals' ? 'equals'
    : id === 'btnDecimal' ? 'decimal'
    : (id === 'btnDivide' || id === 'btnMultiply' || id === 'btnSubtract' || id === 'btnAdd')
      ? 'op' : 'digit';
  if (b.attrs['data-action'] === 'digit') b.attrs['data-value'] = id.charAt(id.length - 1);
  if (b.attrs['data-action'] === 'op') {
    b.attrs['data-op'] = id === 'btnDivide' ? '÷' : id === 'btnMultiply' ? '×' : id === 'btnSubtract' ? '-' : '+';
  }
  allButtons.push(b);
});

['appTitle', 'subtitle', 'displayCaption', 'expression', 'displayValue', 'currencySymbol',
 'langSelect', 'currencySelect'].forEach(function (id) { el(id); });

global.document = {
  readyState: 'complete',
  getElementById: function (id) { return el(id); },
  querySelectorAll: function (sel) { return sel === '.btn' ? allButtons : []; }
};

require('../js/main.js');

function click(id) {
  var b = el(id);
  b.listeners.click();
}
function display() {
  return el('displayValue').textContent;
}
function expression() {
  return el('expression').textContent;
}

// 2+3= -> 5
click('btn2'); click('btnAdd'); click('btn3'); click('btnEquals');
assert.strictEqual(display(), '5', '2+3=');

// clear then 1234567+1= -> 1,234,568
click('btnClear');
['1','2','3','4','5','6','7'].forEach(function (d) { click('btn' + d); });
click('btnAdd'); click('btn1'); click('btnEquals');
assert.strictEqual(display(), '1,234,568', '1234567+1=');

// language switch to Spanish: decimal button label becomes ','
el('langSelect').value = 'es';
el('langSelect').listeners.change.call(el('langSelect'));
assert.strictEqual(el('btnDecimal').textContent, ',', 'decimal label for es');
click('btn1'); click('btnDecimal'); click('btn5'); click('btnAdd'); click('btn2'); click('btnEquals');
assert.strictEqual(display(), '3,5', 'es 1,5+2=');

console.log('All UI tests passed.');
