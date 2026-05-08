package com.luis.fuelapp;

import com.luis.fuelapp.entity.enums.StationType;
import com.luis.fuelapp.repository.StationRepository;
import com.luis.fuelapp.service.DataIngestionService;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@Log4j2
@SpringBootApplication
public class FuelappApplication {

	public static void main(String[] args) {
		SpringApplication.run(FuelappApplication.class, args);
	}

	@Bean
	CommandLineRunner run(DataIngestionService ingestionService, StationRepository stationRepository) {
		return args -> {
			// 1. Ejecutar la ingesta
			ingestionService.processAllFiles();

			// 2. Ejecutar y mostrar las consultas requeridas
			log.info("--- RESULTADOS DE LAS CONSULTAS SOLICITADAS ---");

			stationRepository.findCompanyNameWithMostStationsByType(StationType.TERRESTRIAL.name())
					.ifPresent(c -> log.info("1. Empresa con más estaciones terrestres: {}", c));

			stationRepository.findCompanyNameWithMostStationsByType(StationType.MARITIME.name())
					.ifPresent(c -> log.info("2. Empresa con más estaciones marítimas: {}", c));

			stationRepository.findLowestPriceGasolina95Madrid()
					.ifPresent(res -> log.info("3. Gasolina 95 E5 más barata en Madrid: {}", res));

			stationRepository.findLowestPriceGasoleoAAlbacete10km()
					.ifPresent(res -> log.info("4. Gasóleo A más barato (Centro Albacete < 10km): {}", res));

			stationRepository.findProvinceWithMostExpensiveMaritimeGasolina95E5()
					.ifPresent(res -> log.info("5. Provincia con Gasolina 95 E5 marítima más cara: {}", res));

			log.info("-----------------------------------------------");
		};
	}

}
