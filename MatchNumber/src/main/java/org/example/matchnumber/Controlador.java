package org.example.matchnumber;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controlador
 * Conecta la VistaJuego con MatchNumber.
 * Recibe los eventos de clic de la vista, los procesa a través de
 * la lógica del juego y actualiza la vista en consecuencia.
 *
 * @author Cecilia M. Curlango Rosas
 * @version 01 2026
 */
public class Controlador {

    private Stage escenario;
    private MatchNumber juego;
    private VistaJuego  vista;

    // Rastrea el primer nodo seleccionado y su botón correspondiente
    private Nodo   primerNodo;
    private Button primerBoton;

    // ─────────────────────────────────────────
    //  CONSTRUCTOR
    // ─────────────────────────────────────────

    public Controlador(MatchNumber juego) {
        this.juego = juego;
    }

    public void setEscenario(Stage escenario) {
        this.escenario = escenario;
    }

    public void setVista(VistaJuego vista) {
        this.vista = vista;
    }

    // ─────────────────────────────────────────
    //  MANEJO DE EVENTOS DE CELDA
    // ─────────────────────────────────────────

    /**
     * Se activa cuando se hace clic en cualquier celda del tablero.
     */
    public void alHacerClicEnCelda(Nodo nodo, Button boton) {
        if (!nodo.isActivo()) return; // Ignorar celdas ya eliminadas

        // Caso 1: Es el primer clic de una pareja
        if (primerNodo == null) {
            primerNodo = nodo;
            primerBoton = boton;
            boton.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.SELECCIONADO, true));
        }
        // Caso 2: Se hizo clic de nuevo en la misma celda (deseleccionar)
        else if (primerNodo == nodo) {
            primerNodo = null;
            primerBoton = null;
            boton.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, true));
        }
        // Caso 3: Es el segundo clic (intento de emparejamiento)
        else {
            procesarMovimiento(nodo, boton);
        }
    }

    /**
     * Valida el movimiento entre el primer nodo guardado y el segundo actual.
     */
    private void procesarMovimiento(Nodo segundoNodo, Button segundoBoton) {
        boolean esValido = juego.procesarMovimiento(primerNodo, segundoNodo);

        if (esValido) {
            // Actualizar visualmente (los nodos ya fueron desactivados por el modelo)
            primerBoton.setText("");
            segundoBoton.setText("");
            primerBoton.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, false));
            segundoBoton.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, false));

            vista.actualizarEstadisticas();

            // Verificar si el juego terminó
            if (juego.getEstado() != EstadoJuego.JUGANDO) {
                manejarFinDelJuego(juego.getEstado());
            }
        } else {
            // Movimiento inválido: retroalimentación visual rápida
            parpadearInvalido(primerBoton, segundoBoton);
        }

        // Limpiar selección para el siguiente turno
        primerNodo = null;
        primerBoton = null;
    }

    // ─────────────────────────────────────────
    //  BOTONES DE LA BARRA SUPERIOR
    // ─────────────────────────────────────────

    public void alSolicitarPista() {
        if (!juego.estaJugando()) return;

        ParNodos pista = juego.obtenerPista(); // MatchNumber.java tiene obtenerPista()
        if (pista == null) return;

        limpiarSeleccion();
        vista.reiniciarTodasLasCeldas();

        // Resaltar el par encontrado
        resaltarParejaPista(pista.getPrimero(), pista.getSegundo());
    }

    /**
     * Recorre el tablero y la cuadrícula visual simultáneamente para encontrar
     * los botones que corresponden a los nodos de la pista.
     */
    private void resaltarParejaPista(Nodo nodoA, Nodo nodoB) {
        int indiceGrid = 0;
        Nodo inicioRenglon = juego.getTablero().getCabeza();
        Button btnA = null;
        Button btnB = null;

        // Etiqueta para romper el ciclo doble cuando encontremos ambos
        busqueda:
        while (inicioRenglon != null) {
            Nodo actual = inicioRenglon;
            Nodo siguienteRenglon = inicioRenglon.getAbajo();

            while (actual != null) {
                // Obtener el componente visual en esta posición
                if (indiceGrid < vista.getCuadricula().getChildren().size()) {
                    javafx.scene.Node componenteFx = vista.getCuadricula().getChildren().get(indiceGrid);

                    if (componenteFx instanceof Button boton) {
                        if (actual == nodoA) btnA = boton;
                        if (actual == nodoB) btnB = boton;

                        // Si ya encontramos los dos botones, dejamos de buscar
                        if (btnA != null && btnB != null) break busqueda;
                    }
                }
                indiceGrid++;

                Nodo siguiente = actual.getDerecha();
                // Si el siguiente es el inicio del otro renglón o null, terminamos este renglón
                if (siguiente == siguienteRenglon || siguiente == null) break;
                actual = siguiente;
            }
            inicioRenglon = siguienteRenglon;
        }

        if (btnA != null && btnB != null) {
            final Button finalBtnA = btnA;
            final Button finalBtnB = btnB;

            finalBtnA.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.PISTA, true));
            finalBtnB.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.PISTA, true));

            // Volver al estado normal después de 1.5 segundos
            PauseTransition pausa = new PauseTransition(Duration.millis(1500));
            pausa.setOnFinished(e -> {
                finalBtnA.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, true));
                finalBtnB.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, true));
            });
            pausa.play();
        }
    }

    public void alSolicitarMenu() {
        GameSetupView setupView = new GameSetupView(escenario);
        setupView.mostrar();
        System.out.println("Regresando al menú principal...");
    }

    public void alSolicitarUndo() {
        if (!juego.hayMovimientosParaDeshacer()) {
            return;
        }

        // Limpiar selección actual
        limpiarSeleccion();

        // Deshacer el movimiento en el modelo
        boolean exitoso = juego.deshacerMovimiento();

        if (exitoso) {
            // Actualizar la vista completa
            vista.reconstruirTablero();
            vista.actualizarEstadisticas();
        }
    }

    // ─────────────────────────────────────────
    //  EFECTOS VISUALES Y DIÁLOGOS
    // ─────────────────────────────────────────

    private void parpadearInvalido(Button b1, Button b2) {
        b1.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.INVALIDO, true));
        b2.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.INVALIDO, true));

        PauseTransition pausa = new PauseTransition(Duration.millis(500));
        pausa.setOnFinished(e -> {
            b1.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, true));
            b2.setStyle(vista.crearEstiloCelda(VistaJuego.EstadoCelda.NORMAL, true));
        });
        pausa.play();
    }

    private void manejarFinDelJuego(EstadoJuego estado) {
        if (estado == EstadoJuego.COMPLETADO) {
            mostrarDialogoFinal("¡VICTORIA!", "Has eliminado todos los números.");
        } else if (estado == EstadoJuego.SIN_MOVIMIENTOS) {
            mostrarDialogoFinal("FIN DEL JUEGO", "No quedan movimientos posibles.");
        }
    }

    private void mostrarDialogoFinal(String titulo, String mensaje) {
        Stage dialogo = new Stage();
        dialogo.initModality(Modality.APPLICATION_MODAL);
        dialogo.initOwner(escenario);

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + VistaJuego.FONDO_PANEL + ";");

        Label etiquetaTitulo = new Label(titulo);
        etiquetaTitulo.setStyle("-fx-text-fill: " + VistaJuego.ACENTO_CLARO + "; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label etiquetaMensaje = new Label(mensaje);
        etiquetaMensaje.setStyle("-fx-text-fill: " + VistaJuego.TEXTO_PRIMARIO + ";");

        Button btnReiniciar = crearBotonDialogo("REINTENTAR", true);
        btnReiniciar.setOnAction(e -> dialogo.close());

        layout.getChildren().addAll(etiquetaTitulo, etiquetaMensaje, btnReiniciar);

        Scene escenaDialogo = new Scene(layout, 320, 300);
        dialogo.setScene(escenaDialogo);
        dialogo.showAndWait();
    }

    private Button crearBotonDialogo(String texto, boolean primario) {
        Button btn = new Button(texto);
        btn.setPrefWidth(200);
        btn.setPrefHeight(40);
        String bg = primario ? VistaJuego.ACENTO_AZUL : "transparent";
        btn.setStyle(
                "-fx-background-color: " + bg + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: " + VistaJuego.ACENTO_AZUL + ";" +
                        "-fx-border-radius: 6;" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: " + VistaJuego.TEXTO_PRIMARIO + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    private void limpiarSeleccion() {
        primerNodo = null;
        primerBoton = null;
    }

    public void alSolicitarAgregarRenglon() {
        if (juego.getTablero().todosLosRenglonesVisibles()) return;

        juego.getTablero().mostrarSiguienteRenglonOculto();
        vista.agregarUltimoRenglonVisible();
        vista.actualizarEstadisticas();
    }

}