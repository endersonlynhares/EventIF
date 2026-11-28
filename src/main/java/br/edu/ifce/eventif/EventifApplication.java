package br.edu.ifce.eventif;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

@SpringBootApplication
public class EventifApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventifApplication.class, args);
    }

    @Bean
    Clock clock(@Value("${eventif.time-zone}") String fuso) {
        return Clock.system(ZoneId.of(fuso));
    }

    @Bean
    LocaleResolver localeResolver() {
        return new FixedLocaleResolver(Locale.forLanguageTag("pt-BR"));
    }
}
