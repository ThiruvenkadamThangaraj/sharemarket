package com.sharemarket.crypto.scheduler;

import com.sharemarket.crypto.config.CryptoFrameworkProperties;
import com.sharemarket.crypto.model.CoinSignalResponse;
import com.sharemarket.crypto.service.CryptoEmailReportService;
import com.sharemarket.crypto.service.CryptoSignalAnalyzerService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CryptoReportSchedulerTest {

    @Test
    void emailsTheAnalyzedSignals() {
        CryptoSignalAnalyzerService analyzer = mock(CryptoSignalAnalyzerService.class);
        CryptoEmailReportService email = mock(CryptoEmailReportService.class);
        CryptoFrameworkProperties properties = new CryptoFrameworkProperties();
        properties.setAllowedSymbols(List.of("BTC-USD", "ETH-USD"));
        List<CoinSignalResponse> rows = List.of();
        when(analyzer.analyze(properties.getAllowedSymbols())).thenReturn(rows);

        new CryptoReportScheduler(analyzer, email, properties).runHourlyReport();

        verify(email).sendReport(null, rows);
    }
}
