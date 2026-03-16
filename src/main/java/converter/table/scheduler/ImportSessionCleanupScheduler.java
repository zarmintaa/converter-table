package converter.table.scheduler;

import converter.table.service.ImportDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImportSessionCleanupScheduler {

    private final ImportDataService importDataService;

    // Jalan setiap 30 menit
    @Scheduled(cron = "0 */30 * * * *")
    @SchedulerLock(
            name = "import_session_cleanup",
            lockAtLeastFor = "5m",
            lockAtMostFor = "10m"
    )
    public void cleanupExpiredSessions() {
        log.info("Scheduler: mulai cleansing expired sessions...");
        importDataService.cleanExpiredSessions();
        log.info("Scheduler: cleansing selesai");
    }
}
