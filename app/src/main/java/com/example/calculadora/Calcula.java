package com.example.calculadora;

import java.util.Deque;
import java.util.LinkedList;
import java.util.function.BiFunction;

public class Calcula {

    public static final int MODO_EDITANDO = 0;
    public static final int MODO_EXIBINDO = 1;
    public static final int MODO_ERRO = 2;

    private int modo = MODO_EXIBINDO;
    private double numero = 0.0;
    private Deque<Double> operandos = new LinkedList<>();

    // variáveis financeiras essenciais
    private double PV = 0.0;
    private double FV = 0.0;
    private double taxa = 0.0;      // i (em decimal, ex: 0.003 para 0.3%)
    private double periodos = 0.0;  // n

    /* ---------- getters / setters ---------- */
    public int getModo() { return modo; }
    public void setModo(int modo) { this.modo = modo; }

    public double getNumero() { return numero; }
    public void setNumero(double numero) {
        this.numero = numero;
        this.modo = MODO_EDITANDO;
    }

    public Deque<Double> getOperandos() { return operandos; }

    // financeiros
    public void setPV(double pv){ this.PV = pv; }
    public double getPV(){ return PV; }

    public void setFV(double fv){ this.FV = fv; }
    public double getFV(){ return FV; }

    public void setTaxa(double taxa){ this.taxa = taxa; }
    public double getTaxa(){ return taxa; }

    public void setPeriodos(double periodos){ this.periodos = periodos; }
    public double getPeriodos(){ return periodos; }

    /* ---------- RPN / pilha ---------- */
    public void enter() {
        if (modo == MODO_ERRO) {
            // se estava em erro, resetamos para exibição com 0
            modo = MODO_EXIBINDO;
            return;
        }
        if (modo == MODO_EDITANDO) {
            operandos.push(numero);
            modo = MODO_EXIBINDO;
        }
    }

    protected void executarOperacao(BiFunction<Double, Double, Double> operacao) {
        // garante que o valor em edição seja empilhado
        if (modo == MODO_EDITANDO) enter();

        double op1 = operandos.isEmpty() ? 0.0 : operandos.pollFirst();
        double op2 = operandos.isEmpty() ? 0.0 : operandos.pollFirst();

        double resultado = operacao.apply(op1, op2);
        numero = resultado;
        operandos.push(resultado);
        modo = MODO_EXIBINDO;
    }

    public void soma() {
        executarOperacao((a, b) -> b + a);
    }

    public void subtracao() {
        executarOperacao((a, b) -> b - a);
    }

    public void multiplicacao() {
        executarOperacao((a, b) -> b * a);
    }

    public void divisao() {
        // garantir empilhamento se estava editando
        if (modo == MODO_EDITANDO) enter();

        double topo = operandos.peek() == null ? 0.0 : operandos.peek();
        if (topo == 0.0) {
            modo = MODO_ERRO;
            return;
        }
        executarOperacao((a, b) -> b / a);
    }

    /* ---------- Juros compostos (essenciais) ----------
       Fórmula: FV = PV * (1 + i)^n
    */

    public double calcularFV() {
        if (periodos == 0.0) return PV;
        return PV * Math.pow(1.0 + taxa, periodos);
    }

    public double calcularPV() {
        if (periodos == 0.0) return FV;
        return FV / Math.pow(1.0 + taxa, periodos);
    }

    public double calcularPeriodos() {
        // n = ln(FV / PV) / ln(1 + i)
        if (taxa == 0.0 || PV == 0.0) {
            modo = MODO_ERRO;
            return 0.0;
        }
        return Math.log(FV / PV) / Math.log(1.0 + taxa);
    }

    public double calcularTaxa() {
        // i = (FV / PV)^(1/n) - 1
        if (periodos == 0.0 || PV == 0.0) {
            modo = MODO_ERRO;
            return 0.0;
        }
        return Math.pow(FV / PV, 1.0 / periodos) - 1.0;
    }

    public void limparTudo() {
        operandos.clear();
        numero = 0.0;
        modo = MODO_EXIBINDO;
        PV = FV = taxa = periodos = 0.0;
    }
}
