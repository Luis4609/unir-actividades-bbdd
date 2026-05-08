package org.luis.software.telescopio.objeto;

/**
 * Ejercicio 1: Adaptador basado en Objetos (Composición)
 */
class AdaptadorAcutalesAMesonesias implements LocalizadorMesonesio {
    private LocalizadorAcutal localizador;

    public AdaptadorAcutalesAMesonesias(LocalizadorAcutal localizador) {
        this.localizador = localizador;
    }

    @Override
    public void ubicarGranulos() {
        System.out.println("Localizador Mesonesio: inicio de ubicación de granulos ==========>");
        localizador.ajustarAlfas();
        System.out.println("Localizador Mesonesio: Ajuste de los parámetros alfas ajustados para completar los gránulos");
        System.out.println("<========== Localizador Mesonesio: fin de ubicación de granulos");
    }

    @Override
    public void ubicarPlanares() {
        System.out.println("Localizador Mesonesio: inicio de ubicación de planares ==========>");
        localizador.ajustarGammas();
        System.out.println("Localizador Mesonesio: Ajuste de los parámetros gammas ajustados para completar las planares con alfas");
        localizador.ajustarAlfas();
        System.out.println("<========== Localizador Mesonesio: fin de ubicación de planares");
    }

    @Override
    public void ubicarSemicuantos() {
        System.out.println("Localizador Mesonesio: inicio de ubicación de semicuantos ==========>");
        localizador.ajustarGammas();
        System.out.println("Localizador Mesonesio: Ajuste de los parámetros gammas ajustados para completar los semicuantos");
        System.out.println("<========== Localizador Mesonesio: Fin de ubicando de semicuantos");
    }
}
