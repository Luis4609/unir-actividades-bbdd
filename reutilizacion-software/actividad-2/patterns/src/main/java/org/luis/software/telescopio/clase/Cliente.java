package org.luis.software.telescopio.clase;

/**
 * Clase Cliente.java
 */
class Cliente {
    public static void main(String[] args) {
        // En la variante de clases, el adaptador se instancia directamente
        LocalizadorMesonesio locM = new AdaptadorAcutalesAMesonesias();

        // Llamadas requeridas por el main del enunciado
        locM.ubicarGranulos();
        locM.ubicarPlanares();
        locM.ubicarSemicuantos();
    }
}
