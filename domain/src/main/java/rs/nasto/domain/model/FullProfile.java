package rs.nasto.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class FullProfile {
    // Ядро (из ProfileEntity)
    UUID userId;
    ProfileStatus status;
    AccountType accountType;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    String adminComment;

    // Общие данные (из PravnoLiceDetailsEntity)
    String poslovnoIme;
    String maticniBroj;
    String pib;
    String adresaSedista;
    String email;
    String sifraDelatnosti;
    String tekuciRacun;

    // Специфика (из DooDetailsEntity или PreduzetnikDetailsEntity)
    String zakonskiZastupnik;
    Double osnovniKapital;
    String imePrezimeVlasnika;
    String jmbgIliPasos;
}