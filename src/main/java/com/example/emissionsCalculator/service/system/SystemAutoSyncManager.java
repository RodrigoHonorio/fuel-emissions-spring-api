package com.example.emissionsCalculator.service.system;

import com.example.emissionsCalculator.repository.weather.HourlyWeatherRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemAutoSyncManager implements CommandLineRunner {

    private final MasterDataSyncService masterDataSyncService;
    private final HourlyWeatherRecordRepository weatherRepository;

    @Override
    public void run(String... args) {
        log.info("🔍 [STARTUP GAP CHECK] Checking integrity e time gaps in the database...");
        try {
            LocalDateTime latestWeatherTime = weatherRepository.findFirstByOrderByForecastTimestampDesc()
                    .map(w -> w.getForecastTimestamp())
                    .orElse(null);

            LocalDateTime now = LocalDateTime.now();

            if (latestWeatherTime == null) {
                log.warn("⚠️ No weather records found. Running full bootstrap pipeline...");
                masterDataSyncService.executeFullDataPipeline();
            } else {
                long hoursBetween = ChronoUnit.HOURS.between(latestWeatherTime, now);
                if (hoursBetween > 2) {
                    log.warn("⚠️ Detected a time gap of {} hours in the data weather (Last: {}). Updating...", hoursBetween, latestWeatherTime);
                    masterDataSyncService.executeFullDataPipeline();
                } else {
                    log.info("✅ Data weather updated até {}. No gap critical detected at startup.", latestWeatherTime);
                }
            }
        } catch (Exception e) {
            log.error("❌ Error while checking gaps weather at startup: {}", e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 * * * *") // Runs every exact hour (minute 0, second 0)
    public void scheduledHourlySync() {
        log.info("⏰ [SCHEDULED SYNC] Running the system's automatic hourly synchronisation...");
        try {
            masterDataSyncService.executeFullDataPipeline();
            log.info("✅ Hourly synchronisation executed successfully!");
        } catch (Exception e) {
            log.error("❌ Failure critical in the hourly synchronisation scheduled: {}", e.getMessage());
        }
    }
}