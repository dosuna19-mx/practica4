package org.example.matchnumber;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/**
 * VistaJuego
 * Construye y muestra la pantalla principal del juego.
 * Responsable únicamente del diseño y el estado visual —
 * no maneja la lógica del juego ni el procesamiento de clics.
 *
 * El Controlador conecta las referencias de los Nodos a sus
 * botones correspondientes a través de los eventos de clic.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 01 2026
 */
public class VistaJuego {

    // ─────────────────────────────────────────
    //  PALETA DE COLORES
    // ─────────────────────────────────────────
    static final String FONDO_OSCURO      = "#0d1b2a";
    static final String FONDO_PANEL       = "#1b2a3b";
    static final String FONDO_CELDA       = "#162032";
    static final String ACENTO_AZUL       = "#2e6da4";
    static final String ACENTO_CLARO      = "#4a9fd4";
    static final String ACENTO_SELECCION  = "#1a4a7a";   // celda seleccionada
    static final String ACENTO_PISTA      = "#1d6b4a";   // resaltado de pista (verde azulado)
    static final String ACENTO_INVALIDO   = "#7a2020";   // selección inválida (rojo oscuro)
    static final String TEXTO_PRIMARIO    = "#e8edf2";
    static final String TEXTO_SECUNDARIO  = "#8ca0b3";
    static final String COLOR_BORDE       = "#2a3f55";
    static final String BORDE_ACTIVO      = "#4a9fd4";

    // Dimensiones de la celda
    private static final int TAMANO_CELDA = 52;
    private static final int ESPACIO_CELDA = 4;

    // ─────────────────────────────────────────
    //  ATRIBUTOS
    // ─────────────────────────────────────────
    private Stage escenario;
    private MatchNumber juego;
    private Controlador controlador;

    // Referencias de la UI actualizadas durante el juego
    private Label etiquetaPuntaje;
    private Label etiquetaPendientes;
    private GridPane cuadricula;
    private Button botonAgregarRenglon;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    public VistaJuego(Stage escenario, MatchNumber juego, Controlador controlador) {
        this.escenario   = escenario;
        this.juego       = juego;
        this.controlador = controlador;
    }

    // ─────────────────────────────────────────
    //  CONSTRUCCIÓN Y EXHIBICIÓN
    // ─────────────────────────────────────────

    /**
     * Construye la escena completa y la muestra en el escenario.
     */
    public void mostrar() {
        VBox raiz = new VBox(0);
        raiz.setStyle("-fx-background-color: " + FONDO_OSCURO + ";");

        // ── Barra superior ──────────────────────────
        HBox barraSuperior = crearBarraSuperior();

        // ── Barra de estadísticas ────────────────────
        HBox barraStats = crearBarraEstadisticas();

        // ── Divisor ──────────────────────────────────
        Rectangle divisor = new Rectangle();
        divisor.setHeight(1);
        divisor.setFill(Color.web(COLOR_BORDE));
        divisor.widthProperty().bind(raiz.widthProperty());

        // ── Cuadrícula del tablero ───────────────────
        cuadricula = crearCuadricula();

        VBox contenedorTablero = new VBox(cuadricula);
        contenedorTablero.setAlignment(Pos.CENTER);
        contenedorTablero.setPadding(new Insets(24));
        VBox.setVgrow(contenedorTablero, Priority.ALWAYS);

        raiz.getChildren().addAll(barraSuperior, barraStats, divisor, contenedorTablero);

        // Calcular tamaño de ventana basado en dimensiones del tablero
        int anchoTablero = juego.getTablero().getColumnas() * (TAMANO_CELDA + ESPACIO_CELDA) + 48;
        int altoTablero  = juego.getTablero().getRenglones()    * (TAMANO_CELDA + ESPACIO_CELDA) + 160;
        int anchoEscena  = Math.max(anchoTablero, 520);
        int altoEscena   = Math.max(altoTablero, 400);

        Scene escena = new Scene(raiz, anchoEscena, altoEscena);
        escenario.setScene(escena);
        escenario.show();
    }

    // ─────────────────────────────────────────
    //  BARRA SUPERIOR
    // ─────────────────────────────────────────

    private HBox crearBarraSuperior() {
        HBox barra = new HBox(12);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(16, 20, 16, 20));
        barra.setStyle("-fx-background-color: " + FONDO_PANEL + ";");

        Label titulo = new Label("THE MATCH NUMBER");
        titulo.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";" +
                        "-fx-letter-spacing: 2px;"
        );

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        // NUEVO: Botón para agregar renglón
        Button botonAgregarRenglon = crearBotonAccion("+ FILA", false);
        Button botonUndo  = crearBotonAccion("DESHACER", false);
        Button botonPista = crearBotonAccion("PISTA", false);
        Button botonMenu  = crearBotonAccion("MENÚ", false);

        botonAgregarRenglon.setOnAction(e -> controlador.alSolicitarAgregarRenglon());
        botonUndo.setOnAction(e -> controlador.alSolicitarUndo());
        botonPista.setOnAction(e -> controlador.alSolicitarPista());
        botonMenu.setOnAction(e -> controlador.alSolicitarMenu());

        // ✨ Deshabilitar el botón si ya todos los renglones son visibles
        botonAgregarRenglon.setDisable(juego.getTablero().todosLosRenglonesVisibles());

        barra.getChildren().addAll(titulo, espaciador, botonAgregarRenglon, botonUndo, botonPista, botonMenu);
        return barra;
    }

    // ─────────────────────────────────────────
    //  BARRA DE ESTADÍSTICAS
    // ─────────────────────────────────────────

    private HBox crearBarraEstadisticas() {
        HBox barra = new HBox(0);
        barra.setAlignment(Pos.CENTER);
        barra.setPadding(new Insets(10, 20, 10, 20));
        barra.setStyle("-fx-background-color: " + FONDO_OSCURO + ";");

        // ── Encontradas ──────────────────────────────
        VBox cajaPuntaje = new VBox(2);
        cajaPuntaje.setAlignment(Pos.CENTER);
        Label tituloPuntaje = crearTituloEstadistica("ENCONTRADAS");
        etiquetaPuntaje = crearValorEstadistica("0");
        cajaPuntaje.getChildren().addAll(tituloPuntaje, etiquetaPuntaje);

        // ── Divisor ──────────────────────────────────
        Rectangle sep = new Rectangle(1, 32);
        sep.setFill(Color.web(COLOR_BORDE));
        HBox.setMargin(sep, new Insets(0, 32, 0, 32));

        // ── Pendientes ───────────────────────────────
        VBox cajaPendientes = new VBox(2);
        cajaPendientes.setAlignment(Pos.CENTER);
        Label tituloPendientes = crearTituloEstadistica("PENDIENTES");
        etiquetaPendientes = crearValorEstadistica(String.valueOf(juego.getParesRestantes()));
        cajaPendientes.getChildren().addAll(tituloPendientes, etiquetaPendientes);

        barra.getChildren().addAll(cajaPuntaje, sep, cajaPendientes);
        return barra;
    }

    private Label crearTituloEstadistica(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + TEXTO_SECUNDARIO + ";" +
                        "-fx-letter-spacing: 1px;"
        );
        return etiqueta;
    }

    private Label crearValorEstadistica(String texto) {
        Label etiqueta = new Label(texto);
        etiqueta.setStyle(
                "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";"
        );
        return etiqueta;
    }

    // ─────────────────────────────────────────
    //  CUADRÍCULA DEL TABLERO
    // ─────────────────────────────────────────

    /**
     * Construye la cuadrícula visual recorriendo la estructura de nodos
     * fila por fila, tal como lo hace la lógica (sin usar índices).
     */
    private GridPane crearCuadricula() {
        GridPane panelGrid = new GridPane();
        panelGrid.setHgap(ESPACIO_CELDA);
        panelGrid.setVgap(ESPACIO_CELDA);
        panelGrid.setAlignment(Pos.CENTER);

        int fila = 0;
        Nodo inicioFila = juego.getTablero().getCabeza();

        while (inicioFila != null) {
            // Solo dibujar si el renglón es visible
            if (inicioFila.isVisible()) {
                int col = 0;
                Nodo actual = inicioFila;
                Nodo siguienteInicioFila = inicioFila.getAbajo();

                while (actual != null) {
                    Button celda = crearCelda(actual);
                    final Nodo nodoRef = actual;
                    celda.setOnAction(e -> controlador.alHacerClicEnCelda(nodoRef, celda));
                    panelGrid.add(celda, col, fila);

                    Nodo siguiente = actual.getDerecha();
                    if (siguiente == siguienteInicioFila || siguiente == null) break;

                    col++;          // ← mover aquí, ANTES de pisar actual
                    actual = siguiente;
                }
                fila++; // Solo incrementar fila si se dibujó
            }

            inicioFila = inicioFila.getAbajo();
        }

        return panelGrid;
    }

    private Button crearCelda(Nodo nodo) {
        boolean mostrar = nodo.isActivo() && nodo.isVisible();
        Button celda = new Button(mostrar ? String.valueOf(nodo.getNumero()) : "");
        celda.setPrefWidth(TAMANO_CELDA);
        celda.setPrefHeight(TAMANO_CELDA);
        celda.setStyle(crearEstiloCelda(EstadoCelda.NORMAL, mostrar));
        return celda;
    }

    // ─────────────────────────────────────────
    //  ESTADOS VISUALES DE CELDA
    // ─────────────────────────────────────────

    public enum EstadoCelda {
        NORMAL, SELECCIONADO, PISTA, INVALIDO
    }

    public String crearEstiloCelda(EstadoCelda estado, boolean activo) {
        if (!activo) {
            return "-fx-background-color: transparent;" +
                    "-fx-border-color: transparent;" +
                    "-fx-text-fill: transparent;" +
                    "-fx-cursor: default;";
        }

        String bg, borde;
        switch (estado) {
            case SELECCIONADO -> { bg = ACENTO_SELECCION; borde = ACENTO_CLARO; }
            case PISTA        -> { bg = ACENTO_PISTA;     borde = ACENTO_CLARO; }
            case INVALIDO     -> { bg = ACENTO_INVALIDO;  borde = ACENTO_INVALIDO; }
            default           -> { bg = FONDO_CELDA;      borde = COLOR_BORDE; }
        }

        return "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 6;" +
                "-fx-border-color: " + borde + ";" +
                "-fx-border-radius: 6;" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: " + TEXTO_PRIMARIO + ";" +
                "-fx-font-family: 'Georgia';" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;";
    }

    // ─────────────────────────────────────────
    //  ACTUALIZACIONES DE UI
    // ─────────────────────────────────────────

    public void actualizarEstadisticas() {
        etiquetaPuntaje.setText(String.valueOf(juego.getPuntaje()));
        etiquetaPendientes.setText(String.valueOf(juego.getParesRestantes()));
    }

    public void reiniciarTodasLasCeldas() {
        for (javafx.scene.Node nodo : cuadricula.getChildren()) {
            if (nodo instanceof Button celda) {
                boolean activo = !celda.getText().isEmpty();
                celda.setStyle(crearEstiloCelda(EstadoCelda.NORMAL, activo));
            }
        }
    }

    public GridPane getCuadricula() {
        return cuadricula;
    }

    /**
     * Reconstruye completamente la cuadrícula visual
     * para reflejar el estado actual del modelo.
     */
    public void reconstruirTablero() {
        cuadricula.getChildren().clear();

        int fila = 0;
        Nodo inicioFila = juego.getTablero().getCabeza();

        while (inicioFila != null) {
            Nodo siguienteInicioFila = inicioFila.getAbajo();

            if (inicioFila.isVisible()) {
                int col = 0;
                Nodo actual = inicioFila;

                while (actual != null) {
                    Button celda = crearCelda(actual);
                    final Nodo nodoRef = actual;
                    celda.setOnAction(e -> controlador.alHacerClicEnCelda(nodoRef, celda));
                    cuadricula.add(celda, col, fila);

                    Nodo siguiente = actual.getDerecha();
                    if (siguiente == siguienteInicioFila || siguiente == null) break;

                    col++;          // ← mover aquí, ANTES de pisar actual
                    actual = siguiente;
                }
                fila++;
            }

            inicioFila = siguienteInicioFila;
        }
    }

    // ─────────────────────────────────────────
    //  UTILIDADES
    // ─────────────────────────────────────────

    private Button crearBotonAccion(String texto, boolean presionado) {
        Button btn = new Button(texto);
        btn.setPrefHeight(32);
        btn.setPadding(new Insets(0, 16, 0, 16));
        String bg = presionado ? ACENTO_AZUL : "transparent";
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-color: " + ACENTO_AZUL + ";" +
                        "-fx-border-radius: 4;" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: " + TEXTO_PRIMARIO + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-font-size: 11px;" +
                        "-fx-letter-spacing: 1px;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    /**
     * Agrega al GridPane únicamente el renglón que acaba de revelarse.
     * Recorre el tablero para encontrar la última fila visible y la renderiza.
     * Más eficiente que reconstruirTablero() para tableros grandes.
     */
    public void agregarUltimoRenglonVisible() {
        reconstruirTablero();
    }



}