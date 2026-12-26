package promo.bot.beedle_deals.adapters.in.web.dtos;

import java.util.List;

public record PageDTO<T>(List<T> items, int page, int size, long total) {
}
