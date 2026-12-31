package promo.bot.beedle_deals.model;

/** A channel with the bot it belongs to. */
public record Channel(GroupModel group, Bot bot) {
}
