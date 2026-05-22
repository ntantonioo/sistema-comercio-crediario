package model;

import java.time.LocalDate;

public class Parcela {

    private int numeroDeParcela;
    private double valor;
    private LocalDate dataDeVencimento;
    private boolean paga;

    public Parcela(int numero, double valor, LocalDate dataDeVencimento, boolean paga) {
        this.numeroDeParcela = numero;
        this.valor = valor;
        this.dataDeVencimento = dataDeVencimento;
        this.paga = paga;
    }

    public int getNumeroDeParcela() {
        return numeroDeParcela;
    }
    public void setNumeroDeParcelas(int numeroDeParcela) {
        this.numeroDeParcela = numeroDeParcela;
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
    public boolean isPaga() {
        return paga;
    }
    public void setPaga(boolean paga) {
        this.paga = paga;
    }
}

