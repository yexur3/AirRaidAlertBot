package com.example.airAlertBot.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "channel_prompt_configs")
public class ChannelPromptEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long telegramChannelId;

    @Column(nullable = false)
    private String channelName;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String contextHint;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "channel_banned_phrases", joinColumns = @JoinColumn(name = "config_id"))
    @Column(name = "phrase")
    private List<String> extraBannedPhrases = new ArrayList<>();

}
