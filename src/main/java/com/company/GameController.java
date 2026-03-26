package com.company;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class GameController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private Game game;

    @MessageMapping("/startGame")
    public void startGame(Map<String, Object> payload) {
        game = new Game();
        @SuppressWarnings("unchecked")
        java.util.List<String> playerNames = (java.util.List<String>) payload.get("players");
        game.setupPlayers(playerNames);
        broadcast(game.getLastMessage());
    }

    @MessageMapping("/rollDice")
    public void rollDice() {
        if (game == null) return;
        game.processTurn();
        broadcast(game.getLastMessage());
    }

    @MessageMapping("/buyProperty")
    public void buyProperty() {
        if (game == null) return;
        game.handleBuyDecision(true);
        broadcast(game.getLastMessage());
    }

    @MessageMapping("/skipBuy")
    public void skipBuy() {
        if (game == null) return;
        game.handleBuyDecision(false);
        broadcast(game.getLastMessage());
    }

    @MessageMapping("/payJailFine")
    public void payJailFine() {
        if (game == null) return;
        game.handleJailDecision(true);
        broadcast(game.getLastMessage());
    }

    @MessageMapping("/rollForDoubles")
    public void rollForDoubles() {
        if (game == null) return;
        game.handleJailDecision(false);
        broadcast(game.getLastMessage());
    }

    // Deal: propose
    // Payload: { proposer, recipient, offeredProperty (optional), offeredCash (optional), wantedProperty }
    @MessageMapping("/proposeDeal")
    public void proposeDeal(Map<String, Object> payload) {
        if (game == null) return;
        String proposer         = (String) payload.get("proposer");
        String recipient        = (String) payload.get("recipient");
        String offeredProperty  = (String) payload.getOrDefault("offeredProperty", "");
        int    offeredCash      = payload.containsKey("offeredCash")
                                    ? ((Number) payload.get("offeredCash")).intValue() : 0;
        String wantedProperty   = (String) payload.get("wantedProperty");
        game.proposeDeal(proposer, recipient, offeredProperty, offeredCash, wantedProperty);
        broadcast(game.getLastMessage());
    }

    // Deal: accept
    @MessageMapping("/acceptDeal")
    public void acceptDeal() {
        if (game == null) return;
        game.respondDeal(true);
        broadcast(game.getLastMessage());
    }

    // Deal: reject
    @MessageMapping("/rejectDeal")
    public void rejectDeal() {
        if (game == null) return;
        game.respondDeal(false);
        broadcast(game.getLastMessage());
    }

    private void broadcast(String message) {
        GameState state = GameState.from(game);
        state.message = message;
        messagingTemplate.convertAndSend("/topic/game", state);
    }
}
