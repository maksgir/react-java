package org.maksgir.generator.playback;

import org.maksgir.dao.domain.PlaybackEvent;

import java.util.List;

public interface PlaybackEventGenerator {
    PlaybackEvent generate();
    List<PlaybackEvent> generate(int count);
}
