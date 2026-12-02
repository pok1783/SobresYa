package com.saboresya.config;

import com.saboresya.dominio.fachada.ServicioPedidos;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Unico lugar donde Spring toca el dominio: lee application.properties, crea el Clock y expone el
 * ServicioPedidos como bean. El ensamblaje y los datos de ejemplo estan en {@link Ensamblador}.
 */
@Configuration
public class SaboresyaConfig {

    @Bean
    public Clock reloj(@Value("${saboresya.zona-horaria:America/Bogota}") String zona,
                       @Value("${saboresya.hora-fija:}") String horaFija) {
        ZoneId id = ZoneId.of(zona);
        if (horaFija == null || horaFija.isBlank()) {
            return Clock.system(id);
        }
        // Util para pruebas y sustentacion: congela la hora (por ejemplo 15:00)
        return Clock.fixed(LocalDate.now(id).atTime(LocalTime.parse(horaFija)).atZone(id).toInstant(), id);
    }

    @Bean
    public ServicioPedidos servicioPedidos(Clock reloj,
                                           @Value("${saboresya.monto-minimo:15000}") int montoMinimo,
                                           @Value("${saboresya.max-platos:10}") int maxPlatos,
                                           @Value("${saboresya.edad-minima:18}") int edadMinima,
                                           @Value("${saboresya.envio-gratis-desde:50000}") int envioGratisDesde,
                                           @Value("${saboresya.latencia-carta-ms:150}") long latenciaCartaMs) {
        Ensamblador.Parametros parametros =
                new Ensamblador.Parametros(montoMinimo, maxPlatos, edadMinima, envioGratisDesde, latenciaCartaMs);
        Logger avisos = Logger.getLogger("saboresya.avisos");
        return Ensamblador.crear(parametros, reloj, avisos::info).servicio();
    }
}
