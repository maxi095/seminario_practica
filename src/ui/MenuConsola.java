package ui;

import exception.MarcadorInvalidoException;
import exception.ConfiguracionPartidoException;
import model.*;

import java.util.Scanner;

/**
 * Interfaz de control del prototipo en Consola.
 * Proporciona un menú de selección e interactúa con el usuario, manejando excepciones.
 */
public class MenuConsola {
    private Scanner scanner;
    private Partido partidoActual;

    public MenuConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        System.out.println("=================================================");
        System.out.println("     PADEL ANALYTICS - PROTOTIPO OPERACIONAL     ");
        System.out.println("=================================================");
        
        while (true) {
            System.out.println("\nSeleccione una opción:");
            System.out.println("1. Configurar e Iniciar Partido Nuevo");
            System.out.println("2. Salir del Sistema");
            System.out.print("Opción: ");
            
            String opcionStr = scanner.nextLine();
            if (opcionStr.equals("1")) {
                try {
                    configurarPartido();
                    cicloPartido();
                } catch (ConfiguracionPartidoException e) {
                    System.err.println("Error de Configuración: " + e.getMessage());
                }
            } else if (opcionStr.equals("2")) {
                System.out.println("¡Gracias por utilizar PadelAnalytics! Saliendo...");
                break;
            } else {
                System.out.println("Opción no válida. Reintente.");
            }
        }
    }

    private void configurarPartido() throws ConfiguracionPartidoException {
        System.out.println("\n--- CONFIGURACIÓN DEL PARTIDO ---");
        
        // Configurar Entrenador
        System.out.print("Nombre del Entrenador: ");
        String nomEntrenador = scanner.nextLine();
        System.out.print("Correo del Entrenador: ");
        String correoEntrenador = scanner.nextLine();
        System.out.print("Academia: ");
        String academia = scanner.nextLine();
        Entrenador coach = new Entrenador(nomEntrenador, correoEntrenador, academia);
        System.out.println("✓ " + coach.getIdentificacion() + " registrado como supervisor del partido.");
        
        // Pareja Local
        System.out.println("\n[PAREJA LOCAL]");
        System.out.print("Nombre Jugador 1 (Drive): ");
        String nomL1 = scanner.nextLine();
        Jugador jL1 = new Jugador(nomL1, "local1@padel.com", "DRIVE");
        
        System.out.print("Nombre Jugador 2 (Revés): ");
        String nomL2 = scanner.nextLine();
        Jugador jL2 = new Jugador(nomL2, "local2@padel.com", "REVES");

        // Pareja Rival
        System.out.println("\n[PAREJA RIVAL]");
        System.out.print("Nombre Jugador 1 de la Pareja Rival: ");
        String nomR1 = scanner.nextLine();
        Jugador jR1 = new Jugador(nomR1, "rival1@padel.com", "DRIVE");
        
        System.out.print("Nombre Jugador 2 de la Pareja Rival: ");
        String nomR2 = scanner.nextLine();
        Jugador jR2 = new Jugador(nomR2, "rival2@padel.com", "REVES");

        // Regla Punto de Oro
        System.out.print("\n¿Desea activar la regla de Punto de Oro? (S/N): ");
        String pOroStr = scanner.nextLine();
        boolean pOro = pOroStr.equalsIgnoreCase("S");

        partidoActual = new Partido(jL1, jL2, jR1, jR2, pOro);
        System.out.println("\n✓ Partido creado y listo para comenzar.");
    }

    private void cicloPartido() {
        while (!partidoActual.isFinalizado()) {
            System.out.println("\n=================================");
            System.out.println(partidoActual.getMarcadorTexto());
            System.out.println("=================================");
            System.out.println("Menu de Registro:");
            System.out.println("1. Registrar Punto para Pareja LOCAL");
            System.out.println("2. Registrar Punto para Pareja RIVAL");
            System.out.println("3. Deshacer Último Punto (Undo)");
            System.out.println("4. Ver Historial de Eventos del Partido");
            System.out.println("5. Abandonar Partido");
            System.out.print("Opción: ");

            String opcion = scanner.nextLine();
            switch (opcion) {
                case "1":
                    registrarPuntoFlujo(true);
                    break;
                case "2":
                    registrarPuntoFlujo(false);
                    break;
                case "3":
                    try {
                        partidoActual.deshacerUltimoPunto();
                        System.out.println("✓ Último punto eliminado. Marcador revertido.");
                    } catch (MarcadorInvalidoException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case "4":
                    mostrarHistorial();
                    break;
                case "5":
                    System.out.println("Partido abandonado.");
                    return;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        }

        // Mostrar resumen final
        System.out.println("\n=================================");
        System.out.println("       PARTIDO FINALIZADO        ");
        System.out.println("=================================");
        System.out.println(partidoActual.getMarcadorTexto());
        System.out.println("Detalle de Sets finalizados: " + partidoActual.getHistorialSets());
        mostrarResumenEstadistico();
    }

    private void registrarPuntoFlujo(boolean esLocal) {
        try {
            System.out.println("\n--- REGISTRAR DETALLE DEL PUNTO ---");
            
            // 1. Selección de Jugador involucrado
            Jugador involucrado = null;
            if (esLocal) {
                System.out.println("¿Quién anotó/cometió el evento?");
                System.out.println("1. " + partidoActual.getLocal1().getNombre() + " (Drive)");
                System.out.println("2. " + partidoActual.getLocal2().getNombre() + " (Revés)");
                System.out.print("Selección: ");
                String jugSel = scanner.nextLine();
                involucrado = jugSel.equals("2") ? partidoActual.getLocal2() : partidoActual.getLocal1();
            } else {
                System.out.println("¿Quién de la pareja rival estuvo involucrado?");
                System.out.println("1. " + partidoActual.getRival1().getNombre());
                System.out.println("2. " + partidoActual.getRival2().getNombre());
                System.out.print("Selección: ");
                String jugSel = scanner.nextLine();
                involucrado = jugSel.equals("2") ? partidoActual.getRival2() : partidoActual.getRival1();
            }

            // 2. Tipo de Punto (Winner o Error)
            System.out.println("\nTipo de punto:");
            System.out.println("1. WINNER (Tiro ganador limpio de su pareja)");
            System.out.println("2. ERROR RIVAL (Punto sumado por error del contrario)");
            System.out.print("Selección: ");
            String tipoSel = scanner.nextLine();
            
            // 3. Cantidad de toques
            int toques = 0;
            while (true) {
                try {
                    System.out.print("Cantidad de toques del rally: ");
                    toques = Integer.parseInt(scanner.nextLine());
                    if (toques < 0) throw new NumberFormatException();
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Error: Por favor, ingrese un número entero positivo.");
                }
            }

            EventoPunto evento;
            if (tipoSel.equals("1")) {
                System.out.println("\nTipo de golpe del Winner:");
                System.out.println("1. SMASH  2. VOLEA  3. BANDEJA  4. GLOBO  5. SALIDA PARED");
                System.out.print("Selección (1-5): ");
                String golpeSel = scanner.nextLine();
                String golpe;
                switch (golpeSel) {
                    case "1":
                        golpe = "SMASH";
                        break;
                    case "2":
                        golpe = "VOLEA";
                        break;
                    case "3":
                        golpe = "BANDEJA";
                        break;
                    case "4":
                        golpe = "GLOBO";
                        break;
                    default:
                        golpe = "SALIDA PARED";
                        break;
                }
                evento = new PuntoWinner(toques, involucrado, golpe);
            } else {
                System.out.println("\nTipo de error rival:");
                System.out.println("1. FORZADO  2. NO FORZADO");
                System.out.print("Selección (1-2): ");
                String errSel = scanner.nextLine();
                String err = errSel.equals("2") ? "NO_FORZADO" : "FORZADO";
                evento = new PuntoError(toques, involucrado, err);
            }

            // Registrar en el partido
            partidoActual.registrarPunto(esLocal, evento);
            System.out.println("✓ Punto registrado con éxito: " + evento.getDetalleEvento());

        } catch (MarcadorInvalidoException e) {
            System.err.println("Error en marcador: " + e.getMessage());
        }
    }

    private void mostrarHistorial() {
        System.out.println("\n--- HISTORIAL DE PUNTOS DEL PARTIDO ---");
        if (partidoActual.getHistorialPuntos().isEmpty()) {
            System.out.println("No hay puntos registrados aún.");
            return;
        }
        for (int i = 0; i < partidoActual.getHistorialPuntos().size(); i++) {
            EventoPunto ep = partidoActual.getHistorialPuntos().get(i);
            System.out.println((i + 1) + ". " + ep.getDetalleEvento());
        }
    }

    private void mostrarResumenEstadistico() {
        System.out.println("\n--- ESTADISTICAS DEL PARTIDO (DATA-DRIVEN COACHING) ---");
        int totalPuntos = partidoActual.getHistorialPuntos().size();
        if (totalPuntos == 0) {
            System.out.println("Sin datos suficientes.");
            return;
        }

        int winnersLocal = 0;
        int winnersRival = 0;
        int erroresLocal = 0;
        int erroresRival = 0;
        int toquesTotales = 0;

        for (EventoPunto ep : partidoActual.getHistorialPuntos()) {
            toquesTotales += ep.getCantidadToques();
            if (ep instanceof PuntoWinner) {
                if (ep.getJugadorInvolucrado() == partidoActual.getLocal1() || ep.getJugadorInvolucrado() == partidoActual.getLocal2()) {
                    winnersLocal++;
                } else {
                    winnersRival++;
                }
            } else if (ep instanceof PuntoError) {
                if (ep.getJugadorInvolucrado() == partidoActual.getLocal1() || ep.getJugadorInvolucrado() == partidoActual.getLocal2()) {
                    erroresLocal++;
                } else {
                    erroresRival++;
                }
            }
        }

        double toquesPromedio = (double) toquesTotales / totalPuntos;

        System.out.printf("Total de Puntos Disputados: %d\n", totalPuntos);
        System.out.printf("Toques promedio por rally: %.2f\n", toquesPromedio);
        System.out.println("---------------------------------");
        System.out.println("[PAREJA LOCAL]");
        System.out.printf("  - Winners conectados: %d\n", winnersLocal);
        System.out.printf("  - Errores no forzados/forzados cometidos: %d\n", erroresLocal);
        System.out.println("[PAREJA RIVAL]");
        System.out.printf("  - Winners conectados: %d\n", winnersRival);
        System.out.printf("  - Errores no forzados/forzados cometidos: %d\n", erroresRival);
        System.out.println("=================================");
    }
}
