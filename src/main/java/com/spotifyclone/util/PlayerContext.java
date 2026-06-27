package com.spotifyclone.util;

import com.spotifyclone.service.MusicPlayerService;
import com.spotifyclone.service.PremiumService;

/**
 * აპლიკაციის შიგნით ერთი საერთო MusicPlayerService და PremiumService instance,
 * რომ მუსიკის დაკვრა არ შეწყდეს ეკრანებს შორის გადასვლისას (login -> main).
 */
public class PlayerContext {

    private static final MusicPlayerService musicPlayerService = new MusicPlayerService();
    private static final PremiumService premiumService = new PremiumService();

    private PlayerContext() {
    }

    public static MusicPlayerService getMusicPlayerService() {
        return musicPlayerService;
    }

    public static PremiumService getPremiumService() {
        return premiumService;
    }
}
