package me.sendisz.sndice.managers.dice;

import java.util.UUID;

public class DiceOffer {
    private final UUID sender;
    private final UUID target;
    private final double amount;
    private final long sentAtMillis;

    public DiceOffer(UUID sender, UUID target, double amount) {
        this.sender = sender;
        this.target = target;
        this.amount = amount;
        this.sentAtMillis = System.currentTimeMillis();
    }

    public UUID getSender() {
        return sender;
    }

    public UUID getTarget() {
        return target;
    }

    public double getAmount() {
        return amount;
    }
    public long getSentAtMillis() {
        return sentAtMillis;
    }
}
