package io.turbo.antiAFKZS.config.types;

import de.exlll.configlib.Configuration;

@Configuration
public record IgnoredPlayer(
       String name
) {

    public static IgnoredPlayer of(String name) {
       return new IgnoredPlayer(name);
    }
}
