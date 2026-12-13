package main

import (
	"testing"
)

func TestEvaluate(t *testing.T) {
	cases := []struct {
		expr string
		want float64
	}{
		{"2+3", 5},
		{"2+3*4", 14},
		{"(2+3)*4", 20},
		{"10/4", 2.5},
		{"-3+5", 2},
		{"2*(3+4)", 14},
		{"1.5*2", 3},
		{"7-2-1", 4},
	}
	for _, c := range cases {
		got, err := Evaluate(c.expr)
		if err != nil {
			t.Errorf("Evaluate(%q) unexpected error: %v", c.expr, err)
			continue
		}
		if got != c.want {
			t.Errorf("Evaluate(%q) = %v, want %v", c.expr, got, c.want)
		}
	}
	if _, err := Evaluate("1/0"); err == nil {
		t.Errorf("Evaluate(1/0) expected error, got nil")
	}
}

func TestFormatNumber(t *testing.T) {
	en := locales["en"]
	if got := FormatNumber(1234567.5, en); got != "1,234,567.5" {
		t.Errorf("en format = %q", got)
	}
	es := locales["es"]
	if got := FormatNumber(3.5, es); got != "3,5" {
		t.Errorf("es format = %q", got)
	}
	ar := locales["ar"]
	if got := FormatNumber(1234.5, ar); got != "1\u066C234\u066B5" {
		t.Errorf("ar format = %q", got)
	}
}
