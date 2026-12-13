/* GlobalCalc calculator engine.
 * Locale-aware arithmetic engine shared by the web UI.
 * Exposes Calculator as a global in the browser and via CommonJS in Node. */

var OP_TO_INTERNAL = { '+': '+', '-': '-', '×': '*', '÷': '/', '*': '*', '/': '/' };
var INTERNAL_TO_SYMBOL = { '+': '+', '-': '−', '*': '×', '/': '÷' };

function Calculator(locale) {
  this.locale = locale || { decimalSep: '.', groupSep: ',', strings: {} };
  this.current = '';
  this.stored = null;
  this.op = null;
  this.waiting = true;
  this.error = false;
}

Calculator.prototype.compute = function (a, op, b) {
  switch (op) {
    case '+': return a + b;
    case '-': return a - b;
    case '*': return a * b;
    case '/': if (b === 0) return null; return a / b;
    default: return null;
  }
};

Calculator.prototype.parse = function (str) {
  var sep = this.locale.decimalSep;
  var s = String(str == null ? '' : str);
  var out = [];
  for (var i = 0; i < s.length; i++) {
    var ch = s.charAt(i);
    if (ch >= '0' && ch <= '9') out.push(ch);
    else if (ch === sep) out.push(sep);
  }
  var joined = out.join('').split(sep).join('.');
  var val = parseFloat(joined);
  return isNaN(val) ? 0 : val;
};

Calculator.prototype.format = function (n) {
  if (typeof n !== 'number' || isNaN(n) || !isFinite(n)) {
    return 'Error';
  }
  var s = String(parseFloat(n.toPrecision(12)));
  if (s.indexOf('e') !== -1 || s.indexOf('E') !== -1) {
    // Exponential form: no grouping, keep as is.
    return s;
  }
  var neg = false;
  if (s.charAt(0) === '-') { neg = true; s = s.slice(1); }
  var intPart = s;
  var decPart = null;
  var dotIdx = s.indexOf('.');
  if (dotIdx !== -1) {
    intPart = s.slice(0, dotIdx);
    decPart = s.slice(dotIdx + 1);
  }
  intPart = intPart.replace(/\B(?=(\d{3})+(?!\d))/g, this.locale.groupSep);
  var out = intPart;
  if (decPart !== null && decPart.length > 0) {
    out += this.locale.decimalSep + decPart;
  }
  if (neg) out = '-' + out;
  return out;
};

Calculator.prototype.setError = function () {
  this.error = true;
  this.current = '';
  this.stored = null;
  this.op = null;
  this.waiting = true;
};

Calculator.prototype.clear = function () {
  this.current = '';
  this.stored = null;
  this.op = null;
  this.waiting = true;
  this.error = false;
};

Calculator.prototype.inputDigit = function (d) {
  if (this.error) this.clear();
  if (this.waiting) {
    this.current = d;
    this.waiting = false;
  } else {
    this.current += d;
  }
  return this;
};

Calculator.prototype.inputDecimal = function () {
  if (this.error) this.clear();
  if (this.waiting) {
    if (this.current === '') this.current = '0';
    if (this.current.indexOf(this.locale.decimalSep) === -1) {
      this.current += this.locale.decimalSep;
    }
    this.waiting = false;
  } else if (this.current.indexOf(this.locale.decimalSep) === -1) {
    this.current += this.locale.decimalSep;
  }
  return this;
};

Calculator.prototype.inputOperator = function (opSymbol) {
  if (this.error) this.clear();
  var op = OP_TO_INTERNAL[opSymbol];
  if (op === undefined) return this;
  if (!this.waiting) {
    var rhs = this.parse(this.current);
    if (this.op !== null) {
      var res = this.compute(this.stored, this.op, rhs);
      if (res === null) { this.setError(); return this; }
      this.stored = res;
    } else {
      this.stored = rhs;
    }
    this.current = '';
    this.op = op;
    this.waiting = true;
  } else {
    this.op = op;
  }
  return this;
};

Calculator.prototype.inputEquals = function () {
  if (this.error) this.clear();
  if (!this.waiting && this.op !== null) {
    var rhs = this.parse(this.current);
    var res = this.compute(this.stored, this.op, rhs);
    if (res === null) { this.setError(); return this; }
    this.current = this.format(res);
    this.stored = null;
    this.op = null;
    this.waiting = true;
  }
  return this;
};

Calculator.prototype.inputPercent = function () {
  if (this.error) this.clear();
  if (!this.waiting) {
    var v = this.parse(this.current);
    this.current = this.format(v / 100);
  }
  return this;
};

Calculator.prototype.inputNegate = function () {
  if (this.error) this.clear();
  if (!this.waiting) {
    var v = this.parse(this.current);
    this.current = this.format(-v);
  }
  return this;
};

Calculator.prototype.inputBackspace = function () {
  if (this.error) this.clear();
  if (!this.waiting) {
    this.current = this.current.slice(0, -1);
    if (this.current === '') {
      this.current = '0';
    }
  }
  return this;
};

Calculator.prototype.getExpression = function () {
  if (this.error) return '';
  if (this.op !== null) {
    var s = '';
    if (this.stored !== null) s += this.format(this.stored) + ' ';
    s += INTERNAL_TO_SYMBOL[this.op] + ' ';
    return s;
  }
  return '';
};

Calculator.prototype.getDisplay = function () {
  if (this.error) {
    if (this.locale && this.locale.strings && this.locale.strings.error) return this.locale.strings.error;
    return 'Error';
  }
  return this.current !== '' ? this.current : '0';
};

function createCalculator(locale) {
  return new Calculator(locale);
}

// Export for Node-based tests.
if (typeof module !== 'undefined' && module.exports) {
  module.exports = { Calculator: Calculator, createCalculator: createCalculator };
}
