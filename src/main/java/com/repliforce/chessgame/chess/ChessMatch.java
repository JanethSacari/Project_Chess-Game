package com.repliforce.chessgame.chess;

import com.repliforce.chessgame.boardgame.Board;
import com.repliforce.chessgame.boardgame.Piece;
import com.repliforce.chessgame.boardgame.Position;
import com.repliforce.chessgame.chess.pieces.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ChessMatch {

    private int turn;
    private Color currentPlayer;
    private Board board;
    private boolean check;
    private boolean checkMate;
    private boolean stalemate;
    private boolean repetition;
    private boolean insufficientMaterial;
    private boolean fiftyMoveRule;
    private int halfmoveClock;
    private ChessPiece enPassantVulnerable;
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private ChessPiece promoted;

    private List<Piece> piecesOnTheBoard = new ArrayList<>();
    private List<Piece> capturedPieces = new ArrayList<>();

    public ChessMatch() {
        board = new Board(8, 8);
        turn = 1;
        currentPlayer = Color.BLUE;
        check = false;
        initialSetup();
        registerPosition();
    }

    public int getTurn() {
        return turn;
    }

    public Color getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean getCheck() {
        return check;
    }

    public boolean getCheckMate() {
        return checkMate;
    }

    public boolean getStalemate() {
        return stalemate;
    }

    public boolean getRepetition() {
        return repetition;
    }

    public boolean getInsufficientMaterial() {
        return insufficientMaterial;
    }

    public boolean getFiftyMoveRule() {
        return fiftyMoveRule;
    }

    public ChessPiece getPromoted() {
        return promoted;
    }

    public ChessPiece getEnPassantVulnerable() {
        return enPassantVulnerable;
    }

    public ChessPiece[][] getPieces() {
        ChessPiece[][] structure = new ChessPiece[board.getRows()][board.getColumns()];
        for (int i=0; i<board.getRows(); i++) {
            for (int j=0; j<board.getColumns(); j++) {
                structure[i][j] = (ChessPiece) board.selectedPiece(i, j);
            }
        }
        return structure;
    }

    public boolean[][] possibleMoves(ChessPosition sourcePosition) {
        Position position = sourcePosition.toPosition();
        validateSourcePosition(position);
        return board.selectedPiece(position).possibleMoves();
    }

    public ChessPiece performChessMove(ChessPosition sourcePosition, ChessPosition targetPosition) {
        Position source = sourcePosition.toPosition();
        Position target = targetPosition.toPosition();
        validateSourcePosition(source);
        validateTargetPosition(source, target);
        Piece capturedPiece = makeMove(source, target);
        if (testCheck(currentPlayer)) {
            undoMove(source, target, capturedPiece);
            throw new ChessException("You can't put yourself in check");
        }
        ChessPiece movedPiece = (ChessPiece) board.selectedPiece(target);

        //Specialmove promotion
        promoted = null;
        if (movedPiece instanceof Pawn) {
            if ((movedPiece.getColor() == Color.BLUE && target.getRow() == 0) ||
                    (movedPiece.getColor() == Color.RED && target.getRow() == 7)){
               promoted = (ChessPiece) board.selectedPiece(target);
               promoted = replacePromotedPiece("Q");
            }
        }

        check = (testCheck(opponent(currentPlayer))) ? true : false;
        Color opponent = opponent(currentPlayer);
        if (testCheck(opponent)) {
            if (testNoLegalMoves(opponent)) {
                checkMate = true;
            } else {
                nextTurn();
            }
        } else if (testNoLegalMoves(opponent)) {
            stalemate = true;
            nextTurn();
        } else {
            nextTurn();
        }
        // Specialmove en passant
        if (movedPiece instanceof Pawn && (target.getRow() == source.getRow() - 2 || target.getRow() == source.getRow() + 2)) {
            enPassantVulnerable = movedPiece;
        } else {
            enPassantVulnerable = null;
        }

        registerPosition();
        if (testInsufficientMaterial()) {
            insufficientMaterial = true;
        }
        halfmoveClock = movedPiece instanceof Pawn || capturedPiece != null
                ? 0 : halfmoveClock + 1;
        if (halfmoveClock >= 100 && !checkMate) {
            fiftyMoveRule = true;
        }
        return (ChessPiece) capturedPiece;
    }

    public ChessPiece replacePromotedPiece(String type) {
        if (promoted == null) {
            throw new IllegalStateException("There is no piece to be promoted");
        }
        if (!type.equals("B") && !type.equals("H") && !type.equals("N")
                && !type.equals("R") && !type.equals("Q")) {
            return promoted;
        }

        Position pos = promoted.getChessPosition().toPosition();
        Piece piece = board.removePiece(pos);
        piecesOnTheBoard.remove(piece);

        ChessPiece newPiece = newPiece(type, promoted.getColor());
        board.placePiece(newPiece, pos);
        piecesOnTheBoard.add(newPiece);

        return newPiece;
    }

    private  ChessPiece newPiece(String type, Color color) {
        if (type.equals("B")) return new Bishop(board, color);
        if (type.equals("H") || type.equals("N")) return new Knight(board, color);
        if (type.equals("Q")) return new Queen(board, color);
        return new Rook(board, color);
    }

    private Piece makeMove(Position source, Position target){
        ChessPiece movedPiece = (ChessPiece) board.removePiece(source);
        movedPiece.increaseMoveCount();
        Piece capturedPiece = board.removePiece(target);
        board.placePiece(movedPiece, target);

        if (capturedPiece != null) {
            piecesOnTheBoard.remove(capturedPiece);
            capturedPieces.add(capturedPiece);
        }

        //Specialmove castling kingside rook
        if (movedPiece instanceof King && target.getColumn() == source.getColumn() + 2) {
            Position sourceT = new Position(source.getRow(), source.getColumn() + 3);
            Position targetT = new Position(source.getRow(), source.getColumn() + 1);
            ChessPiece rook =  (ChessPiece) board.removePiece(sourceT);
            board.placePiece(rook, targetT);
            rook.increaseMoveCount();
        }
        //Specialmove castling queenside rook
        if (movedPiece instanceof King && target.getColumn() == source.getColumn() - 2) {
            Position sourceT = new Position(source.getRow(), source.getColumn() - 4);
            Position targetT = new Position(source.getRow(), source.getColumn() - 1);
            ChessPiece rook =  (ChessPiece) board.removePiece(sourceT);
            board.placePiece(rook, targetT);
            rook.increaseMoveCount();
        }
        //Specialmove en passant
        if (movedPiece instanceof Pawn) {
            if (source.getColumn() != target.getColumn() && capturedPiece == null) {
                Position pawnPosition;
                if (movedPiece.getColor() == Color.BLUE) {
                    pawnPosition = new Position(target.getRow() + 1, target.getColumn());
                } else {
                    pawnPosition = new Position(target.getRow() - 1, target.getColumn());
                }
                capturedPiece = board.removePiece(pawnPosition);
                capturedPieces.add(capturedPiece);
                piecesOnTheBoard.remove(capturedPiece);
            }
        }

        return capturedPiece;
    }

    private boolean testInsufficientMaterial() {
        int minorPieces = 0;
        Integer bishopSquareColor = null;

        for (Piece piece : piecesOnTheBoard) {
            ChessPiece chessPiece = (ChessPiece) piece;
            if (chessPiece instanceof Pawn
                    || chessPiece instanceof Rook
                    || chessPiece instanceof Queen) {
                return false;
            }
            if (chessPiece instanceof Knight) {
                minorPieces++;
            } else if (chessPiece instanceof Bishop) {
                minorPieces++;
                Position position = chessPiece.getChessPosition().toPosition();
                int squareColor = (position.getRow() + position.getColumn()) % 2;
                if (bishopSquareColor == null) {
                    bishopSquareColor = squareColor;
                } else if (!bishopSquareColor.equals(squareColor)) {
                    return false;
                }
            }
        }

        return minorPieces <= 1
                || (minorPieces > 1 && bishopSquareColor != null
                && piecesOnTheBoard.stream().allMatch(piece ->
                piece instanceof King || piece instanceof Bishop));
    }

    private void registerPosition() {
        StringBuilder positionKey = new StringBuilder();
        positionKey.append(currentPlayer).append('|');
        for (Piece piece : piecesOnTheBoard) {
            ChessPiece chessPiece = (ChessPiece) piece;
            Position position = chessPiece.getChessPosition().toPosition();
            positionKey.append(chessPiece.getColor()).append(':')
                    .append(chessPiece.getClass().getSimpleName()).append(':')
                    .append(position.getRow()).append(':')
                    .append(position.getColumn()).append(':')
                    .append(chessPiece instanceof King || chessPiece instanceof Rook
                            ? chessPiece.getMoveCount() : 0).append('|');
        }
        if (enPassantVulnerable != null) {
            Position position = enPassantVulnerable.getChessPosition().toPosition();
            positionKey.append("EP:").append(position.getRow()).append(':')
                    .append(position.getColumn()).append('|');
        }

        String key = positionKey.toString();
        int count = positionCounts.merge(key, 1, Integer::sum);
        if (count >= 3) {
            repetition = true;
        }
    }

    private void undoMove(Position source, Position target, Piece capturedPiece) {
        ChessPiece piece = (ChessPiece) board.removePiece(target);
        piece.decreaseMoveCount();
        board.placePiece(piece, source);

        if (capturedPiece != null) {
            board.placePiece(capturedPiece, target);
            capturedPieces.remove(capturedPiece);
            piecesOnTheBoard.add(capturedPiece);
        }

        //Specialmove castling kingside rook
        if (piece instanceof King && target.getColumn() == source.getColumn() + 2) {
            Position sourceT = new Position(source.getRow(), source.getColumn() + 3);
            Position targetT = new Position(source.getRow(), source.getColumn() + 1);
            ChessPiece rook =  (ChessPiece) board.removePiece(targetT);
            board.placePiece(rook, sourceT);
            rook.decreaseMoveCount();
        }
        //Specialmove castling queenside rook
        if (piece instanceof King && target.getColumn() == source.getColumn() - 2) {
            Position sourceT = new Position(source.getRow(), source.getColumn() - 4);
            Position targetT = new Position(source.getRow(), source.getColumn() - 1);
            ChessPiece rook =  (ChessPiece) board.removePiece(targetT);
            board.placePiece(rook, sourceT);
            rook.decreaseMoveCount();
        }
        //Specialmove en passant
        if (piece instanceof Pawn) {
            if (source.getColumn() != target.getColumn() && capturedPiece == enPassantVulnerable) {
                ChessPiece pawn = (ChessPiece) board.removePiece(target);
                Position pawnPosition;
                if (piece.getColor() == Color.BLUE) {
                    pawnPosition = new Position(3, target.getColumn());
                } else {
                    pawnPosition = new Position(4, target.getColumn());
                }
                board.placePiece(pawn, pawnPosition);
            }
        }
    }

    private void validateSourcePosition(Position position) {
        if (!board.thereIsAPiece(position)) {
            throw new ChessException("There is no piece on source position!");
        }
        if (currentPlayer != ((ChessPiece) board.selectedPiece(position)).getColor()) {
            throw new ChessException("The chosen piece is not yours!");
        }
        if (!board.selectedPiece(position).isThereAnyPossibleMove()) {
            throw new ChessException("There is no possible moves for the chosen piece!");
        }
    }

    private void validateTargetPosition(Position source, Position target) {
        if (!board.selectedPiece(source).possibleMove(target)) {
            throw new ChessException("The chosen piece can't move to target position!");
        }
    }

    private void nextTurn() {
        turn ++;
        currentPlayer = (currentPlayer == Color.BLUE) ? Color.RED : Color.BLUE;
    }

    private Color opponent(Color color) {
        return (color == Color.BLUE) ? Color.RED : Color.BLUE;
    }

    private ChessPiece king(Color color) {
        List<Piece> kings = piecesOnTheBoard.stream().filter(x -> ((ChessPiece)x).getColor() == color).collect(Collectors.toList());
        for (Piece piece : kings) {
            if (piece instanceof King) {
                return (ChessPiece) piece;
            }
        }
        throw new IllegalStateException("There is no " + color + " king on the board");
    }

    private boolean testCheck(Color color) {
        Position kingPosition = king(color).getChessPosition().toPosition();
        List<Piece> opponentPieces = piecesOnTheBoard.stream().filter(x -> ((ChessPiece)x).getColor() == opponent(color)).collect(Collectors.toList());
        for (Piece piece : opponentPieces) {
            boolean[][] structure = piece.possibleMoves();
            if(structure[kingPosition.getRow()][kingPosition.getColumn()]) {
                return true;
            }
        }
        return false;
    }

    private boolean testNoLegalMoves(Color color) {
        List<Piece> pieces = piecesOnTheBoard.stream()
                .filter(piece -> ((ChessPiece) piece).getColor() == color)
                .collect(Collectors.toList());
        for (Piece piece : pieces) {
            boolean[][] moves = piece.possibleMoves();
            for (int i = 0; i < board.getRows(); i++) {
                for (int j = 0; j < board.getColumns(); j++) {
                    if (moves[i][j]) {
                        Position source = ((ChessPiece) piece).getChessPosition().toPosition();
                        Position target = new Position(i, j);
                        Piece capturedPiece = makeMove(source, target);
                        boolean leavesKingInCheck = testCheck(color);
                        undoMove(source, target, capturedPiece);
                        if (!leavesKingInCheck) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private void  placeNewPiece(char column, int row, ChessPiece piece) {
        board.placePiece(piece, new ChessPosition(column, row).toPosition());
        piecesOnTheBoard.add(piece);
    }

    private void initialSetup() {
        placeNewPiece('a', 1, new Rook(board, selectColor("BLUE")));
        placeNewPiece('b', 1, new Knight(board, Color.BLUE));
        placeNewPiece('c', 1, new Bishop(board, Color.BLUE));
        placeNewPiece('d', 1, new Queen(board, Color.BLUE));
        placeNewPiece('e', 1, new King(board, Color.BLUE, this));
        placeNewPiece('f', 1, new Bishop(board, Color.BLUE));
        placeNewPiece('g', 1, new Knight(board, Color.BLUE));
        placeNewPiece('h', 1, new Rook(board, Color.BLUE));
        placeNewPiece('a', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('b', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('c', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('d', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('e', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('f', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('g', 2, new Pawn(board, Color.BLUE, this));
        placeNewPiece('h', 2, new Pawn(board, Color.BLUE, this));

        placeNewPiece('a', 8, new Rook(board, Color.RED));
        placeNewPiece('b', 8, new Knight(board, Color.RED));
        placeNewPiece('c', 8, new Bishop(board, Color.RED));
        placeNewPiece('d', 8, new Queen(board, Color.RED));
        placeNewPiece('e', 8, new King(board, Color.RED, this));
        placeNewPiece('f', 8, new Bishop(board, Color.RED));
        placeNewPiece('g', 8, new Knight(board, Color.RED));
        placeNewPiece('h', 8, new Rook(board, Color.RED));
        placeNewPiece('a', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('b', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('c', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('d', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('e', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('f', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('g', 7, new Pawn(board, Color.RED, this));
        placeNewPiece('h', 7, new Pawn(board, Color.RED, this));

    }

    private Color selectColor(String color){
        return Color.valueOf(color);
    }

}
