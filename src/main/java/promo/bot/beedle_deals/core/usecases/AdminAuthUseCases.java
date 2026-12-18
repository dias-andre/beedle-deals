package promo.bot.beedle_deals.core.usecases;

public interface AdminAuthUseCases {
    void setup(String password);
    boolean verifyPassword(String password);
}
