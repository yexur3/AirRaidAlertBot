package com.example.airAlertBot.channel_monitor;

import com.example.airAlertBot.air_target_processing.LlmTargetStrategy;
import com.example.airAlertBot.air_target_processing.TargetMessageFormater;
import com.example.airAlertBot.entities.UserSettings;
import com.example.airAlertBot.repositories.*;
import it.tdlight.Init;
import it.tdlight.Log;
import it.tdlight.Slf4JLogMessageHandler;
import it.tdlight.client.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class ChannelMonitorInitializer implements CommandLineRunner {

    @Value("${api.id}")
    private int apiId;

    @Value("${api.hash}")
    private String apiHash;

    private final MonitoredChannelRepository monitoredChannelRepository;
    private final TelegramClient telegramClient;
    private final UserSettingsRepository userSettingsRepository;
    private final CityRepository cityRepository;
    private final RaionRepository raionRepository;
    private final RegionRepository regionRepository;
    private final AlertStatusRepository alertStatusRepository;

    private final LlmTargetStrategy llmTargetStrategy;
    private final TargetMessageFormater targetMessageFormater;

    public ChannelMonitorInitializer(MonitoredChannelRepository monitoredChannelRepository,
                                     TelegramClient telegramClient,
                                     UserSettingsRepository userSettingsRepository,
                                     CityRepository cityRepository, RaionRepository raionRepository,
                                     RegionRepository regionRepository, AlertStatusRepository alertStatusRepository,
                                     LlmTargetStrategy llmTargetStrategy, TargetMessageFormater targetMessageFormater){
        this.monitoredChannelRepository = monitoredChannelRepository;
        this.telegramClient = telegramClient;
        this.userSettingsRepository = userSettingsRepository;
        this.cityRepository = cityRepository;
        this.raionRepository = raionRepository;
        this.regionRepository = regionRepository;
        this.alertStatusRepository = alertStatusRepository;

        this.llmTargetStrategy = llmTargetStrategy;

        // TODO: REPLACE THIS WITH CALL THIS METHOD FROM LLMTARGETSTRATEGY CLASS
        this.targetMessageFormater = targetMessageFormater;
    }

    @Override
    public void run(String... args) throws Exception {
        Init.init();
        Log.setLogMessageHandler(1, new Slf4JLogMessageHandler());

        SimpleTelegramClientFactory clientFactory = new SimpleTelegramClientFactory();

        APIToken apiToken = new APIToken(apiId, apiHash);
        TDLibSettings settings = TDLibSettings.create(apiToken);

        Path sessionPath = Paths.get("tdlib-session");
        settings.setDatabaseDirectoryPath(sessionPath.resolve("data"));
        settings.setDownloadedFilesDirectoryPath(sessionPath.resolve("downloads"));

        SimpleTelegramClientBuilder clientBuilder = clientFactory.builder(settings);

        var authenticationData = AuthenticationSupplier.consoleLogin();

        new ChannelMonitorApp(clientBuilder, authenticationData, monitoredChannelRepository, telegramClient, userSettingsRepository,
                cityRepository, raionRepository, regionRepository, alertStatusRepository, llmTargetStrategy, targetMessageFormater);
    }
}
