package model;

import java.time.LocalDate;

public class Parcela {

    private int numeroDaParcela;
    private double valor;
    private LocalDate dataDeVencimento;
    private boolean paga;

    public Parcela(int numero, double valor, LocalDate dataDeVencimento, boolean paga) {
        this.numeroDaParcela = numero;
        this.valor = valor;
        this.dataDeVencimento = dataDeVencimento;
        this.paga = paga;
    }

    public int getNUmeroDeParcelas() {
        return numeroDaParcela;
    }
    public void setNumeroDeParcelas(int numeroDeParcelas) {
        this.numeroDaParcela = numeroDeParcelas;
    }
    public double getValor() {
        return valor;
    }
    public void setValor(double valor) {
        this.valor = valor;
    }
    public LocalDate getDataDeVencimento() {
        return dataDeVencimento;
    }
    public void setDataDeVencimento(LocalDate dataDeVencimento) {
        this.dataDeVencimento = dataDeVencimento;
    }
}

