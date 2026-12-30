package com.sharemarket.scheduler;

import com.sharemarket.config.MarketConfig;
import com.sharemarket.model.OHLCData;
import com.sharemarket.service.IndicatorService;
import com.sharemarket.service.PriceDataService;
import com.sharemarket.service.RsiAlertService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.stream.IntStream;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HourlyRsiAlertJobTest {

    @Test
    void dailyWatchlistHasEnoughHistoryForRsiAndPivots() {
        PriceDataService prices = mock(PriceDataService.class);
        RsiAlertService alerts = mock(RsiAlertService.class);
        List<OHLCData> bars = IntStream.range(0, 30)
            .mapToObj(i -> OHLCData.builder()
                .symbol("ETH-USD")
                .timestamp(1700000000L + i * 86400L)
                .open(100 + i)
                .high(102 + i)
                .low(99 + i)
                .close(101 + i)
                .volume(1000)
                .build())
            .toList();
        when(prices.fetchOHLC("ETH-USD", "4h", "3mo")).thenReturn(bars);
        when(prices.fetchOHLC("ETH-USD", "1d", "3mo")).thenReturn(bars);

        HourlyRsiAlertJob job = new HourlyRsiAlertJob(prices, new IndicatorService(), alerts, new MarketConfig());
        ReflectionTestUtils.setField(job, "watchlistSymbols", "ETH-USD");

        job.runDailyWatchlistCheck();

        verify(alerts).sendWatchlistReport(argThat(snapshots ->
            snapshots.size() == 1
                && snapshots.get(0).daily() != null
                && snapshots.get(0).daily().price() == 130.0
                && snapshots.get(0).pivots() != null));
    }
}
