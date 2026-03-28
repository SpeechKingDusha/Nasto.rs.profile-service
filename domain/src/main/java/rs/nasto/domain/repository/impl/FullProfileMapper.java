package rs.nasto.domain.repository.impl;

import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import org.springframework.stereotype.Component;
import rs.nasto.domain.model.AccountType;
import rs.nasto.domain.model.ProfileStatus;
import rs.nasto.domain.model.FullProfile;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.BiFunction;

@Component
public class FullProfileMapper implements BiFunction<Row, RowMetadata, FullProfile> {

    @Override
    public FullProfile apply(Row row, RowMetadata metadata) {
        return FullProfile.builder()
                .userId(row.get("user_id", UUID.class))
                .status(ProfileStatus.valueOf(row.get("status", String.class)))
                .accountType(AccountType.valueOf(row.get("account_type", String.class)))
                .createdAt(row.get("created_at", LocalDateTime.class))
                .updatedAt(row.get("updated_at", LocalDateTime.class))
                .adminComment(row.get("admin_comment", String.class))
                // Базовые поля
                .poslovnoIme(row.get("poslovno_ime", String.class))
                .pib(row.get("pib", String.class))
                .maticniBroj(row.get("maticni_broj", String.class))
                .adresaSedista(row.get("adresa_sedista", String.class))
                .email(row.get("email", String.class))
                .sifraDelatnosti(row.get("sifra_delatnosti", String.class))
                .tekuciRacun(row.get("tekuci_racun", String.class))
                // Специфичные поля (могут быть null)
                .zakonskiZastupnik(row.get("zakonski_zastupnik", String.class))
                .osnovniKapital(row.get("osnovni_kapital", Double.class))
                .imePrezimeVlasnika(row.get("ime_prezime_vlasnika", String.class))
                .jmbgIliPasos(row.get("jmbg_ili_pasos", String.class))
                .build();
    }
}