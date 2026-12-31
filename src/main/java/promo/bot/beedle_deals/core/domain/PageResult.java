package promo.bot.beedle_deals.core.domain;

import java.util.List;

public record PageResult<T>(List<T> items, long total) {
}
