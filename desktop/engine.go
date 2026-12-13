package main

import (
	"errors"
	"math"
	"strconv"
	"strings"
)

// Locale describes number formatting for one language.
type Locale struct {
	Code       string
	DecimalSep rune
	GroupSep   string
}

var locales = map[string]Locale{
	"en": {"en", '.', ","},
	"es": {"es", ',', "."},
	"fr": {"fr", ',', " "},
	"de": {"de", ',', "."},
	"hi": {"hi", '.', ","},
	"ar": {"ar", '٫', "٬"},
}

// Currency symbol lookup.
var currencySymbols = map[string]string{
	"USD": "$",
	"EUR": "€",
	"GBP": "£",
	"INR": "₹",
	"JPY": "¥",
	"BRL": "R$",
}

// decimalSeparatorSet reports whether r may act as a decimal separator.
func isDecimalSeparator(r rune) bool {
	return r == '.' || r == ',' || r == '٫' || r == '·' || r == '،' || r == '‧'
}

type tokenKind int

const (
	tokNumber tokenKind = iota
	tokOp
	tokLParen
	tokRParen
)

type token struct {
	kind tokenKind
	num  float64
	op   string
}

func tokenize(s string) ([]token, error) {
	var tokens []token
	i := 0
	for i < len(s) {
		c := s[i]
		switch {
		case c == ' ' || c == '\t' || c == '\n' || c == '\r':
			i++
		case c >= '0' && c <= '9':
			start := i
			sepSeen := false
			for i < len(s) {
				c := s[i]
				if c >= '0' && c <= '9' {
					i++
					continue
				}
				if !sepSeen && isDecimalSeparator(rune(c)) {
					sepSeen = true
					i++
					continue
				}
				break
			}
			numStr := s[start:i]
			var sb strings.Builder
			seenSep := false
			for _, r := range numStr {
				if r >= '0' && r <= '9' {
					sb.WriteByte(byte(r))
					continue
				}
				if !seenSep {
					seenSep = true
					sb.WriteByte('.')
				}
			}
			v, err := strconv.ParseFloat(sb.String(), 64)
			if err != nil {
				return nil, err
			}
			tokens = append(tokens, token{kind: tokNumber, num: v})
		case c == '+' || c == '-' || c == '*' || c == '/' || c == '×' || c == '÷':
			op := "+"
			if c == '-' {
				op = "-"
			} else if c == '*' || c == '×' {
				op = "*"
			} else if c == '/' || c == '÷' {
				op = "/"
			}
			tokens = append(tokens, token{kind: tokOp, op: op})
			i++
		case c == '(':
			tokens = append(tokens, token{kind: tokLParen})
			i++
		case c == ')':
			tokens = append(tokens, token{kind: tokRParen})
			i++
		default:
			return nil, errors.New("unexpected character: " + string(c))
		}
	}
	return tokens, nil
}

type parser struct {
	tokens []token
	pos    int
}

func (p *parser) peek() (token, bool) {
	if p.pos >= len(p.tokens) {
		return token{}, false
	}
	return p.tokens[p.pos], true
}

func (p *parser) next() token {
	t := p.tokens[p.pos]
	p.pos++
	return t
}

func (p *parser) parseExpr() (float64, error) {
	v, err := p.parseTerm()
	if err != nil {
		return 0, err
	}
	for {
		t, ok := p.peek()
		if !ok || t.kind != tokOp || (t.op != "+" && t.op != "-") {
			return v, nil
		}
		p.next()
		rhs, err := p.parseTerm()
		if err != nil {
			return 0, err
		}
		if t.op == "+" {
			v += rhs
		} else {
			v -= rhs
		}
	}
}

func (p *parser) parseTerm() (float64, error) {
	v, err := p.parseFactor()
	if err != nil {
		return 0, err
	}
	for {
		t, ok := p.peek()
		if !ok || t.kind != tokOp || (t.op != "*" && t.op != "/") {
			return v, nil
		}
		p.next()
		rhs, err := p.parseFactor()
		if err != nil {
			return 0, err
		}
		if t.op == "*" {
			v *= rhs
		} else {
			if rhs == 0 {
				return 0, errors.New("division by zero")
			}
			v /= rhs
		}
	}
}

func (p *parser) parseFactor() (float64, error) {
	t, ok := p.peek()
	if !ok {
		return 0, errors.New("unexpected end of expression")
	}
	if t.kind == tokOp && t.op == "-" {
		p.next()
		v, err := p.parseFactor()
		if err != nil {
			return 0, err
		}
		return -v, nil
	}
	if t.kind == tokOp && t.op == "+" {
		p.next()
		return p.parseFactor()
	}
	if t.kind == tokLParen {
		p.next()
		v, err := p.parseExpr()
		if err != nil {
			return 0, err
		}
		t2, ok2 := p.peek()
		if !ok2 || t2.kind != tokRParen {
			return 0, errors.New("missing closing parenthesis")
		}
		p.next()
		return v, nil
	}
	if t.kind == tokNumber {
		p.next()
		return t.num, nil
	}
	return 0, errors.New("syntax error")
}

// Evaluate parses and evaluates an arithmetic expression with standard precedence.
func Evaluate(expr string) (float64, error) {
	tokens, err := tokenize(expr)
	if err != nil {
		return 0, err
	}
	p := &parser{tokens: tokens}
	v, err := p.parseExpr()
	if err != nil {
		return 0, err
	}
	if _, ok := p.peek(); ok {
		return 0, errors.New("unexpected token")
	}
	return v, nil
}

// FormatNumber formats v using the locale rules (grouping and decimal separator).
func FormatNumber(v float64, loc Locale) string {
	if math.IsNaN(v) || math.IsInf(v, 0) {
		return "Error"
	}
	s := strconv.FormatFloat(v, 'f', -1, 64)
	if strings.Contains(s, ".") {
		s = strings.TrimRight(s, "0")
		s = strings.TrimRight(s, ".")
	}
	neg := strings.HasPrefix(s, "-")
	if neg {
		s = s[1:]
	}
	intPart := s
	decPart := ""
	if strings.Contains(s, ".") {
		parts := strings.SplitN(s, ".", 2)
		intPart = parts[0]
		decPart = parts[1]
	}
	out := groupDigits(intPart, loc.GroupSep)
	if neg {
		out = "-" + out
	}
	if decPart != "" {
		out += string(loc.DecimalSep) + decPart
	}
	return out
}

func groupDigits(intPart, groupSep string) string {
	var sb strings.Builder
	n := len(intPart)
	for i := 0; i < n; i++ {
		sb.WriteByte(intPart[i])
		if i+1 < n && (n-(i+1))%3 == 0 {
			sb.WriteString(groupSep)
		}
	}
	return sb.String()
}
