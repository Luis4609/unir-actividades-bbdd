package org.luis.software.telescopio.objeto;

/**
 * Clase Cliente.java
 */
class Cliente {
    public static void main(String[] args) {
        // Inicialización para la variante de objetos
        LocalizadorAcutal lAcutal = new LocalizadorAcutal();
        LocalizadorMesonesio locM = new AdaptadorAcutalesAMesonesias(lAcutal);

        // Llamadas requeridas por el main del enunciado
        locM.ubicarGranulos();
        locM.ubicarPlanares();
        locM.ubicarSemicuantos();
    }
}
