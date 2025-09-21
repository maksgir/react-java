package org.maksgir.factory;

import org.maksgir.dao.domain.PlaybackEvent;
import org.maksgir.factory.dto.PlaybackEventRequest;

public interface PlaybackEventFactory {
    PlaybackEvent create(PlaybackEventRequest request);
}
