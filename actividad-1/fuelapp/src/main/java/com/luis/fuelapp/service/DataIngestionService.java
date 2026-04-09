package com.luis.fuelapp.service;

import com.luis.fuelapp.entity.Company;
import com.luis.fuelapp.entity.FuelPrice;
import com.luis.fuelapp.entity.FuelType;
import com.luis.fuelapp.entity.Location;
import com.luis.fuelapp.entity.Station;
import com.luis.fuelapp.entity.enums.StationType;
import com.luis.fuelapp.repository.CompanyRepository;
import com.luis.fuelapp.repository.FuelTypeRepository;
import com.luis.fuelapp.repository.StationRepository;
import org.apache.poi.ss.usermodel.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
@Slf4j
@Service
@RequiredArgsConstructor
public class DataIngestionService {

    private final StationRepository stationRepository;
    private final CompanyRepository companyRepository;
    private final FuelTypeRepository fuelTypeRepository;

    @Value("${app.ingestion.terrestrial-file}")
    private String terrestrialFilePath;

    @Value("${app.ingestion.maritime-file}")
    private String maritimeFilePath;

    // Cache local para evitar consultas constantes a BBDD durante la inserción batch
    private final Map<String, Long> companyCache = new HashMap<>();
    private final Map<String, Long> fuelTypeCache = new HashMap<>();

    @Transactional
    public void processAllFiles() {
        log.info("Iniciando la ingesta de datos...");

        try {
            processFile(terrestrialFilePath, StationType.TERRESTRIAL);
            processFile(maritimeFilePath, StationType.MARITIME);
            log.info("¡Ingesta de datos completada exitosamente!");
        } catch (Exception e) {
            log.error("Error crítico durante la ingesta de datos", e);
            throw new RuntimeException("Fallo en la ingesta", e);
        }
    }

    private void processFile(String filePath, StationType stationType) throws Exception {
        log.info("Procesando archivo Excel: {} (Tipo: {})", filePath, stationType);
        ClassPathResource resource = new ClassPathResource(filePath);

        // Apache POI maneja automáticamente tanto .xls como .xlsx gracias al WorkbookFactory
        try (InputStream is = resource.getInputStream();
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            // Saltar las 3 primeras líneas de metadatos del Ministerio
            for (int i = 0; i < 3; i++) {
                if (rowIterator.hasNext()) rowIterator.next();
            }

            // Leer cabecera (Fila 4)
            if (!rowIterator.hasNext()) throw new IllegalArgumentException("El archivo Excel está vacío.");
            Row headerRow = rowIterator.next();
            List<String> headers = new ArrayList<>();
            DataFormatter dataFormatter = new DataFormatter();

            for (Cell cell : headerRow) {
                headers.add(dataFormatter.formatCellValue(cell).trim());
            }
            String[] headerArray = headers.toArray(new String[0]);

            List<Station> stationsToSave = new ArrayList<>();

            // Leer datos
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                List<String> rowData = new ArrayList<>();

                // Iteramos exactamente el número de columnas de la cabecera
                for (int c = 0; c < headers.size(); c++) {
                    Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    rowData.add(dataFormatter.formatCellValue(cell).trim());
                }

                // Ignorar líneas en blanco o inválidas
                if (rowData.size() < 10 || rowData.get(0).isEmpty()) continue;

                Station station = mapToStation(rowData.toArray(new String[0]), headerArray, stationType);
                if (station != null) {
                    stationsToSave.add(station);
                }

                // Guardar en lotes de 1000 para optimizar memoria (Batch Insert)
                if (stationsToSave.size() >= 1000) {
                    stationRepository.saveAll(stationsToSave);
                    stationsToSave.clear();
                }
            }

            // Guardar el resto que haya quedado en memoria
            if (!stationsToSave.isEmpty()) {
                stationRepository.saveAll(stationsToSave);
            }
        }
    }

    private Station mapToStation(String[] data, String[] header, StationType type) {
        try {
            // Variables temporales a rellenar dinámicamente
            String province = "";
            String municipality = "";
            String locality = "";
            String postalCode = "";
            String address = "";
            String margin = null; // null por defecto porque marítimos no tienen margen
            Double longitude = 0.0;
            Double latitude = 0.0;
            LocalDateTime lastUpdate = LocalDateTime.now();
            String companyName = "DESCONOCIDO";
            String schedule = "";

            Station station = Station.builder().type(type).build();

            // Buscamos 100% dinámicamente según el nombre de la cabecera
            for (int i = 0; i < header.length; i++) {
                if (i >= data.length) break;

                String colHeader = header[i].trim();
                String val = data[i].trim();

                if (colHeader.equalsIgnoreCase("Provincia")) province = val;
                else if (colHeader.equalsIgnoreCase("Municipio")) municipality = val;
                else if (colHeader.equalsIgnoreCase("Localidad")) locality = val;
                else if (colHeader.equalsIgnoreCase("Código postal")) postalCode = val;
                else if (colHeader.equalsIgnoreCase("Dirección")) address = val;
                else if (colHeader.equalsIgnoreCase("Margen")) margin = val.isEmpty() ? null : val;
                else if (colHeader.equalsIgnoreCase("Longitud")) longitude = parseDouble(val);
                else if (colHeader.equalsIgnoreCase("Latitud")) latitude = parseDouble(val);
                else if (colHeader.equalsIgnoreCase("Rótulo")) companyName = val.isEmpty() ? "INDEPENDIENTE" : val;
                else if (colHeader.equalsIgnoreCase("Horario")) schedule = val;
                else if (colHeader.equalsIgnoreCase("Toma de datos")) {
                    try {
                        lastUpdate = LocalDateTime.parse(val, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                    } catch (Exception ignored) {}
                }
                // Extraer dinámicamente todos los precios
                else if (colHeader.startsWith("Precio") && !val.isEmpty()) {
                    BigDecimal price = parseBigDecimal(val);
                    if (price != null) {
                        Long fuelTypeId = getOrCreateFuelType(colHeader);
                        station.addPrice(FuelPrice.builder()
                                .fuelTypeId(fuelTypeId)
                                .price(price)
                                .build());
                    }
                }
            }

            Long companyId = getOrCreateCompany(companyName);

            Location location = Location.builder()
                    .province(province).municipality(municipality).locality(locality)
                    .postalCode(postalCode).address(address)
                    .latitude(latitude).longitude(longitude)
                    .build();

            station.setCompanyId(companyId);
            station.setLocation(location);
            station.setMargin(margin);
            station.setSchedule(schedule);
            station.setLastUpdate(lastUpdate);

            return station;
        } catch (Exception e) {
            log.debug("Línea ignorada por error de formato: {}", Arrays.toString(data));
            return null;
        }
    }

    private Long getOrCreateCompany(String name) {
        return companyCache.computeIfAbsent(name, key -> {
            Optional<Company> existing = companyRepository.findByName(key);
            if (existing.isPresent()) return existing.get().getId();
            return companyRepository.save(Company.builder().name(key).build()).getId();
        });
    }

    private Long getOrCreateFuelType(String name) {
        return fuelTypeCache.computeIfAbsent(name, key -> {
            Optional<FuelType> existing = fuelTypeRepository.findByName(key);
            if (existing.isPresent()) return existing.get().getId();
            return fuelTypeRepository.save(FuelType.builder().name(key).build()).getId();
        });
    }

    private Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        return Double.parseDouble(value.trim().replace(",", "."));
    }

    private BigDecimal parseBigDecimal(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return new BigDecimal(value.trim().replace(",", "."));
    }
}