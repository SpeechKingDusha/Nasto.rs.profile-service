package rs.nasto.app;

import lombok.Generated;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.jms.JmsAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import rs.nasto.api.ApiScanMarker;
import rs.nasto.domain.DomainScanMarker;
import rs.nasto.domain.repository.RepositoryScanMarker;
import rs.nasto.profile.service.integration.billing.IntegrationBillingServiceScanMarker;
import rs.nasto.profile.service.integration.location.IntegrationLocationServiceScanMarker;
import rs.nasto.service.ServiceScanMarker;

@SpringBootApplication(
        scanBasePackageClasses = {
                Runner.class,
                ApiScanMarker.class,
                DomainScanMarker.class,
                ServiceScanMarker.class,
                RepositoryScanMarker.class,
                IntegrationLocationServiceScanMarker.class,
                IntegrationBillingServiceScanMarker.class
        },
        exclude = {
                DataSourceTransactionManagerAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class,
                JmsAutoConfiguration.class
        }
)
@EnableR2dbcRepositories(basePackageClasses = RepositoryScanMarker.class)
@EnableScheduling
public class Runner {

    @Generated
    public static void main(String[] args) {
        SpringApplication.run(Runner.class, args);
    }
}