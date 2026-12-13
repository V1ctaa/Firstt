package main

import (
	"flag"
	"fmt"
	"io"
	"os"
	"strings"
)

func main() {
	lang := flag.String("lang", "en", "language code: en, es, fr, de, hi, ar")
	currency := flag.String("currency", "USD", "currency code: USD, EUR, GBP, INR, JPY, BRL")
	flag.Parse()

	loc, ok := locales[*lang]
	if !ok {
		fmt.Fprintf(os.Stderr, "unknown language: %s\n", *lang)
		os.Exit(1)
	}
	if _, ok := currencySymbols[*currency]; !ok {
		fmt.Fprintf(os.Stderr, "unknown currency: %s\n", *currency)
		os.Exit(1)
	}

	var exprs []string
	if flag.NArg() > 0 {
		exprs = flag.Args()
	} else {
		data, err := io.ReadAll(os.Stdin)
		if err != nil {
			fmt.Fprintln(os.Stderr, "read error:", err)
			os.Exit(1)
		}
		for _, line := range strings.Split(string(data), "\n") {
			line = strings.TrimSpace(line)
			if line != "" {
				exprs = append(exprs, line)
			}
		}
	}
	for _, e := range exprs {
		v, err := Evaluate(e)
		if err != nil {
			fmt.Println("Error:", err)
			continue
		}
		res := FormatNumber(v, loc)
		if sym, ok := currencySymbols[*currency]; ok {
			fmt.Println(sym + " " + res)
		} else {
			fmt.Println(res)
		}
	}
}
