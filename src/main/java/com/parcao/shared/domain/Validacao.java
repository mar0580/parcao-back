package com.parcao.shared.domain;

public final class Validacao {

    private Validacao() {
    }

    public static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DadoInvalidoException(campo + " é obrigatório");
        }
        return valor.trim();
    }

    public static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new DadoInvalidoException(campo + " deve ser maior que zero");
        }
        return valor;
    }

    public static int naoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new DadoInvalidoException(campo + " não pode ser negativo");
        }
        return valor;
    }

    public static Dinheiro naoNegativo(Dinheiro valor, String campo) {
        if (valor == null || valor.negativo()) {
            throw new DadoInvalidoException(campo + " não pode ser negativo");
        }
        return valor;
    }
}
