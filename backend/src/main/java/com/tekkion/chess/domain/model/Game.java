package com.tekkion.chess.domain.model;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Game {
    private final String id;
    private Board board;
    private Player currentPlayer;
    private GameState state;
    private final List<Move> moveHistory;
    private final List<Board> boardHistory;

    public Game(Board board) {
        this.id = UUID.randomUUID().toString();
        this.board = board;
        this.currentPlayer = Player.WHITE;
        this.state = GameState.ONGOING;
        this.moveHistory = new ArrayList<>();
        this.boardHistory = new ArrayList<>();
    }

    public String getId() { return id; }
    public Board getBoard() { return board; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public GameState getState() { return state; }
    public List<Move> getMoveHistory() { return moveHistory; }
    public List<Board> getBoardHistory() { return boardHistory; }

    public void setBoard(Board board) { this.board = board; }
    public void setCurrentPlayer(Player currentPlayer) { this.currentPlayer = currentPlayer; }
    public void setState(GameState state) { this.state = state; }
    public void addMove(Move move) { this.moveHistory.add(move); }
}
