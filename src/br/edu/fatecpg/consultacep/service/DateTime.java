package br.edu.fatecpg.consultacep.service;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateTime{
    public static String obterHoraZona() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        ZonedDateTime hora = ZonedDateTime.now(ZoneId.of("America/Sao_Paulo"));
        return dtf.format(hora);
    }
}
