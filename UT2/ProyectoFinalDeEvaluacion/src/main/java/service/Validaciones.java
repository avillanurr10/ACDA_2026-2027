package service;

import java.math.BigDecimal;

final class Validaciones {
    private static final BigDecimal MAX_IMPORTE = new BigDecimal("99999999.99");

    private Validaciones() {
    }

    static void textoObligatorio(String texto, String campo, int longitudMaxima) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
        if (texto.length() > longitudMaxima) {
            throw new IllegalArgumentException(campo + " admite hasta " + longitudMaxima + " caracteres.");
        }
    }

    static void importe(BigDecimal importe, String campo) {
        if (importe == null || importe.signum() <= 0
                || importe.compareTo(MAX_IMPORTE) > 0 || importe.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(campo + " debe estar entre 0,01 y 99.999.999,99 €, con hasta dos decimales.");
        }
    }
}
