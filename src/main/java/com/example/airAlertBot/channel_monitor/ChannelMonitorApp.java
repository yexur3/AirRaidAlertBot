package com.example.airAlertBot.channel_monitor;

import com.example.airAlertBot.air_target_processing.LlmTargetStrategy;
import com.example.airAlertBot.air_target_processing.TargetMessageFormater;
import com.example.airAlertBot.air_target_processing.records.TargetInfo;
import com.example.airAlertBot.entities.*;
import com.example.airAlertBot.enums.AlertEventType;
import com.example.airAlertBot.enums.AlertScope;
import com.example.airAlertBot.enums.ChannelsId;
import com.example.airAlertBot.air_alert_processing.AlertInfo;
import com.example.airAlertBot.air_alert_processing.AlertMessageFormater;
import com.example.airAlertBot.air_alert_processing.MessageProcessingFromTelegramChannels;
import com.example.airAlertBot.air_alert_processing.MessageStrategyFactory;
import com.example.airAlertBot.enums.Type;
import com.example.airAlertBot.repositories.*;
import it.tdlight.client.ConsoleInteractiveAuthenticationData;
import it.tdlight.client.SimpleTelegramClient;
import it.tdlight.client.SimpleTelegramClientBuilder;
import it.tdlight.jni.TdApi;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;
import java.util.Optional;

@Slf4j
public class ChannelMonitorApp implements AutoCloseable{

    private final SimpleTelegramClient client;
    private final MonitoredChannelRepository monitoredChannelRepository;
    private final TelegramClient telegramClient;
    private final UserSettingsRepository userSettingsRepository;
    private final CityRepository cityRepository;
    private final RaionRepository raionRepository;
    private final RegionRepository regionRepository;
    private final AlertStatusRepository alertStatusRepository;
    private final LlmTargetStrategy llmTargetStrategy;

    public ChannelMonitorApp(SimpleTelegramClientBuilder clientBuilder, ConsoleInteractiveAuthenticationData authenticationData,
                             MonitoredChannelRepository monitoredChannelRepository,
                             TelegramClient telegramClient,
                             UserSettingsRepository userSettingsRepository,
                             CityRepository cityRepository, RaionRepository raionRepository,
                             RegionRepository regionRepository, AlertStatusRepository alertStatusRepository,
                             LlmTargetStrategy llmTargetStrategy){
        this.monitoredChannelRepository = monitoredChannelRepository;
        this.telegramClient = telegramClient;
        this.userSettingsRepository = userSettingsRepository;
        this.cityRepository = cityRepository;
        this.raionRepository = raionRepository;
        this.regionRepository = regionRepository;
        this.alertStatusRepository = alertStatusRepository;
        this.llmTargetStrategy = llmTargetStrategy;

        clientBuilder.addUpdateHandler(TdApi.UpdateAuthorizationState.class, this::onUpdateAuthorizationState);
        clientBuilder.addUpdateHandler(TdApi.UpdateNewMessage.class, this::onUpdateNewMessage);

        this.client = clientBuilder.build(authenticationData);
    }

    @Override
    public void close() throws Exception {
        client.close();
    }

    private void onUpdateAuthorizationState(TdApi.UpdateAuthorizationState update){
        if(update.authorizationState instanceof TdApi.AuthorizationStateReady){
            System.out.println("TdLib: Logged in");
            openMonitoredChannels();
        }
    }

    private void onUpdateNewMessage(TdApi.UpdateNewMessage update){
        long chatId = update.message.chatId;

        Optional<MonitoredChannel> monitoredChannelOpt = monitoredChannelRepository.findByTelegramChatId(chatId);

        if(monitoredChannelOpt.isEmpty()){
            return;
        }

        MonitoredChannel monitoredChannel = monitoredChannelOpt.get();

        sendAlertMessages(monitoredChannel, update.message.content);
        sendTargetMessages(monitoredChannel.getTelegramChatId(), update.message.content.toString());

    }

    private List<AlertInfo> extractText(TdApi.MessageContent content, ChannelsId channelsId){
        String rawText;

        if(content instanceof TdApi.MessageText messageText){
            rawText = messageText.text.text;
        } else if (content instanceof TdApi.MessagePhoto photo){
            rawText = photo.caption.text;
        } else if (content instanceof TdApi.MessageVideo video){
            rawText = video.caption.text;
        } else {
            return List.of();
        }

        MessageProcessingFromTelegramChannels strategy = MessageStrategyFactory.getChannelFromSends(channelsId);
        return strategy.execute(rawText);
    }

    // TODO: Sending only for exactly peoples - started doing this -> NEED TESTS!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
    public void sendTargetMessages(Long telegramChannelId, String rawMessageText) {

        List<TargetInfo> targetInfos = llmTargetStrategy.execute(telegramChannelId, rawMessageText);

        if (targetInfos == null || targetInfos.isEmpty()) return;

        MonitoredChannel channel = monitoredChannelRepository.findByTelegramChatId(telegramChannelId).get();
        Type channelType = channel.getType();
        String channelName = channel.getChannelsId().toString();

        for (var targetInfo : targetInfos) {
            Optional<Raion> raionOpt = raionRepository.findByName(targetInfo.district());

            if (raionOpt.isEmpty()) {
                continue;
            }

            Raion raion = raionOpt.get();
            String text = llmTargetStrategy.makeText(targetInfos, channelName);

            List<UserSettings> users = userSettingsRepository.findByRaionId(raion.getId());

            if (users.isEmpty()) continue;

            for (var user : users) {
                if (channelType == Type.UNOFFICIAL && !user.isUnofficialEnabled()) {
                    continue;
                }

                SendMessage sendMessage = SendMessage.builder()
                        .chatId(user.getChatId())
                        .text(text)
                        .parseMode("HTML")
                        .build();

                try {
                    telegramClient.execute(sendMessage);
                } catch (TelegramApiException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public void sendAlertMessages(MonitoredChannel monitoredChannel, TdApi.MessageContent rawMessageText) {
        List<AlertInfo> alertInfos = extractText(rawMessageText, monitoredChannel.getChannelsId());

        if(alertInfos == null || alertInfos.isEmpty()) return;

        for(var alertInfo : alertInfos) {
            if(alertStatusRepository.findByLocation(alertInfo.location()).isEmpty()){
                AlertStatus alertStatus = new AlertStatus();
                alertStatus.setLocation(alertInfo.location());
                alertStatus.setAirAlert(alertInfo.eventType() == AlertEventType.ALERT_STARTED);
                alertStatusRepository.save(alertStatus);
            }

            AlertStatus alertStatus = alertStatusRepository.findByLocation(alertInfo.location()).orElseThrow();

            if (alertStatus.isAirAlert() && (alertInfo.eventType() == AlertEventType.ALERT_STARTED)) {
                continue;
            } else if (alertStatus.isAirAlert() && (alertInfo.eventType() == AlertEventType.ALERT_ENDED)) {
                alertStatus.setAirAlert(false);
                alertStatusRepository.save(alertStatus);
            } else if (!alertStatus.isAirAlert() && (alertInfo.eventType() == AlertEventType.ALERT_STARTED)) {
                alertStatus.setAirAlert(true);
                alertStatusRepository.save(alertStatus);
            } else if (!alertStatus.isAirAlert() && (alertInfo.eventType() == AlertEventType.ALERT_ENDED)) {
                continue;
            }

            if (alertInfo.scope().equals(AlertScope.RAION)) {
                Optional<Raion> raionOpt = raionRepository.findByName(alertInfo.location());

                if (raionOpt.isEmpty()) {
                    log.error("Raion with name " + alertInfo.location() + " not found");
                    continue;
                }

                Raion raion = raionOpt.get();
                String text = AlertMessageFormater.format(alertInfo, raion.getName());

                List<UserSettings> users = userSettingsRepository.findByRaionId(raion.getId());

                if (users.isEmpty()) continue;

                for (var user : users){
                    SendMessage sendMessage = SendMessage.builder()
                            .chatId(user.getChatId())
                            .text(text)
                            .build();

                    try {
                        telegramClient.execute(sendMessage);
                    } catch (TelegramApiException ex) {
                        ex.printStackTrace();
                    }

                }
                System.out.println("Received message from monitored chat (" + monitoredChannel.getType() + "): " + text);

            } else if (alertInfo.scope().equals(AlertScope.REGION)) {
                Optional<Region> regionOpt = regionRepository.findByName(alertInfo.location());

                if (regionOpt.isEmpty()){
                    log.error("Region with name " + alertInfo.location() + " not found");
                    continue;
                }

                Region region = regionOpt.get();

                String text = AlertMessageFormater.format(alertInfo, region.getName());

                List<UserSettings> users = userSettingsRepository.findByRegionId(region.getId());

                if (users.isEmpty()) continue;

                for (var user : users) {

                    SendMessage sendMessage = SendMessage.builder()
                            .chatId(user.getChatId())
                            .text(text)
                            .build();

                    try {
                        telegramClient.execute(sendMessage);
                    } catch (TelegramApiException ex) {
                        ex.printStackTrace();
                    }
                }
                System.out.println("Received message from monitored chat (" + monitoredChannel.getType() + "): " + text);
            }
        }
    }

    private void openMonitoredChannels() {
        client.send(new TdApi.LoadChats(new TdApi.ChatListMain(), 100), loaadResult -> {
            List<MonitoredChannel> channelList = monitoredChannelRepository.findAll();

            for(var channel : channelList){
                client.send(new TdApi.OpenChat(channel.getTelegramChatId()), result -> {
                    if  (result.get() instanceof TdApi.Ok){
                        System.out.println("Opened chat: " + channel.getTelegramChatId());
                    } else {
                        System.out.println("Failed to open channel: " + channel.getTelegramChatId());
                    }
                });
            }
        });
    }
}
