package com.pereira.pereiraplugin.util;

import java.util.Locale;

/** Funções auxiliares de formatação e conversão. */
public final class FormatUtil {

    private FormatUtil() {
    }

    /** Formata uma coordenada com uma casa decimal, sempre com ponto. */
    public static String coord(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    /** Converte texto em float, retornando o valor padrão se for inválido ou não finito. */
    public static float parseFloat(String text, float fallback) {
        try {
            float value = Float.parseFloat(text);
            return Float.isFinite(value) ? value : fallback;
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
