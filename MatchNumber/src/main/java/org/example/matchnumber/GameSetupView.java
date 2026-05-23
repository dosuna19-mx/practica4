package org.example.matchnumber;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * Clase GameSetupView
 * Pantalla inicial donde el jugador configura las dimensiones
 * del tablero antes de comenzar la partida.
 *
 * Aplica las dimensiones mínimas: 4 renglones, 10 columnas.
 * Las dimensiones máximas están limitadas para que el tablero
 * quepa en pantalla.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 02 2026
 */
public class GameSetupView {

    // Dimensiones máximas permitidas
    private static final int MAX_RENGLONES = 10;
    private static final int MAX_COLUMNAS  = 20;

    private Stage stage;

    // ─────────────────────────────────────────
    //  PALETA DE COLORES
    // ─────────────────────────────────────────
    private static final String FONDO_OSCURO    = "#0d1b2a";  // azul marino profundo
    private static final String FONDO_PANEL     = "#1b2a3b";  // pizarra oscuro
    private static final String AZUL_ACENTO     = "#2e6da4";  // azul royal
    private static final String AZUL_CLARO      = "#4a9fd4";  // azul cielo
    private static final String TEXTO_PRIMARIO  = "#e8edf2";  // blanco suave
    private static final String TEXTO_SECUNDARIO= "#8ca0b3";  // gris azulado
    private static final String COLOR_BORDE     = "#2a3f55";  // borde sutil

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    /**
     * Crea la pantalla de configuración asociada al Stage principal.
     *
     * @param stage el Stage principal de la aplicación
     */
    public GameSetupView(Stage stage) {
        this.stage = stage;
    }


    // ─────────────────────────────────────────
    //  CONSTRUCCIÓN Y VISUALIZACIÓN
    // ─────────────────────────────────────────

    /**
     * Construye la escena completa y la muestra en el Stage.
     * Punto de entrada principal de esta clase.
     */
    public void mostrar() {
        VBox raiz = construirRaiz();
        Scene escena = new Scene(raiz, 480, 520);
        stage.setScene(escena);
        stage.show();
    }

    /**
     * Construye el contenedor raíz con el encabezado y el panel central.
     *
     * @return VBox raíz con todos los elementos de la pantalla
     */
    private VBox construirRaiz() {
        VBox raiz = new VBox(0);
        raiz.setStyle("-fx-background-color: " + FONDO_OSCURO + ";");
        raiz.setAlignment(Pos.TOP_CENTER);

        VBox encabezado = construirEncabezado();
        VBox panel      = construirPanel();

        raiz.getChildren().addAll(encabezado, panel);
        return raiz;
    }

    /**
     * Construye el encabezado superior con el título del juego,
     * una línea decorativa y el subtítulo con la regla principal.
     *
     * @return VBox con los elementos del encabezado
     */
    private VBox construirEncabezado() {
        VBox encabezado = new VBox(8);
        encabezado.setAlignment(Pos.CENTER);
        encabezado.setPadding(new Insets(48, 32, 32, 32));

        Label titulo = new Label("THE MATCH NUMBER");
        titulo.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";" +
                        "-fx-letter-spacing: 4px;"
        );

        Rectangle linea = new Rectangle(200, 1);
        linea.setFill(Color.web(AZUL_ACENTO));

        Label subtitulo = new Label("Encuentra pares iguales o que sumen 10");
        subtitulo.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-style: italic;"
        );

        encabezado.getChildren().addAll(titulo, linea, subtitulo);
        return encabezado;
    }

    /**
     * Construye el panel central con los selectores de dimensiones
     * y el botón para iniciar la partida.
     * Extrae los Spinners directamente de los VBox para leer
     * sus valores al presionar el botón.
     *
     * @return VBox con todos los controles de configuración
     */
    private VBox construirPanel() {
        VBox panel = new VBox(28);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(40, 48, 40, 48));
        panel.setMaxWidth(360);
        panel.setStyle(
                "-fx-background-color: " + FONDO_PANEL + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + COLOR_BORDE + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-width: 1;"
        );

        Label etiquetaConfig = new Label("CONFIGURACIÓN DEL TABLERO");
        etiquetaConfig.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-letter-spacing: 2px;"
        );

        // ── Selector de renglones ────────────────────
        VBox cajasRenglones = construirCampoSpinner(
                "Renglones",
                "Mínimo: " + MatchNumber.MIN_RENGLONES,
                MatchNumber.MIN_RENGLONES, MAX_RENGLONES
        );

        // ── Selector de columnas ─────────────────────
        VBox cajasColumnas = construirCampoSpinner(
                "Columnas",
                "Mínimo: " + MatchNumber.MIN_COLUMNAS,
                MatchNumber.MIN_COLUMNAS, MAX_COLUMNAS
        );

        // Extraer Spinners para leer sus valores al iniciar
        Spinner<Integer> spinnerRenglones = (Spinner<Integer>) cajasRenglones.getChildren().get(1);
        Spinner<Integer> spinnerColumnas  = (Spinner<Integer>) cajasColumnas.getChildren().get(1);

        // ── Línea divisora ───────────────────────────
        Rectangle divisor = new Rectangle(260, 1);
        divisor.setFill(Color.web(COLOR_BORDE));

        // ── Botón iniciar ────────────────────────────
        Button botonIniciar = new Button("INICIAR JUEGO");
        botonIniciar.setPrefWidth(260);
        botonIniciar.setPrefHeight(44);
        botonIniciar.setStyle(construirEstiloBoton(false));

        botonIniciar.setOnMouseEntered(e ->
                botonIniciar.setStyle(construirEstiloBoton(true)));
        botonIniciar.setOnMouseExited(e ->
                botonIniciar.setStyle(construirEstiloBoton(false)));

        botonIniciar.setOnAction(e -> {
            int renglones = spinnerRenglones.getValue();
            int columnas  = spinnerColumnas.getValue();
            iniciarJuego(renglones, columnas);
        });

        panel.getChildren().addAll(
                etiquetaConfig,
                cajasRenglones,
                cajasColumnas,
                divisor,
                botonIniciar
        );

        return panel;
    }

    /**
     * Construye un campo de entrada con etiqueta, Spinner y texto de ayuda.
     * El Spinner está configurado con los valores mínimo, máximo e inicial.
     *
     * @param etiquetaTexto texto de la etiqueta superior
     * @param ayuda         texto de ayuda mostrado debajo del Spinner
     * @param min           valor mínimo del Spinner
     * @param max           valor máximo del Spinner
     * @return VBox con etiqueta, Spinner y texto de ayuda
     */
    private VBox construirCampoSpinner(String etiquetaTexto, String ayuda, int min, int max) {
        VBox caja = new VBox(6);
        caja.setAlignment(Pos.CENTER_LEFT);

        Label etiqueta = new Label(etiquetaTexto.toUpperCase());
        etiqueta.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-letter-spacing: 1px;"
        );

        Spinner<Integer> spinner = new Spinner<>();
        SpinnerValueFactory<Integer> fabrica =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, min);
        spinner.setValueFactory(fabrica);
        spinner.setPrefWidth(260);
        spinner.setPrefHeight(40);
        spinner.setEditable(true);
        spinner.setStyle(
                "-fx-background-color: " + FONDO_OSCURO + ";" +
                        "-fx-border-color: " + COLOR_BORDE + ";" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";"
        );

        Label textoAyuda = new Label(ayuda);
        textoAyuda.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-font-style: italic;"
        );

        caja.getChildren().addAll(etiqueta, spinner, textoAyuda);
        return caja;
    }

    /**
     * Devuelve el estilo CSS del botón iniciar según si está
     * siendo señalado por el cursor o no.
     *
     * @param señalado true si el cursor está sobre el botón
     * @return cadena de estilo CSS
     */
    private String construirEstiloBoton(boolean señalado) {
        String fondo = señalado ? AZUL_CLARO : AZUL_ACENTO;
        return
                "-fx-background-color: " + fondo + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 13px;" +
                        "-fx-letter-spacing: 2px;" +
                        "-fx-cursor: hand;";
    }

    /**
     * Crea el juego con las dimensiones elegidas, crea el Controlador
     * y le pide que muestre la pantalla de juego.
     *
     * @param renglones número de renglones elegido por el jugador
     * @param columnas  número de columnas elegido por el jugador
     */
    private void iniciarJuego(int renglones, int columnas) {
        // 1. Crear el modelo
        MatchNumber juego = new MatchNumber(renglones, columnas);

        // 2. Crear el controlador
        Controlador controlador = new Controlador(juego);
        controlador.setEscenario(this.stage); // Asegúrate que en Controlador se llame setEscenario

        // 3. Crear la vista pasándole el controlador
        VistaJuego vistaPrincipal = new VistaJuego(this.stage, juego, controlador);

        // 4. Vincular la vista al controlador
        controlador.setVista(vistaPrincipal);

        // 5. Mostrar la interfaz
        vistaPrincipal.mostrar();
    }
}