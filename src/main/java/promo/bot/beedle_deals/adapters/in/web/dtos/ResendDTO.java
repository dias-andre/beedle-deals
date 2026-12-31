package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ResendDTO(@NotEmpty List<@NotNull UUID> channelIds) {
}
