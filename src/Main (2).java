import java.awt.*;
import java.util.ArrayList;

import static ZGL.GraficaSemplice.*;

public class Main {

    static long NOT_COLONNA_A = 0xFEFEFEFEFEFEFEFEL;
    static long NOT_COLONNA_H = 0x7F7F7F7F7F7F7F7FL;

    static long white_pieces = 0x00_00_00_00_00_55_AA_55L;
    static long black_pieces = 0xAA_55_AA_00_00_00_00_00L;
    static long white_kings = 0x00_00_00_00_00_00_00_00L;
    static long black_kings = 0x00_00_00_00_00_00_00_00L;

    static int current_pos;
    static long selected_board;

    // HELPER
    public static boolean onSquare(int pos, long bitboard) {
        /* Funzione che ritorna true se una cella di indice pos è occupata da un certo pezzo. */
        return ((bitboard >> pos) & 1) == 1;
    }

    public static int coordsToPos(double x, double y) {
        /* Funzione che converte una posizione nello schermo in indice di una cella. */
        int c = (int) (x * 8);
        int r = (int) (y * 8);

        return r * 8 + c;
    }

    public static double[] posToCoord(int pos) {
        /* Funzione che converte un'indice di una cella in una posizione nello schermo. */
        int r = pos / 8;
        int c = pos % 8;
        double unit = (double) 1 / 8;

        double[] coordsCenter = new double[2];
        coordsCenter[0] = c * unit + unit / 2;
        coordsCenter[1] = r * unit + unit / 2;

        return coordsCenter;
    }

    // GENERAZIONE MOSSE
    public static boolean canCapture(boolean whitesTurn) {

        long empty = ~(white_pieces | black_pieces); // NOR tra white e black = caselle non occupate a 1

        if (whitesTurn) {

            // Alto destra
            long adiacente = ((white_pieces & NOT_COLONNA_H) << 9) & black_pieces;
            long landing   = ((adiacente & NOT_COLONNA_H) << 9) & empty;
            if (landing != 0) return true;

            // Alto sinistra
            adiacente = ((white_pieces & NOT_COLONNA_A) << 7) & black_pieces;
            landing   = ((adiacente & NOT_COLONNA_A) << 7) & empty;
            if (landing != 0) return true;

        } else {

            // Basso destra
            long adiacente = ((black_pieces & NOT_COLONNA_H) >> 7) & white_pieces;
            long landing   = ((adiacente & NOT_COLONNA_H) >> 7) & empty;
            if (landing != 0) return true;

            // Basso sinistra
            adiacente = ((black_pieces & NOT_COLONNA_A) >> 9) & white_pieces;
            landing   = ((adiacente & NOT_COLONNA_A) >> 9) & empty;
            if (landing != 0) return true;
        }

        return false;
    }

    public static ArrayList<ArrayList<Integer>> simpleMoves(int pos, boolean whitesTurn, boolean isKing) {

        ArrayList<int[]> moves = new ArrayList<>();

        long empty = ~(white_pieces | black_pieces | white_kings | black_kings);

        long piece = 1L << pos;

        if (isKing) {

            // diagonale sinistra avanti
            long leftUpMove = (piece & NOT_COLONNA_A) << 7;
            if ((leftUpMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(leftUpMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

            // diagonale destra avanti
            long rightUpMove = (piece & NOT_COLONNA_H) << 9;
            if ((rightUpMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(rightUpMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

            // nero: giù sinistra
            long leftDownMove = (piece & NOT_COLONNA_A) >> 9;
            if ((leftDownMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(leftDownMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

            // nero: giù destra
            long rightDownMove = (piece & NOT_COLONNA_H) >> 7;
            if ((rightDownMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(rightDownMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

        } else if (whitesTurn) {

            // diagonale sinistra avanti
            long leftMove = (piece & NOT_COLONNA_A) << 7;
            if ((leftMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(leftMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

            // diagonale destra avanti
            long rightMove = (piece & NOT_COLONNA_H) << 9;
            if ((rightMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(rightMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

        } else {

            // nero: giù sinistra
            long leftMove = (piece & NOT_COLONNA_A) >> 9;
            if ((leftMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(leftMove);
                moves.add(new int[]{pos, to, 0, -1});
            }

            // nero: giù destra
            long rightMove = (piece & NOT_COLONNA_H) >> 7;
            if ((rightMove & empty) != 0) {
                int to = Long.numberOfTrailingZeros(rightMove);
                moves.add(new int[]{pos, to, 0, -1});
            }
        }

        // conversione ArrayList
        ArrayList<ArrayList<Integer>> result = new ArrayList<>();

        for (int i = 0; i < moves.size(); i++) {
            int[] m = moves.get(i);
            ArrayList<Integer> move = new ArrayList<>();
            for (int v : m) {
                move.add(v);
            }
            result.add(move);
        }

        // conversione ArrayList -> array
        return result;
    }

    public static void recursiveCapture(
            int pos,
            boolean whitesTurn,
            long whiteBoard,
            long blackBoard,
            ArrayList<Integer> currentMove,
            ArrayList<ArrayList<Integer>> result
    ) {

        boolean found = false;

        long empty = ~(whiteBoard | blackBoard);

        long piece = 1L << pos;

        if (whitesTurn) {

            // =========================
            // CATTURA ALTO SINISTRA
            // =========================
            long enemy = (piece & NOT_COLONNA_A) << 7;

            if ((enemy & blackBoard) != 0) {

                long landing = (enemy & NOT_COLONNA_A) << 7;

                if ((landing & empty) != 0) {

                    found = true;

                    int captured = Long.numberOfTrailingZeros(enemy);
                    int to = Long.numberOfTrailingZeros(landing);

                    long newWhite = whiteBoard;
                    long newBlack = blackBoard;

                    // sposta pezzo
                    newWhite &= ~(1L << pos);
                    newWhite |= (1L << to);

                    // rimuovi catturato
                    newBlack &= ~(1L << captured);

                    ArrayList<Integer> nextMove =
                            new ArrayList<>(currentMove);

                    nextMove.set(1, to);
                    nextMove.set(3, nextMove.get(3) + 1);
                    nextMove.add(captured);

                    recursiveCapture(
                            to,
                            true,
                            newWhite,
                            newBlack,
                            nextMove,
                            result
                    );
                }
            }

            // =========================
            // CATTURA ALTO DESTRA
            // =========================
            enemy = (piece & NOT_COLONNA_H) << 9;

            if ((enemy & blackBoard) != 0) {

                long landing = (enemy & NOT_COLONNA_H) << 9;

                if ((landing & empty) != 0) {

                    found = true;

                    int captured = Long.numberOfTrailingZeros(enemy);
                    int to = Long.numberOfTrailingZeros(landing);

                    long newWhite = whiteBoard;
                    long newBlack = blackBoard;

                    newWhite &= ~(1L << pos);
                    newWhite |= (1L << to);

                    newBlack &= ~(1L << captured);

                    ArrayList<Integer> nextMove =
                            new ArrayList<>(currentMove);

                    nextMove.set(1, to);
                    nextMove.set(3, nextMove.get(3) + 1);
                    nextMove.add(captured);

                    recursiveCapture(
                            to,
                            true,
                            newWhite,
                            newBlack,
                            nextMove,
                            result
                    );
                }
            }

        } else {

            // =========================
            // CATTURA BASSO SINISTRA
            // =========================
            long enemy = (piece & NOT_COLONNA_A) >> 9;

            if ((enemy & whiteBoard) != 0) {

                long landing = (enemy & NOT_COLONNA_A) >> 9;

                if ((landing & empty) != 0) {

                    found = true;

                    int captured = Long.numberOfTrailingZeros(enemy);
                    int to = Long.numberOfTrailingZeros(landing);

                    long newWhite = whiteBoard;
                    long newBlack = blackBoard;

                    newBlack &= ~(1L << pos);
                    newBlack |= (1L << to);
                    newWhite &= ~(1L << captured);

                    ArrayList<Integer> nextMove =
                            new ArrayList<>(currentMove);

                    nextMove.set(1, to);
                    nextMove.set(3, nextMove.get(3) + 1);
                    nextMove.add(captured);

                    recursiveCapture(
                            to,
                            false,
                            newWhite,
                            newBlack,
                            nextMove,
                            result
                    );
                }
            }

            // =========================
            // CATTURA BASSO DESTRA
            // =========================
            enemy = (piece & NOT_COLONNA_H) >> 7;

            if ((enemy & whiteBoard) != 0) {

                long landing = (enemy & NOT_COLONNA_H) >> 7;

                if ((landing & empty) != 0) {

                    found = true;

                    int captured = Long.numberOfTrailingZeros(enemy);
                    int to = Long.numberOfTrailingZeros(landing);

                    long newWhite = whiteBoard;
                    long newBlack = blackBoard;

                    newBlack &= ~(1L << pos);
                    newBlack |= (1L << to);

                    newWhite &= ~(1L << captured);

                    ArrayList<Integer> nextMove =
                            new ArrayList<>(currentMove);

                    nextMove.set(1, to);
                    nextMove.set(3, nextMove.get(3) + 1);
                    nextMove.add(captured);

                    recursiveCapture(
                            to,
                            false,
                            newWhite,
                            newBlack,
                            nextMove,
                            result
                    );
                }
            }
        }

        // foglia finale
        if (!found && currentMove.get(3) > 0) {
            result.add(currentMove);
        }
    }

    public static ArrayList<ArrayList<Integer>> getCaptures(
            int pos,
            boolean whitesTurn
    ) {

        ArrayList<ArrayList<Integer>> result =
                new ArrayList<>();

        ArrayList<Integer> move =
                new ArrayList<>();

        move.add(pos); // from
        move.add(pos); // to
        move.add(0);   // promotion
        move.add(0);   // captures

        recursiveCapture(
                pos,
                whitesTurn,
                white_pieces,
                black_pieces,
                move,
                result
        );

        return result;
    }

    public static ArrayList<ArrayList<Integer>> get_legal(int pos, boolean whitesTurn, boolean isKing) {
        if (canCapture(whitesTurn)) {
            return getCaptures(pos, whitesTurn);
        } else {
            return simpleMoves(pos, whitesTurn, isKing);
        }
    }

    public static void move(ArrayList<Integer> move, boolean whitesTurn, boolean isKing) {

        int from = move.get(0);
        int to = move.get(1);

        if (whitesTurn) {

            if (isKing) {
                white_kings &= ~(1L << from);
                white_kings |= (1L << to);
            } else {
                white_pieces &= ~(1L << from);
                white_pieces |= (1L << to);
            }

            int captures = move.get(3);

            for (int i = 0; i < captures; i++) {
                int capturedPos = move.get(4 + i);
                black_pieces &= ~(1L << capturedPos);
                black_kings &= ~(1L << capturedPos);
            }

            // Promozione
            if (to <= 63 && to >= 55) {
                white_pieces &= ~(1L << to);
                white_kings |=  (1L << to);
            }

        } else {

            if (isKing) {
                black_kings &= ~(1L << from);
                black_kings |= (1L << to);
            } else {
                black_pieces &= ~(1L << from);
                black_pieces |= (1L << to);
            }

            int captures = move.get(3);

            for (int i = 0; i < captures; i++) {
                int capturedPos = move.get(4 + i);
                white_pieces &= ~(1L << capturedPos);
                white_kings &= ~(1L << capturedPos);
            }

            if (to <= 7 && to >= 0) {
                black_pieces &= ~(1L << to);
                black_kings |=  (1L << to);
            }
        }
    }

    // GRAFICA
    public static void drawBoard() {
        double altezza = 1 / 8.0;
        double larghezza = 1 / 8.0;

        String percorso = "";

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                if ((r + c) % 2 == 0)
                    percorso = "./Assets/darksquare.png";
                else
                    percorso = "./Assets/lightsquare.png";

                double x = c * larghezza;
                double y = r * altezza;

                disegnaImmagineRidimensionata(
                        x + larghezza / 2,
                        y + altezza / 2,
                        percorso,
                        0,
                        larghezza,
                        altezza
                );
            }
        }
    }

    public static void drawPieces(long white, long black) {

        double altezza = 1 / 8.0;
        double larghezza = 1 / 8.0;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                double x = c * larghezza;
                double y = r * altezza;

                if (onSquare(c + r * 8, white)) {
                    disegnaImmagineRidimensionata(x + larghezza / 2, y + altezza / 2, "./Assets/whitepiece.png", 0, larghezza, altezza);
                }
                if (onSquare(c + r * 8, black)) {
                    disegnaImmagineRidimensionata(x + larghezza / 2, y + altezza / 2, "./Assets/blackpiece.png", 0, larghezza, altezza);
                }
            }
        }
    }

    public static void drawHighlight(int pos) {
        double[] coords = posToCoord(pos);

        Color giallo50 = new Color(255, 255, 0, 96);
        double lato = (double) 1 / 8;
        quadratoPieno(coords[0], coords[1], lato, giallo50);
    }

    public static void drawMoves(int pos, ArrayList<ArrayList<Integer>> moves) {
        // Scorre tutte le mosse
        Color grigio50 = new Color(128, 128, 128, 80);
        for (ArrayList<Integer> move: moves) {
            // Se la esiste una mossa con posizione iniziale uguale a quella del pezzo selezionato E non è una cattura
            if (move.get(0) == pos && move.get(3) == -1) {
                // Grafica mosse semplici (cerchio)
                double coords[] = posToCoord(move.get(1));
                double r = (double) 1 / 40;
                cerchioPieno(coords[0], coords[1], r, grigio50);
            } else if (move.get(0) == pos) {
                // Grafica catture (anello)
                double coords[] = posToCoord(move.get(1));
                double r = (double) 1 / 18;
                setColore(grigio50);
                setGrossezza(r / 4);
                cerchio(coords[0], coords[1], r);
            }
        }
    }

    public static void render(
            boolean selected,
            int currentPos,
            ArrayList<ArrayList<Integer>> moves
    ) {

        drawBoard();

        if (selected) {
            drawHighlight(currentPos);
        }

        drawPieces(white_pieces, black_pieces);

        if (selected) {
            drawMoves(currentPos, moves);
        }
    }


    public static void main(String[] args) {

        setFinestra(800, 800, "Dama");
        render(false, 0, new ArrayList<>());


        boolean whitesTurn = true;
        boolean selected = false;
        boolean endTurn = false;
        boolean isKing = false;
        ArrayList<ArrayList<Integer>> moves = new ArrayList<>();

        // GAME LOOP
        while (true) {
            long selected_board = 1L;

            // EVENT HANDLING
            // SELEZIONE
            if (mousePremuto() && !selected) {
                double x = mouseX();
                double y = mouseY();

                current_pos = coordsToPos(x, y);

                isKing = false;

                if (onSquare(current_pos, white_pieces) && whitesTurn) {
                    selected_board = white_pieces;
                }
                else if (onSquare(current_pos, white_kings) && whitesTurn) {
                    selected_board = white_kings;
                    isKing = true;
                }
                else if (onSquare(current_pos, black_pieces) && !whitesTurn) {
                    selected_board = black_pieces;
                }
                else if (onSquare(current_pos, black_kings) && !whitesTurn) {
                    selected_board = black_kings;
                    isKing = true;
                }

                if (onSquare(current_pos, selected_board)) {
                     moves = get_legal(current_pos, whitesTurn, isKing);
                     selected = true;
                }

                render(selected, current_pos, moves);
                ritardo(100);
            }

            // MOSSA
            else if (selected && mousePremuto()) {

                double x = mouseX();
                double y = mouseY();

                int clickedPos = coordsToPos(x, y);

                boolean validMove = false;

                // 1. Controlla se è una mossa valida
                for (ArrayList<Integer> move : moves) {

                    if (move.get(1) == clickedPos) {

                        move(move, whitesTurn, isKing);

                        selected = false;
                        endTurn = true;
                        validMove = true;

                        break;
                    }
                }

                // 2. Se NON è una mossa valida
                if (!validMove) {

                    // Se clicco un ALTRO mio pezzo → cambio selezione
                    if (onSquare(clickedPos, selected_board)) {

                        current_pos = clickedPos;

                        moves = simpleMoves(current_pos, whitesTurn, isKing);

                        render(selected, current_pos, moves);
                    }

                    // Altrimenti deseleziona
                    else {
                        selected = false;

                        render(selected, current_pos, moves);
                    }
                }

                if (endTurn) {

                    whitesTurn = !whitesTurn;
                    endTurn = false;

                    render(selected, current_pos, moves);
                }
            }
        }
    }
}