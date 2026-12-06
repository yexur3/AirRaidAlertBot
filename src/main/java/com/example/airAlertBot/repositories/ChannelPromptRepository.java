package com.example.airAlertBot.repositories;

import com.example.airAlertBot.entities.ChannelPromptEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChannelPromptRepository extends JpaRepository<ChannelPromptEntity, Long> {
    Optional<ChannelPromptEntity> findByTelegramChannelId(Long telegramChannelId);
}
