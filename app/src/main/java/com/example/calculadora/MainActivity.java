package com.example.calculadora;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView txtResultado;
    private StringBuilder entradaAtual = new StringBuilder();
    private Calcula calcula = new Calcula();

    private Button btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btnDecimal;
    private Button btnEnter, btnApaga, btnLimpar;
    private Button btnSoma, btnSubtrai, btnMultiplica, btnDividir;
    private Button btnPV, btnFV, btnI, btnN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtResultado = findViewById(R.id.txt_resultado);

        // números
        btn0 = findViewById(R.id.btn_0);
        btn1 = findViewById(R.id.btn_1);
        btn2 = findViewById(R.id.btn_2);
        btn3 = findViewById(R.id.btn_3);
        btn4 = findViewById(R.id.btn_4);
        btn5 = findViewById(R.id.btn_5);
        btn6 = findViewById(R.id.btn_6);
        btn7 = findViewById(R.id.btn_7);
        btn8 = findViewById(R.id.btn_8);
        btn9 = findViewById(R.id.btn_9);
        btnDecimal = findViewById(R.id.btn_decimal);

        // funções
        btnEnter = findViewById(R.id.btn_enter);
        btnApaga = findViewById(R.id.btn_apaga);
        btnLimpar = findViewById(R.id.btn_limpar);

        // operadores
        btnSoma = findViewById(R.id.btn_soma);
        btnSubtrai = findViewById(R.id.btn_subtrai);
        btnMultiplica = findViewById(R.id.btn_multiplica);
        btnDividir = findViewById(R.id.btn_dividir);

        // financeiros
        btnPV = findViewById(R.id.btn_pv);
        btnFV = findViewById(R.id.btn_fv);
        btnI = findViewById(R.id.btn_i);
        btnN = findViewById(R.id.btn_n);

        // listeners números
        View.OnClickListener numListener = v -> {
            String s = ((Button) v).getText().toString(); //pega o nr que está no texto do botão
            // evita vários zeros à esquerda indesejados
            if (entradaAtual.length() == 1 && entradaAtual.charAt(0) == '0' && !".".equals(s)) {
                entradaAtual.setLength(0);
            }
            entradaAtual.append(s);
            txtResultado.setText(entradaAtual.toString());
            txtResultado.setTextColor(Color.BLACK);
            calcula.setModo(Calcula.MODO_EDITANDO);
        };

        btn0.setOnClickListener(numListener);
        btn1.setOnClickListener(numListener);
        btn2.setOnClickListener(numListener);
        btn3.setOnClickListener(numListener);
        btn4.setOnClickListener(numListener);
        btn5.setOnClickListener(numListener);
        btn6.setOnClickListener(numListener);
        btn7.setOnClickListener(numListener);
        btn8.setOnClickListener(numListener);
        btn9.setOnClickListener(numListener);

        btnDecimal.setOnClickListener(v -> {
            if (entradaAtual.indexOf(".") >= 0) return; // já tem decimal
            if (entradaAtual.length() == 0) entradaAtual.append("0");
            entradaAtual.append(".");
            txtResultado.setText(entradaAtual.toString());
            calcula.setModo(Calcula.MODO_EDITANDO);
        });

        // ENTER -> empilha valor
        btnEnter.setOnClickListener(v -> {
            double valor = parseEntradaOuZero();
            calcula.setNumero(valor);
            calcula.enter();
            entradaAtual.setLength(0);
            // mostra topo de pilha
            if (!calcula.getOperandos().isEmpty()) {
                txtResultado.setText(formatDouble(calcula.getOperandos().peek()));
            } else {
                txtResultado.setText(formatDouble(valor));
            }
            txtResultado.setTextColor(Color.rgb(1,200,10)); // destaque
        });

        // BACKSPACE
        btnApaga.setOnClickListener(v -> {
            if (entradaAtual.length() > 0) {
                entradaAtual.deleteCharAt(entradaAtual.length() - 1);
                txtResultado.setText(entradaAtual.length() == 0 ? "0" : entradaAtual.toString());
            } else {
                // se nada em edição, remove topo da pilha (comportamento prático)
                if (!calcula.getOperandos().isEmpty()) {
                    calcula.getOperandos().pop();
                    txtResultado.setText(
                            calcula.getOperandos().isEmpty() ? "0" : formatDouble(calcula.getOperandos().peek())
                    );
                } else {
                    txtResultado.setText("0");
                }
            }
            txtResultado.setTextColor(Color.BLACK);
        });

        // LIMPAR TUDO
        btnLimpar.setOnClickListener(v -> {
            entradaAtual.setLength(0);
            calcula.limparTudo();
            txtResultado.setText("0");
            txtResultado.setTextColor(Color.BLACK);
        });

        // OPERADORES RPN (sempre empilha o valor em edição antes)
        btnSoma.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                calcula.setNumero(parseEntradaOuZero());
                calcula.enter();
                entradaAtual.setLength(0);
            }
            calcula.soma();
            mostraTopoOuErro();
        });

        btnSubtrai.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                calcula.setNumero(parseEntradaOuZero());
                calcula.enter();
                entradaAtual.setLength(0);
            }
            calcula.subtracao();
            mostraTopoOuErro();
        });

        btnMultiplica.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                calcula.setNumero(parseEntradaOuZero());
                calcula.enter();
                entradaAtual.setLength(0);
            }
            calcula.multiplicacao();
            mostraTopoOuErro();
        });

        btnDividir.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                calcula.setNumero(parseEntradaOuZero());
                calcula.enter();
                entradaAtual.setLength(0);
            }
            calcula.divisao();
            mostraTopoOuErro();
        });

        /* ---------- FINANCEIROS ---------- */

        btnPV.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                double val = parseEntradaOuZero();
                calcula.setPV(val);
                entradaAtual.setLength(0);
                txtResultado.setText("0");
                calcula.setModo(Calcula.MODO_EXIBINDO);
            } else {
                double resultado = calcula.calcularPV();
                if (calcula.getModo() == Calcula.MODO_ERRO) {
                    mostraErro();
                } else {
                    calcula.setPV(resultado); // guarda
                    txtResultado.setText(formatDouble(resultado));
                }
            }
        });

        btnFV.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                double val = parseEntradaOuZero();
                calcula.setFV(val);
                entradaAtual.setLength(0);
                txtResultado.setText("0");
                calcula.setModo(Calcula.MODO_EXIBINDO);
            } else {
                double resultado = calcula.calcularFV();
                if (calcula.getModo() == Calcula.MODO_ERRO) {
                    mostraErro();
                } else {
                    calcula.setFV(resultado);
                    txtResultado.setText(formatDouble(resultado));
                }
            }
        });

        btnI.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                double val = parseEntradaOuZero();
                // converte de porcentagem escrita (ex: 0.3) para decimal (0.003)
                calcula.setTaxa(val / 100.0);
                entradaAtual.setLength(0);
                txtResultado.setText("0");
                calcula.setModo(Calcula.MODO_EXIBINDO);
            } else {
                double taxaCalculada = calcula.calcularTaxa();
                if (calcula.getModo() == Calcula.MODO_ERRO) {
                    mostraErro();
                } else {
                    calcula.setTaxa(taxaCalculada);
                    txtResultado.setText(formatDouble(taxaCalculada * 100.0) + " %");
                }
            }
        });

        btnN.setOnClickListener(v -> {
            if (calcula.getModo() == Calcula.MODO_EDITANDO) {
                double val = parseEntradaOuZero();
                calcula.setPeriodos(val);
                entradaAtual.setLength(0);
                txtResultado.setText("0");
                calcula.setModo(Calcula.MODO_EXIBINDO);
            } else {
                double nCalculado = calcula.calcularPeriodos();
                if (calcula.getModo() == Calcula.MODO_ERRO) {
                    mostraErro();
                } else {
                    calcula.setPeriodos(nCalculado);
                    txtResultado.setText(formatDouble(nCalculado));
                }
            }
        });

        // mostra 0 inicialmente
        txtResultado.setText("0");
    }

    /* ---------- Helpers ---------- */

    private double parseEntradaOuZero(){
        if (entradaAtual.length() == 0) return 0.0;
        try {
            double v = Double.parseDouble(entradaAtual.toString());
            entradaAtual.setLength(0);
            return v;
        } catch (NumberFormatException ex) {
            entradaAtual.setLength(0);
            return 0.0;
        }
    }

    private void mostraTopoOuErro(){
        if (calcula.getModo() == Calcula.MODO_ERRO) {
            mostraErro();
            return;
        }
        if (!calcula.getOperandos().isEmpty()) {
            txtResultado.setText(formatDouble(calcula.getOperandos().peek()));
        } else {
            txtResultado.setText("0");
        }
        txtResultado.setTextColor(Color.rgb(1,200,10));
    }

    private void mostraErro(){
        txtResultado.setText("ERRO");
        txtResultado.setTextColor(Color.RED);
    }

    private String formatDouble(double v){
        if (Double.isNaN(v) || Double.isInfinite(v)) return "ERRO";
        String s = String.format(Locale.US, "%.10f", v);
        s = s.replaceAll("\\.?0+$", "");
        if (s.length() == 0) return "0";
        return s;
    }
}

