package io.turbo.antiAFKZS.config.types;

import de.exlll.configlib.Configuration;

import java.util.UUID;

@Configuration
public record IgnoredPlayer(
       String name,
       UUID id
) {}
