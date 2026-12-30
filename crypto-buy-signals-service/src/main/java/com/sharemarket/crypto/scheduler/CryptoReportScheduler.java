package com.sharemarket.crypto.scheduler;

import com.sharemarket.crypto.config.CryptoFrameworkProperties;
import com.sharemarket.crypto.model.CoinSignalResponse;
import com.sharemarket.crypto.service.CryptoSignalAnalyzerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Runs configured crypto analysis and does not send email reports.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CryptoReportScheduler {

    private final CryptoSignalAnalyzerService analyzerService;
    private final CryptoFrameworkProperties   frameworkProperties;

    public void runHourlyReport() {
        log.info("────────────────────────────────────────");
        log.info("  Crypto Report Scheduler — STARTED");
        log.info("────────────────────────────────────────");

        try {
            List<String> symbols = frameworkProperties.getAllowedSymbols();
            log.info("Analyzing {} symbols…", symbols.size());

            List<CoinSignalResponse> rows = analyzerService.analyze(symbols);
            log.info("Crypto report generated for {} symbols — email sending is disabled", rows.size());

        } catch (Exception e) {
            log.error("Crypto report scheduler failed: {}", e.getMessage(), e);
        }

        log.info("────────────────────────────────────────");
        log.info("  Crypto Report Scheduler — DONE");
        log.info("────────────────────────────────────────");
    }
}
