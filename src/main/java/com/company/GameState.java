package com.company;

import java.util.List;
import java.util.stream.Collectors;

public class GameState {

    public String currentPlayerName;
    public String message;
    public boolean gameOver;
    public String winner;
    public boolean awaitingBuyDecision;
    public boolean awaitingJailDecision;

    // Deal state sent to frontend so it can render the accept/reject UI
    public boolean awaitingDealResponse;
    public String dealProposerName;
    public String dealRecipientName;
    public String dealOfferedPropertyName;
    public int    dealOfferedCash;
    public String dealWantedPropertyName;

    public List<PlayerState> players;
    public List<TileState>   board;

    public static class PlayerState {
        public String name;
        public String color;          // hex color replaces emoji token
        public int    balance;
        public int    position;
        public boolean inJail;
        public boolean bankrupt;
        public List<String> ownedProperties;
    }

    public static class TileState {
        public int    position;
        public String name;
        public String type;
        public String colorGroup;
        public int    price;
        public int    rent;
        public String ownerName;
        public String ownerColor;    // hex color of the owner — used to paint the tile
    }

    public static GameState from(Game game) {
        GameState state = new GameState();
        state.message   = game.getLastMessage();
        state.gameOver  = game.isGameOver();
        state.winner    = game.getWinnerName();

        Player current = game.getCurrentPlayer();
        state.currentPlayerName = (current != null) ? current.getName() : "";

        state.awaitingBuyDecision  = game.isAwaitingBuyDecision();
        state.awaitingJailDecision = game.isAwaitingJailDecision();

        // Deal state
        state.awaitingDealResponse    = game.isAwaitingDealResponse();
        state.dealProposerName        = game.getDealProposerName();
        state.dealRecipientName       = game.getDealRecipientName();
        state.dealOfferedPropertyName = game.getDealOfferedPropertyName();
        state.dealOfferedCash         = game.getDealOfferedCash();
        state.dealWantedPropertyName  = game.getDealWantedPropertyName();

        // Players
        state.players = game.getPlayers().stream().map(p -> {
            PlayerState ps  = new PlayerState();
            ps.name         = p.getName();
            ps.color        = p.getColor();
            ps.balance      = p.getBalance();
            ps.position     = p.getPosition();
            ps.inJail       = p.isInJail();
            ps.bankrupt     = p.isBankrupt();
            ps.ownedProperties = p.getProperties().stream()
                    .map(Property::getName).collect(Collectors.toList());
            return ps;
        }).collect(Collectors.toList());

        // Board tiles — include ownerColor so frontend can paint tiles
        state.board = game.getBoardTiles().stream().map((Property tile) -> {
            TileState ts  = new TileState();
            ts.name       = tile.getName();
            ts.type       = tile.getType();
            ts.colorGroup = tile.getColorGroup();
            ts.price      = tile.getPrice();
            ts.rent       = tile.getRent();
            ts.ownerName  = tile.getOwner() != null ? tile.getOwner().getName() : null;
            ts.ownerColor = tile.getOwner() != null ? tile.getOwner().getColor() : null;
            return ts;
        }).collect(Collectors.toList());

        for (int i = 0; i < state.board.size(); i++) {
            state.board.get(i).position = i;
        }

        return state;
    }
}
