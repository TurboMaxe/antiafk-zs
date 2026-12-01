package io.turbo.antiAFKZS.config.types;

import de.exlll.configlib.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public record TimerLength(
        long value,
        TimeUnit unit
) {

    public Long asMillis() {
       return unit().toMillis(value);
    }
}
