package cz.muni.fi.pa165.planeservice.infrastructure.persistence;

import cz.muni.fi.pa165.planeservice.domain.model.Plane;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneModel;
import cz.muni.fi.pa165.planeservice.domain.model.PlaneStatus;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PlaneDataInitializer {

    @Bean
    ApplicationRunner planeSeedDataLoader(PlaneModelJpaRepository planeModelJpa, PlaneJpaRepository planeJpa) {
        return args -> {
            if (planeModelJpa.count() > 0) {
                return;
            }

            List<PlaneModel> models = planeModelJpa.saveAll(List.of(
                    new PlaneModel(null, "Boeing", "737-800", 189, 5400, 840),
                    new PlaneModel(null, "Airbus", "A320", 180, 6100, 830),
                    new PlaneModel(null, "Airbus", "A380", 555, 15200, 900),
                    new PlaneModel(null, "Embraer", "E175", 88, 3700, 830),
                    new PlaneModel(null, "Cessna", "172", 4, 1300, 230)
            ));

            planeJpa.saveAll(List.of(
                    new Plane(null, "OK-ABC", models.get(0), PlaneStatus.AVAILABLE, null),
                    new Plane(null, "D-AIZY", models.get(1), PlaneStatus.AVAILABLE, null),
                    new Plane(null, "G-XLEA", models.get(2), PlaneStatus.AVAILABLE, null),
                    new Plane(null, "N123EV", models.get(3), PlaneStatus.AVAILABLE, null),
                    new Plane(null, "N5678C", models.get(4), PlaneStatus.AVAILABLE, null)
            ));
        };
    }
}
