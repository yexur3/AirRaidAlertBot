package com.example.airAlertBot.repositories;

import com.example.airAlertBot.entities.ChannelPromptEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChannelPromptRepository extends JpaRepository<ChannelPromptEntity, Long> {
    Optional<ChannelPromptEntity> findByTelegramChannelId(Long telegramChannelId);
}
    