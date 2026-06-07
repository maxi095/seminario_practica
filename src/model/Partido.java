package model;

import exception.MarcadorInvalidoException;
import exception.ConfiguracionPartidoException;
import java.util.ArrayList;
import java.util.List;
import db.DatabaseManager;

/**
 * Clase que encapsula la lógica de un partido de pádel (Reglas FIP).
 * Aplica el principio de Responsabilidad Única (SRP) para el control del marcador.
 */
public class Partido {
    private Jugador local1;
    private Jugador local2;
    private Jugador rival1;
    private Jugador rival2;
    
    private boolean puntoDeOro;
    private boolean finalizado;

    // Marcador actual (estado derivado del historial)
    private int setsLocal;
    private int setsRival;
    private int gamesLocal;
    private int gamesRival;
    private int puntosLocal; // 0, 15, 30, 40, 50 (50 representa Ventaja)
    private int puntosRival;
    
    private boolean enTiebreak;
    private int tbLocal;
    private int tbRival;

    // Historial de sets finalizados (guardamos los marcadores de juegos, ej: "6-4")
    private List<String> historialSets;
    
    // Historial de puntos (para deshacer y trazabilidad)
    private List<EventoPunto> historialPuntos;
    private List<Boolean> ganadorPunto; // true para local, false para rival

    private DatabaseManager dbManager;

    public Partido(Jugador local1, Jugador local2, Jugador rival1, Jugador rival2, boolean puntoDeOro) throws ConfiguracionPartidoException {
        if (local1 == null || local2 == null || rival1 == null || rival2 == null) {
            throw new ConfiguracionPartidoException("Debe configurar exactamente 4 jugadores para iniciar el partido.");
        }
        this.local1 = local1;
        this.local2 = local2;
        this.rival1 = rival1;
        this.rival2 = rival2;
        this.puntoDeOro = puntoDeOro;
        this.finalizado = false;
        
        this.historialSets = new ArrayList<>();
        this.historialPuntos = new ArrayList<>();
        this.ganadorPunto = new ArrayList<>();
        this.dbManager = new DatabaseManager();
        
        reiniciarMarcador();
    }

    /**
     * Registra un nuevo punto en el partido.
     */
    public void registrarPunto(boolean deParejaLocal, EventoPunto evento) throws MarcadorInvalidoException {
        if (finalizado) {
            throw new MarcadorInvalidoException("El partido ya ha finalizado. No se pueden registrar más puntos.");
        }
        
        historialPuntos.add(evento);
        ganadorPunto.add(deParejaLocal);
        
        procesarPuntoIndividual(deParejaLocal);

        // Persistencia local en base de datos MySQL (JDBC)
        int idJugador = 1;
        if (evento.getJugadorInvolucrado() == local1) idJugador = 1;
        else if (evento.getJugadorInvolucrado() == local2) idJugador = 2;
        else if (evento.getJugadorInvolucrado() == rival1) idJugador = 3;
        else if (evento.getJugadorInvolucrado() == rival2) idJugador = 4;

        String tipoEvento = "WINNER";
        String tipoGolpe = null;
        if (evento instanceof PuntoWinner) {
            tipoEvento = "WINNER";
            tipoGolpe = ((PuntoWinner) evento).getTipoGolpe();
        } else if (evento instanceof PuntoError) {
            tipoEvento = ((PuntoError) evento).getTipoError().equals("NO_FORZADO") ? "ERROR_NO_FORZADO" : "ERROR_FORZADO";
        }

        int idSet = setsLocal + setsRival + 1;
        dbManager.insertarPunto(idSet, idJugador, tipoEvento, tipoGolpe, evento.getCantidadToques(), deParejaLocal);
    }

    /**
     * Deshace el último punto registrado, restaurando el marcador anterior.
     */
    public void deshacerUltimoPunto() throws MarcadorInvalidoException {
        if (historialPuntos.isEmpty()) {
            throw new MarcadorInvalidoException("No hay puntos registrados para deshacer.");
        }
        
        historialPuntos.remove(historialPuntos.size() - 1);
        ganadorPunto.remove(ganadorPunto.size() - 1);
        
        // Recalculamos todo el marcador desde cero para asegurar consistencia
        recalcularTodoElPartido();

        // Eliminar último registro de MySQL
        int idSet = setsLocal + setsRival + 1;
        dbManager.eliminarUltimoPunto(idSet);
    }

    private void reiniciarMarcador() {
        this.setsLocal = 0;
        this.setsRival = 0;
        this.gamesLocal = 0;
        this.gamesRival = 0;
        this.puntosLocal = 0;
        this.puntosRival = 0;
        this.enTiebreak = false;
        this.tbLocal = 0;
        this.tbRival = 0;
        this.historialSets.clear();
        this.finalizado = false;
    }

    private void recalcularTodoElPartido() {
        List<EventoPunto> copiaPuntos = new ArrayList<>(historialPuntos);
        List<Boolean> copiaGanadores = new ArrayList<>(ganadorPunto);
        
        reiniciarMarcador();
        
        for (int i = 0; i < copiaPuntos.size(); i++) {
            historialPuntos.add(copiaPuntos.get(i));
            ganadorPunto.add(copiaGanadores.get(i));
            procesarPuntoIndividual(copiaGanadores.get(i));
        }
    }

    private void procesarPuntoIndividual(boolean deParejaLocal) {
        if (enTiebreak) {
            if (deParejaLocal) tbLocal++;
            else tbRival++;
            
            // Regla de victoria en Tie-break (mínimo 7 puntos y diferencia de 2)
            if (tbLocal >= 7 && (tbLocal - tbRival) >= 2) {
                ganarSet(true); // Gana local
            } else if (tbRival >= 7 && (tbRival - tbLocal) >= 2) {
                ganarSet(false); // Gana rival
            }
        } else {
            // Conteo tradicional
            if (deParejaLocal) {
                if (puntosLocal == 0) puntosLocal = 15;
                else if (puntosLocal == 15) puntosLocal = 30;
                else if (puntosLocal == 30) puntosLocal = 40;
                else if (puntosLocal == 40) {
                    if (puntosRival < 40) {
                        ganarGame(true);
                    } else if (puntosRival == 40) {
                        if (puntoDeOro) {
                            ganarGame(true); // Punto de oro decide de inmediato
                        } else {
                            puntosLocal = 50; // Ventaja local
                        }
                    } else if (puntosRival == 50) {
                        puntosRival = 40; // Vuelve a Deuce
                    }
                } else if (puntosLocal == 50) {
                    ganarGame(true); // Gana el game desde ventaja
                }
            } else {
                if (puntosRival == 0) puntosRival = 15;
                else if (puntosRival == 15) puntosRival = 30;
                else if (puntosRival == 30) puntosRival = 40;
                else if (puntosRival == 40) {
                    if (puntosLocal < 40) {
                        ganarGame(false);
                    } else if (puntosLocal == 40) {
                        if (puntoDeOro) {
                            ganarGame(false); // Punto de oro decide de inmediato
                        } else {
                            puntosRival = 50; // Ventaja rival
                        }
                    } else if (puntosLocal == 50) {
                        puntosLocal = 40; // Vuelve a Deuce
                    }
                } else if (puntosRival == 50) {
                    ganarGame(false); // Gana el game desde ventaja
                }
            }
        }
    }

    private void ganarGame(boolean deParejaLocal) {
        puntosLocal = 0;
        puntosRival = 0;
        
        if (deParejaLocal) gamesLocal++;
        else gamesRival++;
        
        // Verificar condiciones de set
        if (gamesLocal >= 6 && (gamesLocal - gamesRival) >= 2) {
            ganarSet(true);
        } else if (gamesRival >= 6 && (gamesRival - gamesLocal) >= 2) {
            ganarSet(false);
        } else if (gamesLocal == 6 && gamesRival == 6) {
            enTiebreak = true;
            tbLocal = 0;
            tbRival = 0;
        } else if (gamesLocal == 7 && gamesRival == 5) {
            ganarSet(true);
        } else if (gamesRival == 7 && gamesLocal == 5) {
            ganarSet(false);
        }
    }

    private void ganarSet(boolean deParejaLocal) {
        String scoreSet;
        if (enTiebreak) {
            scoreSet = (deParejaLocal ? "7-6" : "6-7") + " (" + tbLocal + "-" + tbRival + ")";
            enTiebreak = false;
        } else {
            scoreSet = gamesLocal + "-" + gamesRival;
        }
        historialSets.add(scoreSet);
        
        gamesLocal = 0;
        gamesRival = 0;
        puntosLocal = 0;
        puntosRival = 0;
        
        if (deParejaLocal) setsLocal++;
        else setsRival++;
        
        // Ganador del partido (mejor de 3 sets, es decir, el primero en llegar a 2)
        if (setsLocal == 2) {
            finalizado = true;
            dbManager.cerrar();
        } else if (setsRival == 2) {
            finalizado = true;
            dbManager.cerrar();
        }
    }

    // Retorna el marcador formateado para visualización
    public String getMarcadorTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Sets: Local ").append(setsLocal).append(" - ").append(setsRival).append(" Rival\n");
        sb.append("Games en Set Actual: Local ").append(gamesLocal).append(" - ").append(gamesRival).append(" Rival\n");
        
        if (finalizado) {
            sb.append("¡PARTIDO FINALIZADO! Ganador: ").append(setsLocal == 2 ? "PAREJA LOCAL" : "PAREJA RIVAL").append("\n");
        } else if (enTiebreak) {
            sb.append("Puntos (TIEBREAK): Local ").append(tbLocal).append(" - ").append(tbRival).append(" Rival\n");
        } else {
            String ptLocal = puntosLocal == 50 ? "Ventaja" : String.valueOf(puntosLocal);
            String ptRival = puntosRival == 50 ? "Ventaja" : String.valueOf(puntosRival);
            sb.append("Puntos: Local ").append(ptLocal).append(" - ").append(ptRival).append(" Rival\n");
        }
        return sb.toString();
    }

    // Getters y Setters - Encapsulamiento
    public Jugador getLocal1() { return local1; }
    public Jugador getLocal2() { return local2; }
    public Jugador getRival1() { return rival1; }
    public Jugador getRival2() { return rival2; }
    public boolean isPuntoDeOro() { return puntoDeOro; }
    public boolean isFinalizado() { return finalizado; }
    public int getSetsLocal() { return setsLocal; }
    public int getSetsRival() { return setsRival; }
    public int getGamesLocal() { return gamesLocal; }
    public int getGamesRival() { return gamesRival; }
    public int getPuntosLocal() { return puntosLocal; }
    public int getPuntosRival() { return puntosRival; }
    public boolean isEnTiebreak() { return enTiebreak; }
    public List<String> getHistorialSets() { return historialSets; }
    public List<EventoPunto> getHistorialPuntos() { return historialPuntos; }
}
