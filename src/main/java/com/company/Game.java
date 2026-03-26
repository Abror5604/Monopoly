package com.company;

import java.util.ArrayList;
import java.util.List;

public class Game {

    private Board board;
    private Dice dice;
    private List<Player> players;
    private int currentPlayerIndex;
    private boolean gameOver;
    private String lastMessage;
    private boolean awaitingBuyDecision;
    private boolean awaitingJailDecision;
    private Property pendingProperty;
    private boolean pendingDoubles;

    // ── Deal system ──────────────────────────────────────────────────────────
    private boolean awaitingDealResponse;
    private String  dealProposerName;
    private String  dealRecipientName;
    private String  dealOfferedPropertyName; // null if proposer is offering cash
    private int     dealOfferedCash;         // 0 if proposer is offering a property
    private String  dealWantedPropertyName;

    // 8 distinct player colors
    private static final String[] PLAYER_COLORS = {
        "#e74c3c", // red
        "#2980b9", // blue
        "#27ae60", // green
        "#f39c12", // orange
        "#8e44ad", // purple
        "#16a085", // teal
        "#d35400", // dark orange
        "#2c3e50"  // charcoal
    };

    public Game() {
        board = new Board();
        dice  = new Dice();
        players = new ArrayList<>();
        currentPlayerIndex = 0;
        gameOver = false;
        lastMessage = "Game ready.";
        pendingDoubles = false;
        awaitingDealResponse = false;
    }

    // ── SETUP ────────────────────────────────────────────────────────────────
    public void setupPlayers(List<String> names) {
        int count = Math.min(names.size(), 8);
        if (count < 2) { lastMessage = "Need at least 2 players to start."; return; }
        for (int i = 0; i < count; i++) {
            players.add(new Player(names.get(i), PLAYER_COLORS[i]));
        }
        lastMessage = "Game started with " + count + " players! It's "
                + getCurrentPlayer().getName() + "'s turn.";
    }

    // ── DEAL: PROPOSE ────────────────────────────────────────────────────────
    public void proposeDeal(String proposerName, String recipientName,
                            String offeredPropertyName, int offeredCash,
                            String wantedPropertyName) {

        if (awaitingDealResponse) {
            lastMessage = "A deal is already pending. Resolve it first."; return;
        }
        Player proposer  = findPlayer(proposerName);
        Player recipient = findPlayer(recipientName);

        if (proposer == null || recipient == null) { lastMessage = "Invalid players."; return; }
        if (recipient.isBankrupt()) { lastMessage = recipient.getName() + " is bankrupt."; return; }

        boolean offeringProperty = offeredPropertyName != null && !offeredPropertyName.isEmpty();
        if (offeringProperty) {
            Property offered = findProperty(offeredPropertyName);
            if (offered == null || offered.getOwner() != proposer) {
                lastMessage = proposerName + " doesn't own " + offeredPropertyName; return;
            }
        } else {
            if (offeredCash <= 0 || proposer.getBalance() < offeredCash) {
                lastMessage = proposerName + " can't offer $" + offeredCash; return;
            }
        }

        Property wanted = findProperty(wantedPropertyName);
        if (wanted == null || wanted.getOwner() != recipient) {
            lastMessage = recipientName + " doesn't own " + wantedPropertyName; return;
        }

        awaitingDealResponse    = true;
        dealProposerName        = proposerName;
        dealRecipientName       = recipientName;
        dealOfferedPropertyName = offeringProperty ? offeredPropertyName : null;
        dealOfferedCash         = offeringProperty ? 0 : offeredCash;
        dealWantedPropertyName  = wantedPropertyName;

        String offerDesc = offeringProperty ? offeredPropertyName : "$" + offeredCash;
        lastMessage = "💼 DEAL: " + proposerName + " offers " + offerDesc
                + " → " + wantedPropertyName + " from " + recipientName + ". Accept?";
    }

    // ── DEAL: RESPOND ────────────────────────────────────────────────────────
    public void respondDeal(boolean accept) {
        if (!awaitingDealResponse) { lastMessage = "No deal pending."; return; }

        Player proposer  = findPlayer(dealProposerName);
        Player recipient = findPlayer(dealRecipientName);
        Property wanted  = findProperty(dealWantedPropertyName);

        if (!accept) {
            lastMessage = dealRecipientName + " rejected the deal.";
            clearDeal(); return;
        }

        if (proposer == null || recipient == null || wanted == null || wanted.getOwner() != recipient) {
            lastMessage = "Deal is no longer valid."; clearDeal(); return;
        }

        // Recipient gives wanted property to proposer
        recipient.transferProperty(wanted, proposer);

        if (dealOfferedPropertyName != null) {
            Property offered = findProperty(dealOfferedPropertyName);
            if (offered != null && offered.getOwner() == proposer) {
                proposer.transferProperty(offered, recipient);
                lastMessage = "🤝 Deal done! " + dealProposerName + " ↔ " + dealRecipientName
                        + " swapped " + dealOfferedPropertyName + " for " + dealWantedPropertyName + "!";
            } else {
                lastMessage = "Deal failed — offered property no longer available.";
            }
        } else {
            proposer.pay(dealOfferedCash);
            recipient.receive(dealOfferedCash);
            lastMessage = "🤝 Deal done! " + dealProposerName + " paid $" + dealOfferedCash
                    + " to " + dealRecipientName + " for " + dealWantedPropertyName + "!";
        }
        clearDeal();
    }

    private void clearDeal() {
        awaitingDealResponse    = false;
        dealProposerName        = null;
        dealRecipientName       = null;
        dealOfferedPropertyName = null;
        dealOfferedCash         = 0;
        dealWantedPropertyName  = null;
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────
    private Player findPlayer(String name) {
        return players.stream().filter(p -> p.getName().equals(name)).findFirst().orElse(null);
    }
    private Property findProperty(String name) {
        return board.getTiles().stream().filter(p -> p.getName().equals(name)).findFirst().orElse(null);
    }

    // ── TURN LOGIC ───────────────────────────────────────────────────────────
    public void processTurn() {
        Player player = getCurrentPlayer();
        if (player == null || player.isBankrupt()) { nextPlayer(); return; }
        if (player.isInJail()) {
            awaitingJailDecision = true;
            lastMessage = player.getName() + " is in Jail. Pay $50 or roll for doubles?";
            return;
        }
        int roll = dice.roll();
        pendingDoubles = dice.isDoubles();
        player.move(roll);
        Property tile = board.getTile(player.getPosition());
        lastMessage = player.getName() + " rolled " + dice.getDie1() + "+" + dice.getDie2()
                + " and landed on " + tile.getName() + ".";
        handleTile(player, tile);
        if (!awaitingBuyDecision && !gameOver) {
            if (pendingDoubles && !player.isInJail()) {
                lastMessage += " Rolled doubles — roll again!"; pendingDoubles = false;
            } else { pendingDoubles = false; nextPlayer(); }
        }
    }

    public void handleBuyDecision(boolean buy) {
        if (!awaitingBuyDecision || pendingProperty == null) return;
        Player player = getCurrentPlayer();
        if (buy) {
            player.buyProperty(pendingProperty);
            lastMessage = player.getName() + " bought " + pendingProperty.getName()
                    + " for $" + pendingProperty.getPrice() + ".";
        } else {
            lastMessage = player.getName() + " skipped buying " + pendingProperty.getName() + ".";
        }
        awaitingBuyDecision = false;
        pendingProperty = null;
        if (!gameOver) {
            if (pendingDoubles && !player.isInJail()) {
                lastMessage += " Rolled doubles earlier — roll again!"; pendingDoubles = false;
            } else { pendingDoubles = false; nextPlayer(); }
        }
    }

    public void handleJailDecision(boolean payFine) {
        Player player = getCurrentPlayer();
        awaitingJailDecision = false;
        if (payFine) {
            player.pay(50); player.setInJail(false); player.setJailTurns(0);
            lastMessage = player.getName() + " paid $50 and is free! Now rolling...";
            int roll = dice.roll();
            boolean rolledDoubles = dice.isDoubles();
            player.move(roll);
            lastMessage += " Rolled " + dice.getDie1() + "+" + dice.getDie2()
                    + " → landed on " + board.getTile(player.getPosition()).getName() + ".";
            handleTile(player, board.getTile(player.getPosition()));
            if (!awaitingBuyDecision && !gameOver) {
                if (rolledDoubles) lastMessage += " Rolled doubles — roll again!";
                else nextPlayer();
            } else if (awaitingBuyDecision) { pendingDoubles = rolledDoubles; }
        } else {
            int roll = dice.roll();
            if (dice.isDoubles()) {
                player.setInJail(false); player.setJailTurns(0);
                player.move(roll);
                lastMessage = player.getName() + " rolled doubles ("
                        + dice.getDie1() + "+" + dice.getDie2() + ") and escaped jail! Landed on "
                        + board.getTile(player.getPosition()).getName() + ".";
                handleTile(player, board.getTile(player.getPosition()));
                if (!awaitingBuyDecision && !gameOver) nextPlayer();
            } else {
                player.setJailTurns(player.getJailTurns() + 1);
                lastMessage = player.getName() + " rolled " + dice.getDie1() + "+" + dice.getDie2()
                        + " — no doubles. Still in jail. (" + player.getJailTurns() + "/3 turns used)";
                if (player.getJailTurns() >= 3) {
                    player.pay(50); player.setInJail(false); player.setJailTurns(0);
                    lastMessage += " Forced to pay $50 bail after 3 turns.";
                }
                nextPlayer();
            }
        }
    }

    private void handleTile(Player player, Property tile) {
        switch (tile.getType()) {
            case "property": case "railroad": case "utility":
                handleBuyableTile(player, tile); break;
            case "tax":
                lastMessage += " Tax: $" + tile.getRent() + " paid.";
                if (!player.pay(tile.getRent())) {
                    lastMessage += " " + player.getName() + " can't pay tax and is bankrupt!";
                    player.declareBankruptcy();
                }
                break;
            case "special": handleSpecialTile(player, tile); break;
        }
        checkForWinner();
    }

    private void handleBuyableTile(Player player, Property tile) {
        if (tile.isOwned()) {
            if (tile.getOwner() == player) { lastMessage += " You own this — no rent due."; return; }
            int rent = tile.calculateRent();
            if (player.pay(rent)) {
                tile.getOwner().receive(rent);
                lastMessage += " Paid $" + rent + " rent to " + tile.getOwner().getName() + ".";
            } else {
                tile.getOwner().receive(player.getBalance());
                lastMessage += " " + player.getName() + " can't pay $" + rent + " rent and is bankrupt!";
                player.declareBankruptcy();
            }
        } else {
            awaitingBuyDecision = true;
            pendingProperty = tile;
            lastMessage += " " + tile.getName() + " is available for $" + tile.getPrice() + ". Buy or skip?";
        }
    }

    private void handleSpecialTile(Player player, Property tile) {
        switch (tile.getName()) {
            case "Go To Jail": player.goToJail(); pendingDoubles = false; lastMessage += " Go to Jail!"; break;
            case "Chance": handleChance(player); break;
            case "Community Chest": handleCommunityChest(player); break;
            case "Free Parking": lastMessage += " Free Parking — nothing happens."; break;
            default: break;
        }
    }

    private void handleChance(Player player) {
        int card = (int)(Math.random() * 5);
        String[] msgs = {"Advance to GO! Collect $200.", "Bank pays $50 dividend.",
            "Pay school fees of $150.", "Go to Jail!", "Move back 3 spaces."};
        lastMessage += " Chance: " + msgs[card];
        switch (card) {
            case 0: player.setPosition(0); player.receive(200); break;
            case 1: player.receive(50); break;
            case 2: if (!player.pay(150)) { lastMessage += " Bankrupt!"; player.declareBankruptcy(); } break;
            case 3: player.goToJail(); pendingDoubles = false; break;
            case 4:
                int np = Math.max(0, player.getPosition() - 3);
                player.setPosition(np);
                lastMessage += " Moved back to " + board.getTile(np).getName() + ".";
                break;
        }
    }

    private void handleCommunityChest(Player player) {
        int card = (int)(Math.random() * 4);
        String[] msgs = {"Bank error in your favor — collect $200!", "Doctor's fee — pay $50.",
            "Sale of stock — collect $50.", "Go to Jail!"};
        lastMessage += " Community Chest: " + msgs[card];
        switch (card) {
            case 0: player.receive(200); break;
            case 1: if (!player.pay(50)) { lastMessage += " Bankrupt!"; player.declareBankruptcy(); } break;
            case 2: player.receive(50); break;
            case 3: player.goToJail(); pendingDoubles = false; break;
        }
    }

    private void nextPlayer() {
        if (gameOver) return;
        do { currentPlayerIndex = (currentPlayerIndex + 1) % players.size(); }
        while (players.get(currentPlayerIndex).isBankrupt());
    }

    private void checkForWinner() {
        long active = players.stream().filter(p -> !p.isBankrupt()).count();
        if (active == 1) {
            gameOver = true;
            players.stream().filter(p -> !p.isBankrupt()).findFirst()
                    .ifPresent(p -> lastMessage = "🏆 " + p.getName() + " wins the game!");
        }
    }

    // ── GETTERS ──────────────────────────────────────────────────────────────
    public Player getCurrentPlayer()           { return players.isEmpty() ? null : players.get(currentPlayerIndex); }
    public List<Player> getPlayers()           { return players; }
    public List<Property> getBoardTiles()      { return board.getTiles(); }
    public String getLastMessage()             { return lastMessage; }
    public boolean isGameOver()                { return gameOver; }
    public boolean isAwaitingBuyDecision()     { return awaitingBuyDecision; }
    public boolean isAwaitingJailDecision()    { return awaitingJailDecision; }
    public boolean isAwaitingDealResponse()    { return awaitingDealResponse; }
    public String getDealProposerName()        { return dealProposerName; }
    public String getDealRecipientName()       { return dealRecipientName; }
    public String getDealOfferedPropertyName() { return dealOfferedPropertyName; }
    public int getDealOfferedCash()            { return dealOfferedCash; }
    public String getDealWantedPropertyName()  { return dealWantedPropertyName; }
    public String getWinnerName() {
        if (!gameOver) return null;
        return players.stream().filter(p -> !p.isBankrupt()).map(Player::getName).findFirst().orElse(null);
    }
}
