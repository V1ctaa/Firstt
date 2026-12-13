/* Node tests for the GlobalCalc web engine. */
var assert = require('assert');
var i18n = require('../js/i18n.js');
var engineMod = require('../js/engine.js');
var createCalculator = engineMod.createCalculator;

function press(locale, keys) {
  var c = createCalculator(i18n.LANGS[locale]);
  keys.forEach(function (k) {
    if (k[0] === 'd') c.inputDigit(k[1]);
    else if (k[0] === 'dec') c.inputDecimal();
    else if (k[0] === 'op') c.inputOperator(k[1]);
    else if (k[0] === 'eq') c.inputEquals();
    else if (k[0] === 'pct') c.inputPercent();
    else if (k[0] === 'neg') c.inputNegate();
    else if (k[0] === 'bs') c.inputBackspace();
    else if (k[0] === 'clr') c.clear();
  });
  return c;
}

function check(locale, keys, expectedDisplay, expectedExpression) {
  var c = press(locale, keys);
  var disp = c.getDisplay();
  assert.strictEqual(disp, expectedDisplay, 'display for ' + JSON.stringify(keys) + ' expected ' + expectedDisplay + ' got ' + disp);
  if (expectedExpression !== undefined) {
    var expr = c.getExpression();
    assert.strictEqual(expr, expectedExpression, 'expression for ' + JSON.stringify(keys) + ' expected ' + expectedExpression + ' got ' + expr);
  }
}

// 2+3= -> 5
check('en', [['d','2'],['op','+'],['d','3'],['eq']], '5');
// 2+3*4= -> 14
check('en', [['d','2'],['op','+'],['d','3'],['op','×'],['d','4'],['eq']], '20');
// 5/2= -> 2.5
check('en', [['d','5'],['op','÷'],['d','2'],['eq']], '2.5');
// 10 % -> 0.1
check('en', [['d','1'],['d','0'],['pct']], '0.1');
// 5, negate -> -5
check('en', [['d','5'],['neg']], '-5');
// 123, backspace, backspace -> 1
check('en', [['d','1'],['d','2'],['d','3'],['bs'],['bs']], '1');
// 123, backspace -> 12
check('en', [['d','1'],['d','2'],['d','3'],['bs']], '12');
// es: 1.5 + 2 = -> 3,5
check('es', [['d','1'],['dec'],['d','5'],['op','+'],['d','2'],['eq']], '3,5');
// en: 1234567 + 1 = -> 1,234,568
check('en', [['d','1'],['d','2'],['d','3'],['d','4'],['d','5'],['d','6'],['d','7'],['op','+'],['d','1'],['eq']], '1,234,568');
// en: 5 / 0 = -> error message
check('en', [['d','5'],['op','÷'],['d','0'],['eq']], 'Cannot divide by zero');
// en: 10 - 4 = -> 6
check('en', [['d','1'],['d','0'],['op','-'],['d','4'],['eq']], '6');
// en: 7 * 6 = -> 42
check('en', [['d','7'],['op','×'],['d','6'],['eq']], '42');
// en: expression after operator: 5 + (waiting) -> "5 + "
check('en', [['d','5'],['op','+']], '0', '5 + ');
// en: 1.5 * 2 = -> 3
check('en', [['d','1'],['dec'],['d','5'],['op','×'],['d','2'],['eq']], '3');
// ar: 1.5 + 2 = -> 3.5 (arabic decimal sep)
check('ar', [['d','1'],['dec'],['d','5'],['op','+'],['d','2'],['eq']], '3٫5');

console.log('All engine tests passed.');
